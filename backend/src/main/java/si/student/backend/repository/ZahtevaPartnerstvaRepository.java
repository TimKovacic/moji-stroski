package si.student.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import si.student.backend.services.Oseba;
import si.student.backend.services.StanjeZahtevePartnerstva;
import si.student.backend.services.VrstaZahtevePartnerstva;
import si.student.backend.services.ZahtevaPartnerstva;

public interface ZahtevaPartnerstvaRepository extends JpaRepository<ZahtevaPartnerstva, Long> {

    List<ZahtevaPartnerstva> findByPrejemnikAndStanjeOrderByIdDesc(
            Oseba prejemnik,
            StanjeZahtevePartnerstva stanje
    );

    List<ZahtevaPartnerstva> findByPosiljateljOrderByIdDesc(Oseba posiljatelj);

    Optional<ZahtevaPartnerstva> findByIdAndPrejemnikAndStanje(
            Long id,
            Oseba prejemnik,
            StanjeZahtevePartnerstva stanje
    );

    @Query("SELECT CASE WHEN COUNT(z) > 0 THEN true ELSE false END " +
            "FROM ZahtevaPartnerstva z " +
            "WHERE z.vrsta = :vrsta AND z.stanje = :stanje " +
            "AND ((z.posiljatelj = :prvaOseba AND z.prejemnik = :drugaOseba) " +
            "OR (z.posiljatelj = :drugaOseba AND z.prejemnik = :prvaOseba))")
    boolean obstajaCakajocaZahtevaMedOsebama(
            @Param("prvaOseba") Oseba prvaOseba,
            @Param("drugaOseba") Oseba drugaOseba,
            @Param("vrsta") VrstaZahtevePartnerstva vrsta,
            @Param("stanje") StanjeZahtevePartnerstva stanje
    );
}
