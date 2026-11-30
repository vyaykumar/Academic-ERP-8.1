package edu.iiitb.esd.orgreg.dto;

import edu.iiitb.esd.orgreg.entity.Organisation;
import java.util.List;

public record OrganisationResponse(
        Long id,
        String name,
        String address,
        List<OrganisationHrResponse> hrContacts
) {
    public static OrganisationResponse from(Organisation org) {
        return new OrganisationResponse(
                org.getId(),
                org.getName(),
                org.getAddress(),
                org.getHrContacts().stream().map(OrganisationHrResponse::from).toList()
        );
    }
}
