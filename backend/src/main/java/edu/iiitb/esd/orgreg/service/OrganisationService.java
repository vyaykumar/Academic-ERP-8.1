package edu.iiitb.esd.orgreg.service;

import edu.iiitb.esd.orgreg.dto.OrganisationHrRequest;
import edu.iiitb.esd.orgreg.dto.OrganisationRequest;
import edu.iiitb.esd.orgreg.dto.OrganisationResponse;
import edu.iiitb.esd.orgreg.entity.Organisation;
import edu.iiitb.esd.orgreg.entity.OrganisationHr;
import edu.iiitb.esd.orgreg.exception.BadRequestException;
import edu.iiitb.esd.orgreg.exception.DuplicateOrganisationException;
import edu.iiitb.esd.orgreg.exception.OrganisationNotFoundException;
import edu.iiitb.esd.orgreg.repository.OrganisationRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrganisationService {

    private final OrganisationRepository organisationRepository;

    public OrganisationService(OrganisationRepository organisationRepository) {
        this.organisationRepository = organisationRepository;
    }

    @Transactional(readOnly = true)
    public List<OrganisationResponse> listOrSearch(String query) {
        List<Organisation> results = (query == null || query.isBlank())
                ? organisationRepository.findAllByOrderByIdDesc()
                : organisationRepository.searchByKeyword(query.trim());
        return results.stream().map(OrganisationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public OrganisationResponse getById(Long id) {
        Organisation organisation = organisationRepository.findById(id)
                .orElseThrow(() -> new OrganisationNotFoundException(id));
        return OrganisationResponse.from(organisation);
    }

    @Transactional
    public OrganisationResponse create(OrganisationRequest request) {
        String name = normalizeRequired(request.name());
        String address = normalizeRequired(request.address());

        if (organisationRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateOrganisationException("Organisation already registered: " + name);
        }

        Organisation organisation = new Organisation(name, address);
        organisation.replaceHrContacts(toHrEntities(request.hrContacts()));
        Organisation saved = organisationRepository.save(organisation);
        return OrganisationResponse.from(saved);
    }

    @Transactional
    public OrganisationResponse update(Long id, OrganisationRequest request) {
        Organisation existing = organisationRepository.findById(id)
                .orElseThrow(() -> new OrganisationNotFoundException(id));

        String name = normalizeRequired(request.name());
        String address = normalizeRequired(request.address());

        if (organisationRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new DuplicateOrganisationException("Another organisation already uses name: " + name);
        }

        List<OrganisationHr> nextContacts = toHrEntities(request.hrContacts());
        existing.setName(name);
        existing.setAddress(address);
        existing.replaceHrContacts(List.of());
        organisationRepository.saveAndFlush(existing);

        existing.replaceHrContacts(nextContacts);
        Organisation saved = organisationRepository.saveAndFlush(existing);
        return OrganisationResponse.from(saved);
    }

    @Transactional
    public void delete(Long id) {
        Organisation existing = organisationRepository.findById(id)
                .orElseThrow(() -> new OrganisationNotFoundException(id));
        organisationRepository.delete(existing);
    }

    private static List<OrganisationHr> toHrEntities(List<OrganisationHrRequest> requests) {
        Set<String> seenEmails = new HashSet<>();
        return requests.stream().map(item -> {
            String email = normalizeRequired(item.email()).toLowerCase();
            if (!seenEmails.add(email)) {
                throw new BadRequestException("Duplicate HR contact email in request: " + email);
            }
            return new OrganisationHr(
                    normalizeRequired(item.firstName()),
                    normalizeNullable(item.lastName()),
                    email,
                    normalizeNullable(item.contactNumber())
            );
        }).toList();
    }

    private static String normalizeRequired(String value) {
        return value == null ? "" : value.trim();
    }

    private static String normalizeNullable(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
