package edu.iiitb.esd.orgreg.dto;

import edu.iiitb.esd.orgreg.entity.UserAccount;
import java.time.Instant;

public record UserResponse(
        Long id,
        String email,
        String fullName,
        String role,
        String department,
        Instant createdAt
) {
    public static UserResponse from(UserAccount user) {
        String dept = user.getEmployee() != null && user.getEmployee().getDepartment() != null
                ? user.getEmployee().getDepartment().getName()
                : null;
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole().name(),
                dept,
                user.getCreatedAt()
        );
    }
}
