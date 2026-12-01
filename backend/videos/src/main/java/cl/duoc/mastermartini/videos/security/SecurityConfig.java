package cl.duoc.mastermartini.videos.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain cadenaSeguridad(HttpSecurity http, JwtService jwtService) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(autorizacion -> autorizacion
                        .requestMatchers(HttpMethod.GET, "/api/videos", "/api/videos/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/recetas/**").permitAll()
                        .requestMatchers("/salud", "/error").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/videos/**").hasAnyRole("CHEF", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/videos/**").hasAnyRole("CHEF", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/videos/**").hasAnyRole("CHEF", "ADMIN")
                        .anyRequest().authenticated())
                .exceptionHandling(manejo -> manejo
                        .authenticationEntryPoint((peticion, respuesta, excepcion) -> {
                            respuesta.setStatus(401);
                            respuesta.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            respuesta.setCharacterEncoding("UTF-8");
                            respuesta.getWriter().write("{\"mensaje\":\"Token ausente, vencido o inválido\"}");
                        })
                        .accessDeniedHandler((peticion, respuesta, excepcion) -> {
                            respuesta.setStatus(403);
                            respuesta.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            respuesta.setCharacterEncoding("UTF-8");
                            respuesta.getWriter().write("{\"mensaje\":\"No tienes permisos para esta operación\"}");
                        }))
                .addFilterBefore(new JwtAuthenticationFilter(jwtService), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuracion = new CorsConfiguration();
        configuracion.setAllowedOriginPatterns(List.of("*"));
        configuracion.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuracion.setAllowedHeaders(List.of("*"));
        configuracion.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/**", configuracion);
        return fuente;
    }
}
