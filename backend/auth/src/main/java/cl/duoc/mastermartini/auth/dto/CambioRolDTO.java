package cl.duoc.mastermartini.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CambioRolDTO {

    @NotBlank(message = "El rol es obligatorio")
    @Pattern(regexp = "(?i)USUARIO|CHEF|ADMIN", message = "El rol debe ser USUARIO, CHEF o ADMIN")
    private String rol;
}
