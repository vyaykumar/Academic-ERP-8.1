package edu.iiitb.esd.orgreg.repository;

import edu.iiitb.esd.orgreg.entity.UserAccount;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

    @EntityGraph(attributePaths = {"employee", "employee.department"})
    Optional<UserAccount> findByEmailIgnoreCase(String email);
}
