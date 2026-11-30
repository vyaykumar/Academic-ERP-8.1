package edu.iiitb.esd.orgreg.dto;

public record AuthTokenResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        UserResponse user
) {
}
