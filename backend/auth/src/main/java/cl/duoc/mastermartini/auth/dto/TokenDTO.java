package cl.duoc.mastermartini.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TokenDTO {

    private final String token;

    private final String tipo;

    private final long expiraEn;

    private final String correo;

    private final String rol;
}
