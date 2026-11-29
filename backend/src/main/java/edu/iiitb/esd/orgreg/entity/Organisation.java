package edu.iiitb.esd.orgreg.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "organisations")
public class Organisation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 150)
    private String name;

    @Column(nullable = false, length = 500)
    private String address;

    @OneToMany(
            mappedBy = "organisation",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.EAGER
    )
    @OrderBy("id ASC")
    private List<OrganisationHr> hrContacts = new ArrayList<>();

    public Organisation() {
    }

    public Organisation(String name, String address) {
        this.name = name;
        this.address = address;
    }

    public void replaceHrContacts(List<OrganisationHr> nextContacts) {
        this.hrContacts.clear();
        for (OrganisationHr hr : nextContacts) {
            hr.setOrganisation(this);
            this.hrContacts.add(hr);
        }
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public List<OrganisationHr> getHrContacts() {
        return hrContacts;
    }
}
