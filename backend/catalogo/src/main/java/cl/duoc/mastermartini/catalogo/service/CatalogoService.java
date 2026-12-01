package cl.duoc.mastermartini.catalogo.service;

import cl.duoc.mastermartini.catalogo.dto.CatalogoDTO;
import cl.duoc.mastermartini.catalogo.model.Categoria;
import cl.duoc.mastermartini.catalogo.repository.CatalogoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class CatalogoService {
    private final CatalogoRepository repository;

    public CatalogoService(CatalogoRepository repository) { 
        this.repository = repository; 
    }

    public List<Categoria> listar() { 
        return repository.findAllByOrderByIdAsc(); 
    }

    public Categoria obtener(Long id) { 
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoría no encontrada")); 
    }

    public Categoria crear(CatalogoDTO dto) { 
        return repository.save(new Categoria(null, dto.getNombre().trim(), dto.getDescripcion().trim(), dto.getIcono().trim())); 
    }

    public Categoria actualizar(Long id, CatalogoDTO dto) {
        Categoria c = obtener(id); 
        c.setNombre(dto.getNombre().trim()); 
        c.setDescripcion(dto.getDescripcion().trim()); 
        c.setIcono(dto.getIcono().trim()); 
        return repository.save(c);
    }

    public void eliminar(Long id) { 
        if (!repository.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoría no encontrada"); 
        repository.deleteById(id); 
    }
}

