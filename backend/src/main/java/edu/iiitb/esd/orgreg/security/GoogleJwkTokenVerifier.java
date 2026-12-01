package edu.iiitb.esd.orgreg.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.iiitb.esd.orgreg.exception.BadRequestException;
import edu.iiitb.esd.orgreg.exception.UnauthorizedException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.RSAPublicKeySpec;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class GoogleJwkTokenVerifier implements GoogleTokenVerifier {

    private static final Duration JWK_CACHE_TTL = Duration.ofMinutes(15);

    private final AppProperties properties;
    private final ObjectMapper objectMapper;

    private volatile Map<String, RSAPublicKey> cachedKeys = Map.of();
    private volatile Instant cacheExpiresAt = Instant.EPOCH;

    public GoogleJwkTokenVerifier(AppProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    @Override
    public GoogleUserClaims verify(String idToken) {
        String configuredClientId = properties.getGoogle().getClientId();
        if (configuredClientId == null || configuredClientId.isBlank()) {
            throw new BadRequestException(
                    "Google OAuth is not configured on the server. Set GOOGLE_CLIENT_ID to enable Google Sign-In.");
        }
        if (idToken == null || idToken.isBlank()) {
            throw new UnauthorizedException("Missing Google ID token");
        }

        String keyId = extractKeyId(idToken);
        RSAPublicKey publicKey = resolveKey(keyId);
        Claims claims = parseClaims(idToken, publicKey);

        String issuer = claims.getIssuer();
        if (issuer == null || !properties.getGoogle().getAllowedIssuers().contains(issuer)) {
            throw new UnauthorizedException("Invalid Google token issuer");
        }

        Set<String> audiences = claims.getAudience();
        if (audiences == null || !audiences.contains(configuredClientId.trim())) {
            throw new UnauthorizedException("Google token audience does not match GOOGLE_CLIENT_ID");
        }

        String email = claims.get("email", String.class);
        if (email == null || email.isBlank()) {
            throw new UnauthorizedException("Google token does not contain an email claim");
        }

        Object emailVerifiedObj = claims.get("email_verified");
        boolean emailVerified = Boolean.TRUE.equals(emailVerifiedObj)
                || "true".equalsIgnoreCase(String.valueOf(emailVerifiedObj));
        if (!emailVerified) {
            throw new UnauthorizedException("Google account email is not verified");
        }

        String name = claims.get("name", String.class);
        String fullName = (name == null || name.isBlank()) ? email : name.trim();
        return new GoogleUserClaims(email.trim().toLowerCase(), fullName, true, claims.getSubject());
    }

    private Claims parseClaims(String idToken, RSAPublicKey publicKey) {
        try {
            return Jwts.parser()
                    .verifyWith(publicKey)
                    .build()
                    .parseSignedClaims(idToken)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException ex) {
            throw new UnauthorizedException("Invalid or expired Google ID token");
        }
    }

    private String extractKeyId(String idToken) {
        String[] parts = idToken.split("\\.");
        if (parts.length != 3) {
            throw new UnauthorizedException("Malformed Google ID token");
        }
        try {
            byte[] headerBytes = Base64.getUrlDecoder().decode(parts[0]);
            JsonNode header = objectMapper.readTree(new String(headerBytes, StandardCharsets.UTF_8));
            String kid = header.path("kid").asText("");
            if (kid.isBlank()) {
                throw new UnauthorizedException("Google ID token header is missing key ID (kid)");
            }
            return kid;
        } catch (IllegalArgumentException | IOException ex) {
            throw new UnauthorizedException("Unable to decode Google ID token header");
        }
    }

    private RSAPublicKey resolveKey(String keyId) {
        RSAPublicKey key = cachedKeys.get(keyId);
        if (key != null && Instant.now().isBefore(cacheExpiresAt)) {
            return key;
        }
        refreshKeys();
        RSAPublicKey refreshed = cachedKeys.get(keyId);
        if (refreshed == null) {
            throw new UnauthorizedException("Unknown Google signing key ID: " + keyId);
        }
        return refreshed;
    }

    private synchronized void refreshKeys() {
        String uri = properties.getGoogle().getJwkSetUri();
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(uri).openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(10_000);
            connection.setReadTimeout(10_000);
            int status = connection.getResponseCode();
            if (status < 200 || status >= 300) {
                throw new UnauthorizedException("Failed to fetch Google JWK signing keys");
            }
            JsonNode root;
            try (InputStream stream = connection.getInputStream()) {
                root = objectMapper.readTree(stream);
            }
            JsonNode keysNode = root.path("keys");
            Map<String, RSAPublicKey> nextKeys = new HashMap<>();
            if (keysNode.isArray()) {
                KeyFactory keyFactory = KeyFactory.getInstance("RSA");
                for (JsonNode jwk : keysNode) {
                    if (!"RSA".equals(jwk.path("kty").asText())) {
                        continue;
                    }
                    String kid = jwk.path("kid").asText("");
                    String n = jwk.path("n").asText("");
                    String e = jwk.path("e").asText("");
                    if (kid.isBlank() || n.isBlank() || e.isBlank()) {
                        continue;
                    }
                    BigInteger modulus = new BigInteger(1, Base64.getUrlDecoder().decode(n));
                    BigInteger exponent = new BigInteger(1, Base64.getUrlDecoder().decode(e));
                    RSAPublicKey rsaKey = (RSAPublicKey) keyFactory.generatePublic(
                            new RSAPublicKeySpec(modulus, exponent));
                    nextKeys.put(kid, rsaKey);
                }
            }
            cachedKeys = Map.copyOf(nextKeys);
            cacheExpiresAt = Instant.now().plus(JWK_CACHE_TTL);
        } catch (UnauthorizedException ex) {
            throw ex;
        } catch (IOException | NoSuchAlgorithmException | InvalidKeySpecException ex) {
            throw new UnauthorizedException("Unable to verify Google signing keys");
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}
