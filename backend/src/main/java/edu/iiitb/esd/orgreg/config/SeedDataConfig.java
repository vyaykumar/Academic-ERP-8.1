package edu.iiitb.esd.orgreg.config;

import edu.iiitb.esd.orgreg.entity.Department;
import edu.iiitb.esd.orgreg.entity.Employee;
import edu.iiitb.esd.orgreg.entity.Organisation;
import edu.iiitb.esd.orgreg.entity.OrganisationHr;
import edu.iiitb.esd.orgreg.entity.Role;
import edu.iiitb.esd.orgreg.entity.UserAccount;
import edu.iiitb.esd.orgreg.repository.DepartmentRepository;
import edu.iiitb.esd.orgreg.repository.EmployeeRepository;
import edu.iiitb.esd.orgreg.repository.OrganisationRepository;
import edu.iiitb.esd.orgreg.repository.UserAccountRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;

@Configuration
public class SeedDataConfig {

    @Bean
    CommandLineRunner seedReferenceData(
            DepartmentRepository departmentRepository,
            EmployeeRepository employeeRepository,
            UserAccountRepository userAccountRepository,
            OrganisationRepository organisationRepository
    ) {
        return new CommandLineRunner() {
            @Override
            @Transactional
            public void run(String... args) {
                Department outreach = departmentRepository.findByNameIgnoreCase("Outreach")
                        .orElseGet(() -> departmentRepository.save(new Department("Outreach", 25)));
                Department academics = departmentRepository.findByNameIgnoreCase("Academics")
                        .orElseGet(() -> departmentRepository.save(new Department("Academics", 40)));

                Employee adminEmp = employeeRepository.findByEmailIgnoreCase("outreach.admin@iiitb.ac.in")
                        .orElseGet(() -> employeeRepository.save(new Employee(
                                "Ananya",
                                "Rao",
                                "outreach.admin@iiitb.ac.in",
                                "Outreach Coordinator",
                                null,
                                outreach
                        )));

                Employee viewerEmp = employeeRepository.findByEmailIgnoreCase("user.viewer@iiitb.ac.in")
                        .orElseGet(() -> employeeRepository.save(new Employee(
                                "Rohan",
                                "Deshmukh",
                                "user.viewer@iiitb.ac.in",
                                "Program Reviewer",
                                null,
                                academics
                        )));

                if (userAccountRepository.findByEmailIgnoreCase("outreach.admin@iiitb.ac.in").isEmpty()) {
                    userAccountRepository.save(new UserAccount(
                            "outreach.admin@iiitb.ac.in",
                            "Ananya Rao",
                            Role.ADMIN,
                            adminEmp
                    ));
                }

                if (userAccountRepository.findByEmailIgnoreCase("user.viewer@iiitb.ac.in").isEmpty()) {
                    userAccountRepository.save(new UserAccount(
                            "user.viewer@iiitb.ac.in",
                            "Rohan Deshmukh",
                            Role.USER,
                            viewerEmp
                    ));
                }

                if (organisationRepository.count() == 0) {
                    Organisation org1 = new Organisation(
                            "Vertex Analytics Pvt Ltd",
                            "Outer Ring Road, Bellandur, Bengaluru 560103"
                    );
                    org1.replaceHrContacts(List.of(
                            new OrganisationHr("Meera", "Nair", "meera.nair@vertexanalytics.example", "+91-98450-11001"),
                            new OrganisationHr("Karthik", "Menon", "karthik.menon@vertexanalytics.example", "+91-98450-11002")
                    ));

                    Organisation org2 = new Organisation(
                            "Horizon Embedded Systems",
                            "Electronics City Phase 1, Bengaluru 560100"
                    );
                    org2.replaceHrContacts(List.of(
                            new OrganisationHr("Divya", "Kulkarni", "divya.k@horizonembedded.example", "+91-99001-22003")
                    ));

                    Organisation org3 = new Organisation(
                            "Nimbus Cloud Labs",
                            "Whitefield Main Road, Bengaluru 560066"
                    );
                    org3.replaceHrContacts(List.of(
                            new OrganisationHr("Siddharth", "Verma", "hr@nimbuscloud.example", "+91-98860-33004")
                    ));

                    organisationRepository.saveAll(List.of(org1, org2, org3));
                }
            }
        };
    }
}
