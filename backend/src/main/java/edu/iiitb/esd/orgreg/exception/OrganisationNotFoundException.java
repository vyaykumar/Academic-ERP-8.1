package edu.iiitb.esd.orgreg.exception;

public class OrganisationNotFoundException extends RuntimeException {
    public OrganisationNotFoundException(Long id) {
        super("Organisation not found with id: " + id);
    }
}
