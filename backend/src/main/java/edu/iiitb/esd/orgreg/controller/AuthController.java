package edu.iiitb.esd.orgreg.controller;

import edu.iiitb.esd.orgreg.dto.AuthConfigResponse;
import edu.iiitb.esd.orgreg.dto.AuthTokenResponse;
import edu.iiitb.esd.orgreg.dto.DevLoginRequest;
import edu.iiitb.esd.orgreg.dto.GoogleLoginRequest;
import edu.iiitb.esd.orgreg.dto.UserResponse;
import edu.iiitb.esd.orgreg.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/auth/config")
    public AuthConfigResponse getAuthConfig() {
        return authService.getConfig();
    }

    @PostMapping("/auth/google")
    public AuthTokenResponse loginWithGoogle(@Valid @RequestBody GoogleLoginRequest request) {
        return authService.loginWithGoogle(request.idToken());
    }

    @PostMapping("/auth/dev-login")
    public AuthTokenResponse loginWithDev(@Valid @RequestBody DevLoginRequest request) {
        return authService.loginWithDevEmail(request.email());
    }

    @GetMapping("/users/me")
    public UserResponse currentUser(Authentication authentication) {
        return authService.getCurrentUser(authentication.getName());
    }
}
