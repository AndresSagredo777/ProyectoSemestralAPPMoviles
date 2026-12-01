package cl.duoc.mastermartini.videos.repository;

import cl.duoc.mastermartini.videos.model.Video;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VideoRepository extends JpaRepository<Video, Long> {
    List<Video> findAllByOrderByIdAsc();
}
