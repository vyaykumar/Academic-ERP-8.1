package edu.iiitb.esd.orgreg.repository;

import edu.iiitb.esd.orgreg.entity.Organisation;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrganisationRepository extends JpaRepository<Organisation, Long> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    @Query("""
            SELECT DISTINCT o
            FROM Organisation o
            LEFT JOIN o.hrContacts h
            WHERE LOWER(o.name) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(o.address) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(h.firstName) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(h.lastName) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(h.email) LIKE LOWER(CONCAT('%', :q, '%'))
            ORDER BY o.id DESC
            """)
    List<Organisation> searchByKeyword(@Param("q") String q);

    List<Organisation> findAllByOrderByIdDesc();
}
