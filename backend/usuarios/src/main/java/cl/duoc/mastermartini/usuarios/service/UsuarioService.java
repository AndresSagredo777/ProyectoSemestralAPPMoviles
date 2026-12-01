package cl.duoc.mastermartini.usuarios.service;

import cl.duoc.mastermartini.usuarios.dto.ActualizarPerfilDTO;
import cl.duoc.mastermartini.usuarios.model.Usuario;
import cl.duoc.mastermartini.usuarios.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;

    public UsuarioService(UsuarioRepository repository) {
        this.repository = repository;
    }

    public Usuario crearDesdeAuth(Long idCredencial, String correo, String nombre) {
        if (repository.findByIdCredencial(idCredencial).isPresent()) {
            return repository.findByIdCredencial(idCredencial).orElseThrow();
        }

        Usuario usuario = new Usuario();
        usuario.setIdCredencial(idCredencial);
        usuario.setCorreo(correo.trim().toLowerCase());
        usuario.setNombre(nombre == null ? "" : nombre.trim());

        return repository.save(usuario);
    }
    
    public Usuario perfilPropio(Long idCredencial, String correo) {
        return repository.findByIdCredencial(idCredencial)
                .orElseGet(() -> crearDesdeAuth(idCredencial, correo, ""));
    }

    public Usuario actualizar(Long idCredencial, ActualizarPerfilDTO dto) {
        Usuario usuario = repository.findByIdCredencial(idCredencial)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Perfil no encontrado"));

        usuario.setNombre(dto.getNombre().trim());
        usuario.setTelefono(dto.getTelefono() == null || dto.getTelefono().isBlank()
                ? null
                : dto.getTelefono().trim());
        usuario.setActualizadoEn(Instant.now());

        return repository.save(usuario);
    }

    public List<Usuario> listar() {
        return repository.findAllByOrderByIdAsc();
    }

    public Usuario obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado");
        }
        repository.deleteById(id);
    }
}
