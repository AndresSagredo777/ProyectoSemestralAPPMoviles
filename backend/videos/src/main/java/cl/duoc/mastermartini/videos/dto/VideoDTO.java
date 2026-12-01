package cl.duoc.mastermartini.videos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter 
@NoArgsConstructor

public class VideoDTO {
    @NotBlank @Size(max = 150) 
    private String titulo;

    @NotBlank @Size(max = 1000) 
    private String descripcion;

    @NotBlank @Size(max = 100) 
    private String categoria;

    @NotBlank @Size(max = 500) 
    private String urlVideo;

    @Size(max = 500) 
    private String urlRecetaPdf;
}
