
package cl.duoc.mastermartini.service;

import cl.duoc.mastermartini.model.Categoria;
import cl.duoc.mastermartini.repository.CategoriaRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CategoriaServiceTest {

    private final CategoriaRepository repository =
            mock(CategoriaRepository.class);

    private final CategoriaService service =
            new CategoriaService(repository);

    @Test
    void obtenerCategoriasDevuelveLosDatos() {
        Categoria categoria = new Categoria(
                1L,
                "Chocolatería",
                "Recetas de chocolate",
                "chocolate"
        );

        when(repository.findAll())
                .thenReturn(List.of(categoria));

        List<Categoria> resultado = service.obtenerCategorias();

        assertEquals(1, resultado.size());
        assertEquals("Chocolatería", resultado.get(0).getNombre());

        verify(repository).findAll();
    }

    @Test
    void obtenerCategoriasVaciasDevuelveListaVacia() {
        when(repository.findAll())
                .thenReturn(List.of());

        List<Categoria> resultado = service.obtenerCategorias();

        assertTrue(resultado.isEmpty());

        verify(repository).findAll();
    }
}
