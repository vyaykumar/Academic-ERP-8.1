package edu.iiitb.esd.orgreg.security;

import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private final Cors cors = new Cors();
    private final Jwt jwt = new Jwt();
    private final Google google = new Google();
    private final Auth auth = new Auth();

    public Cors getCors() {
        return cors;
    }

    public Jwt getJwt() {
        return jwt;
    }

    public Google getGoogle() {
        return google;
    }

    public Auth getAuth() {
        return auth;
    }

    public static class Cors {
        private List<String> allowedOrigins = new ArrayList<>(List.of("http://localhost:5173"));

        public List<String> getAllowedOrigins() {
            return allowedOrigins;
        }

        public void setAllowedOrigins(List<String> allowedOrigins) {
            this.allowedOrigins = allowedOrigins;
        }
    }

    public static class Jwt {
        private String secret;
        private long expirationSeconds = 3600;

        public String getSecret() {
            return secret;
        }

        public void setSecret(String secret) {
            this.secret = secret;
        }

        public long getExpirationSeconds() {
            return expirationSeconds;
        }

        public void setExpirationSeconds(long expirationSeconds) {
            this.expirationSeconds = expirationSeconds;
        }
    }

    public static class Google {
        private String clientId = "";
        private String jwkSetUri = "https://www.googleapis.com/oauth2/v3/certs";
        private List<String> allowedIssuers =
                new ArrayList<>(List.of("accounts.google.com", "https://accounts.google.com"));

        public String getClientId() {
            return clientId;
        }

        public void setClientId(String clientId) {
            this.clientId = clientId;
        }

        public String getJwkSetUri() {
            return jwkSetUri;
        }

        public void setJwkSetUri(String jwkSetUri) {
            this.jwkSetUri = jwkSetUri;
        }

        public List<String> getAllowedIssuers() {
            return allowedIssuers;
        }

        public void setAllowedIssuers(List<String> allowedIssuers) {
            this.allowedIssuers = allowedIssuers;
        }
    }

    public static class Auth {
        private boolean devLoginEnabled = true;
        private List<String> adminEmails = new ArrayList<>(List.of("outreach.admin@iiitb.ac.in"));
        private String outreachDepartmentName = "Outreach";

        public boolean isDevLoginEnabled() {
            return devLoginEnabled;
        }

        public void setDevLoginEnabled(boolean devLoginEnabled) {
            this.devLoginEnabled = devLoginEnabled;
        }

        public List<String> getAdminEmails() {
            return adminEmails;
        }

        public void setAdminEmails(List<String> adminEmails) {
            this.adminEmails = adminEmails;
        }

        public String getOutreachDepartmentName() {
            return outreachDepartmentName;
        }

        public void setOutreachDepartmentName(String outreachDepartmentName) {
            this.outreachDepartmentName = outreachDepartmentName;
        }
    }
}
