package cl.duoc.mastermartini.videos.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "videos")
@Getter @Setter 
@NoArgsConstructor 
@AllArgsConstructor
public class Video {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;

    @Column(nullable = false, length = 150) 
    private String titulo;

    @Column(nullable = false, length = 1000) 
    private String descripcion;

    @Column(nullable = false, length = 100) 
    private String categoria;

    @Column(nullable = false, length = 500) 
    private String urlVideo;

    @Column(length = 500) 
    private String urlRecetaPdf;
}
