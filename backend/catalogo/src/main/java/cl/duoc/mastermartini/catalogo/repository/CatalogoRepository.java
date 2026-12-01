package cl.duoc.mastermartini.catalogo.repository;

import cl.duoc.mastermartini.catalogo.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CatalogoRepository extends JpaRepository<Categoria, Long> {
    List<Categoria> findAllByOrderByIdAsc();
}
