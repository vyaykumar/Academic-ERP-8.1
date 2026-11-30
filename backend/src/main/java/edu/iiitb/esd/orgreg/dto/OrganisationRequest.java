package edu.iiitb.esd.orgreg.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

public record OrganisationRequest(
        @NotBlank(message = "Organisation name is required")
        @Size(max = 150, message = "Organisation name must be at most 150 characters")
        String name,

        @NotBlank(message = "Organisation address is required")
        @Size(max = 500, message = "Address must be at most 500 characters")
        String address,

        @NotEmpty(message = "At least one HR contact is required")
        List<@Valid OrganisationHrRequest> hrContacts
) {
}
