package edu.iiitb.esd.orgreg.dto;

import edu.iiitb.esd.orgreg.entity.OrganisationHr;

public record OrganisationHrResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String contactNumber
) {
    public static OrganisationHrResponse from(OrganisationHr hr) {
        return new OrganisationHrResponse(
                hr.getId(),
                hr.getFirstName(),
                hr.getLastName(),
                hr.getEmail(),
                hr.getContactNumber()
        );
    }
}
