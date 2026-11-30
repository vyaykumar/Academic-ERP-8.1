package edu.iiitb.esd.orgreg.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record OrganisationHrRequest(
        @NotBlank(message = "HR first name is required")
        @Size(max = 100, message = "HR first name must be at most 100 characters")
        String firstName,

        @NotBlank(message = "HR last name is required")
        @Size(max = 100, message = "HR last name must be at most 100 characters")
        String lastName,

        @NotBlank(message = "HR email is required")
        @Email(message = "HR email must be a valid email address")
        @Size(max = 150, message = "HR email must be at most 150 characters")
        String email,

        @NotBlank(message = "HR contact number is required")
        @Pattern(regexp = "^[+0-9()\\-\\s]{7,25}$", message = "Contact number must be 7-25 valid phone characters")
        String contactNumber
) {
}
