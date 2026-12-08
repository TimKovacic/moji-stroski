package si.student.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import si.student.backend.services.Proracun;
import si.student.backend.services.Uporabnik;
import java.util.List;
import java.util.Optional;

import java.time.LocalDate;

public interface ProracunRepository extends JpaRepository<Proracun, Long> {

    boolean existsByUporabnikAndKategorijaAndDatumZacetkaLessThanEqualAndDatumKoncaGreaterThanEqual( //Query se samodejno ustvari na podlagi imena - preverjamo ali datumski intervali prekrivajo
            Uporabnik uporabnik,
            String kategorija,
            LocalDate datumKonca,
            LocalDate datumZacetka
    );

    boolean existsByUporabnikAndKategorijaAndDatumZacetkaLessThanEqualAndDatumKoncaGreaterThanEqualAndIdNot( //za preverjanje ze obstojecih
            Uporabnik uporabnik,
            String kategorija,
            LocalDate datumKonca,
            LocalDate datumZacetka,
            Long id
    );

    List<Proracun> findByUporabnik(Uporabnik uporabnik);
    Optional<Proracun> findByIdAndUporabnik(Long id, Uporabnik uporabnik);

}
