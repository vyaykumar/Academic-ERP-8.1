package edu.iiitb.esd.orgreg.security;

public interface GoogleTokenVerifier {

    GoogleUserClaims verify(String idToken);

    record GoogleUserClaims(String email, String fullName, boolean emailVerified, String subject) {}
}
