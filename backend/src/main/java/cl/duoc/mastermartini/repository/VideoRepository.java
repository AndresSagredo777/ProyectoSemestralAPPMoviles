package cl.duoc.mastermartini.repository;

import cl.duoc.mastermartini.model.Video;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VideoRepository
        extends JpaRepository<Video, Long> {

    // Video con el id más alto, para calcular el id del siguiente video nuevo
    Optional<Video> findTopByOrderByIdDesc();
}
