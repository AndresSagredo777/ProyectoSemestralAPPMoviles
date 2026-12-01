package cl.duoc.mastermartini.formulario.service;

import cl.duoc.mastermartini.formulario.dto.ConsultaDTO;
import cl.duoc.mastermartini.formulario.model.Consulta;
import cl.duoc.mastermartini.formulario.repository.ConsultaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ConsultaService {

    private final ConsultaRepository repository;

    public ConsultaService(ConsultaRepository repository) {
        this.repository = repository;
    }

    public Consulta registrar(ConsultaDTO dto, Long idCredencial) {
        Consulta consulta = new Consulta();
        consulta.setIdCredencial(idCredencial);
        consulta.setNombre(dto.getNombre().trim());
        consulta.setCorreo(dto.getCorreo().trim().toLowerCase());
        consulta.setMensaje(dto.getMensaje().trim());
        consulta.setEstado("NUEVO");

        return repository.save(consulta);
    }

    public List<Consulta> listar(String estado) {
        if (estado == null || estado.isBlank()) {
            return repository.findAllByOrderByIdDesc();
        }
        return repository.findByEstadoOrderByIdDesc(estado.trim().toUpperCase());
    }

    public Consulta obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Consulta no encontrada"));
    }

    public Consulta cambiarEstado(Long id, String estado) {
        Consulta consulta = obtener(id);
        consulta.setEstado(estado.trim().toUpperCase());
        return repository.save(consulta);
    }

    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Consulta no encontrada");
        }
        repository.deleteById(id);
    }
}
