package edu.iiitb.esd.orgreg.dto;

public record AuthConfigResponse(
        boolean googleEnabled,
        String googleClientId,
        boolean devLoginEnabled
) {
}
