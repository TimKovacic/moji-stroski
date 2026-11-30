package si.student.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import si.student.backend.services.Oseba;

import java.util.Optional;

public interface OsebaRepository extends JpaRepository<Oseba, Long> {

    Optional<Oseba> findByEmail(String email);

    boolean existsByEmail(String email);
}
