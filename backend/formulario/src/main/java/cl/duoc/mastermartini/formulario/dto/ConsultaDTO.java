package cl.duoc.mastermartini.formulario.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ConsultaDTO {

    @NotBlank(message = "Escribe tu nombre.")
    @Size(min = 2, max = 80, message = "El nombre debe tener entre 2 y 80 caracteres")
    private String nombre;

    @NotBlank(message = "Escribe tu correo electrónico.")
    @Email(message = "Ingresa un correo válido.")
    @Size(max = 120, message = "El correo no puede superar 120 caracteres")
    private String correo;

    @NotBlank(message = "Escribe un mensaje.")
    @Size(min = 5, max = 1000, message = "El mensaje debe tener entre 5 y 1000 caracteres")
    private String mensaje;
}
