package edu.iiitb.esd.orgreg.service;

import edu.iiitb.esd.orgreg.dto.AuthConfigResponse;
import edu.iiitb.esd.orgreg.dto.AuthTokenResponse;
import edu.iiitb.esd.orgreg.dto.UserResponse;
import edu.iiitb.esd.orgreg.entity.Employee;
import edu.iiitb.esd.orgreg.entity.Role;
import edu.iiitb.esd.orgreg.entity.UserAccount;
import edu.iiitb.esd.orgreg.exception.ForbiddenException;
import edu.iiitb.esd.orgreg.exception.UnauthorizedException;
import edu.iiitb.esd.orgreg.repository.EmployeeRepository;
import edu.iiitb.esd.orgreg.repository.UserAccountRepository;
import edu.iiitb.esd.orgreg.security.AppProperties;
import edu.iiitb.esd.orgreg.security.GoogleTokenVerifier;
import edu.iiitb.esd.orgreg.security.JwtService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserAccountRepository userAccountRepository;
    private final EmployeeRepository employeeRepository;
    private final GoogleTokenVerifier googleTokenVerifier;
    private final JwtService jwtService;
    private final AppProperties appProperties;

    public AuthService(
            UserAccountRepository userAccountRepository,
            EmployeeRepository employeeRepository,
            GoogleTokenVerifier googleTokenVerifier,
            JwtService jwtService,
            AppProperties appProperties
    ) {
        this.userAccountRepository = userAccountRepository;
        this.employeeRepository = employeeRepository;
        this.googleTokenVerifier = googleTokenVerifier;
        this.jwtService = jwtService;
        this.appProperties = appProperties;
    }

    public AuthConfigResponse getConfig() {
        String clientId = appProperties.getGoogle().getClientId();
        boolean googleEnabled = clientId != null && !clientId.isBlank();
        return new AuthConfigResponse(
                googleEnabled,
                googleEnabled ? clientId.trim() : "",
                appProperties.getAuth().isDevLoginEnabled()
        );
    }

    @Transactional
    public AuthTokenResponse loginWithGoogle(String idToken) {
        GoogleTokenVerifier.GoogleUserClaims googleUser = googleTokenVerifier.verify(idToken);
        String email = googleUser.email().trim().toLowerCase();

        Employee linkedEmployee = employeeRepository.findByEmailIgnoreCase(email).orElse(null);
        Role resolvedRole = resolveRole(email, linkedEmployee);

        UserAccount user = userAccountRepository.findByEmailIgnoreCase(email)
                .map(existing -> {
                    existing.setFullName(googleUser.fullName());
                    existing.setRole(resolvedRole);
                    if (existing.getEmployee() == null && linkedEmployee != null) {
                        existing.setEmployee(linkedEmployee);
                    }
                    return userAccountRepository.save(existing);
                })
                .orElseGet(() -> userAccountRepository.save(
                        new UserAccount(email, googleUser.fullName(), resolvedRole, linkedEmployee)));

        return buildTokenResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthTokenResponse loginWithDevEmail(String rawEmail) {
        if (!appProperties.getAuth().isDevLoginEnabled()) {
            throw new ForbiddenException("Developer login is disabled. Use Google Sign-In.");
        }
        String email = rawEmail == null ? "" : rawEmail.trim().toLowerCase();
        UserAccount user = userAccountRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UnauthorizedException("Unknown demo account: " + email));
        return buildTokenResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(String email) {
        UserAccount user = userAccountRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UnauthorizedException("Authenticated user record not found"));
        return UserResponse.from(user);
    }

    private AuthTokenResponse buildTokenResponse(UserAccount user) {
        String token = jwtService.generateToken(user);
        return new AuthTokenResponse(token, "Bearer", jwtService.getExpirationSeconds(), UserResponse.from(user));
    }

    private Role resolveRole(String email, Employee employee) {
        boolean isConfiguredAdmin = appProperties.getAuth().getAdminEmails().stream()
                .filter(item -> item != null && !item.isBlank())
                .anyMatch(item -> item.trim().equalsIgnoreCase(email));
        boolean isOutreachEmployee = employee != null
                && employee.getDepartment() != null
                && appProperties.getAuth().getOutreachDepartmentName()
                        .equalsIgnoreCase(employee.getDepartment().getName());
        return (isConfiguredAdmin || isOutreachEmployee) ? Role.ADMIN : Role.USER;
    }
}
