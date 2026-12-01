package cl.duoc.mastermartini.catalogo.config;

import cl.duoc.mastermartini.catalogo.model.Categoria;
import cl.duoc.mastermartini.catalogo.repository.CatalogoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;

@Configuration
public class DatosIniciales {
    @Bean
    CommandLineRunner cargarCategorias(CatalogoRepository repository) {
        return args -> {
            if (repository.count() == 0) repository.saveAll(List.of(
                new Categoria(null, "Chocolatería", "Técnicas, recetas y preparaciones con chocolate", "🍫"),
                new Categoria(null, "Pastelería", "Postres y técnicas profesionales", "🧁"),
                new Categoria(null, "Panadería", "Masas, panes y procesos de horneado", "🍞"),
                new Categoria(null, "Heladería", "Preparaciones frías y técnicas de heladería", "🍨"),
                new Categoria(null, "Bollería", "Masas laminadas y productos de bollería", "🥐"),
                new Categoria(null, "Galletas y horneo", "Productos horneados y técnicas de cocción", "🍪")
            ));
        };
    }
}
