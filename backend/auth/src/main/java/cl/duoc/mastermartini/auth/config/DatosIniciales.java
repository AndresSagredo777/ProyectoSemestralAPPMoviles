package cl.duoc.mastermartini.auth.config;

import cl.duoc.mastermartini.auth.model.Credencial;
import cl.duoc.mastermartini.auth.repository.CredencialRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Configuration
public class DatosIniciales {

    @Bean
    CommandLineRunner cargarCredenciales(CredencialRepository repository, PasswordEncoder codificador) {
        return argumentos -> {
            if (repository.count() > 0) {
                return;
            }

            repository.saveAll(List.of(
                    credencial("admin@mastermartini.cl", "Admin123", "ADMIN", codificador),
                    credencial("chef@mastermartini.cl", "Chef123", "CHEF", codificador),
                    credencial("usuario@mastermartini.cl", "Usuario123", "USUARIO", codificador)));
        };
    }

    private static Credencial credencial(String correo, String clave, String rol, PasswordEncoder codificador) {
        Credencial credencial = new Credencial();
        credencial.setCorreo(correo);
        credencial.setClaveHash(codificador.encode(clave));
        credencial.setRol(rol);
        return credencial;
    }
}
