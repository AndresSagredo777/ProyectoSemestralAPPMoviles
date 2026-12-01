package cl.duoc.mastermartini.catalogo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter 
@NoArgsConstructor

public class CatalogoDTO {
    @NotBlank @Size(max = 100) 
    private String nombre;

    @NotBlank @Size(max = 500) 
    private String descripcion;

    @NotBlank @Size(max = 20) 
    private String icono;
}
