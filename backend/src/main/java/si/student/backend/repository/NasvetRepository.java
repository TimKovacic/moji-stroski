package si.student.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import si.student.backend.services.FinancniSvetovalec;
import si.student.backend.services.Nasvet;
import si.student.backend.services.Uporabnik;

public interface NasvetRepository extends JpaRepository<Nasvet, Long> {

    // vsi nasveti uporabnika, od najnovejšega naprej
    List<Nasvet> findByUporabnikOrderByDatumUstvarjanjaDesc(Uporabnik uporabnik);

    // nasvet, ki ga je napisal določen svetovalec (za brisanje)
    Optional<Nasvet> findByIdAndSvetovalec(Long id, FinancniSvetovalec svetovalec);
}