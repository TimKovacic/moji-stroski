package si.student.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import si.student.backend.services.FinancniSvetovalec;
import si.student.backend.services.Partnerstvo;
import si.student.backend.services.Uporabnik;

public interface PartnerstvoRepository extends JpaRepository<Partnerstvo, Long> {

    boolean existsByUporabnik(Uporabnik uporabnik);

    Optional<Partnerstvo> findByUporabnik(Uporabnik uporabnik);

    List<Partnerstvo> findBySvetovalec(FinancniSvetovalec svetovalec);

    Optional<Partnerstvo> findByUporabnikAndSvetovalec(
            Uporabnik uporabnik,
            FinancniSvetovalec svetovalec
    );
}
