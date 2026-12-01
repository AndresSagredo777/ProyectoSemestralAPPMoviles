package cl.duoc.mastermartini.formulario.repository;

import cl.duoc.mastermartini.formulario.model.Consulta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {

    List<Consulta> findAllByOrderByIdDesc();

    List<Consulta> findByEstadoOrderByIdDesc(String estado);
}
