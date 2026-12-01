package cl.duoc.mastermartini.videos.config;

import cl.duoc.mastermartini.videos.model.Video;
import cl.duoc.mastermartini.videos.repository.VideoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;

@Configuration
public class DatosIniciales {
    @Bean
    CommandLineRunner cargarVideos(VideoRepository repository) {
        return args -> {
            if (repository.count() == 0) repository.saveAll(List.of(
                new Video(null, "Técnica con chocolate", "Contenido técnico de Master Martini sobre preparación y trabajo con chocolate.", "Chocolatería", "https://www.youtube.com/watch?v=v_WinlHRQt0", "/recetas/receta-chocolate.pdf"),
                new Video(null, "Preparación de pastelería", "Contenido técnico de Master Martini orientado a preparaciones de pastelería.", "Pastelería", "https://www.youtube.com/watch?v=vmC2JpTvrLM", "/recetas/tarta-coco.pdf"),
                new Video(null, "Preparación de heladería", "Contenido técnico de Master Martini relacionado con productos y técnicas de heladería.", "Heladería", "https://www.youtube.com/watch?v=KhhA9pAJZxA", "/recetas/receta-helado.pdf"),
                new Video(null, "Masa de hojaldre", "Preparación de masa laminada utilizando Master Export Hoja.", "Bollería", "https://www.youtube.com/watch?v=1yv3Kb7KdEk", "/recetas/receta-ojaldre.pdf")
            ));
        };
    }
}
