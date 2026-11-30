package edu.iiitb.esd.orgreg.controller;

import edu.iiitb.esd.orgreg.dto.OrganisationRequest;
import edu.iiitb.esd.orgreg.dto.OrganisationResponse;
import edu.iiitb.esd.orgreg.service.OrganisationService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/organisations")
public class OrganisationController {

    private final OrganisationService organisationService;

    public OrganisationController(OrganisationService organisationService) {
        this.organisationService = organisationService;
    }

    @GetMapping
    public List<OrganisationResponse> list(@RequestParam(name = "q", required = false) String query) {
        return organisationService.listOrSearch(query);
    }

    @GetMapping("/{id}")
    public OrganisationResponse getById(@PathVariable Long id) {
        return organisationService.getById(id);
    }

    @PostMapping
    public ResponseEntity<OrganisationResponse> create(@Valid @RequestBody OrganisationRequest request) {
        OrganisationResponse created = organisationService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public OrganisationResponse update(
            @PathVariable Long id,
            @Valid @RequestBody OrganisationRequest request
    ) {
        return organisationService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        organisationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
