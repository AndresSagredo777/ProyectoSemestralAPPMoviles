package cl.duoc.mastermartini.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SesionDTO {

    private final String correo;

    private final String rol;

    private final Long idCredencial;

    private final Long idUsuario;

    private final long expiraEn;
}
