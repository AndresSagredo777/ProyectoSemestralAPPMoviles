package cl.duoc.mastermartini.auth.repository;

import cl.duoc.mastermartini.auth.model.Credencial;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CredencialRepository extends JpaRepository<Credencial, Long> {

    Optional<Credencial> findByCorreo(String correo);

    boolean existsByCorreo(String correo);
}
