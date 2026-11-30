package cl.duoc.mastermartini.model;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "videos")
public class Video {

    @Id
    private Long id;

    private String titulo;
    private String descripcion;
    private String categoria;
    private String urlVideo;
    private String urlRecetaPdf;

    public Video() {
    }

    public Video(
            Long id,
            String titulo,
            String descripcion,
            String categoria,
            String urlVideo,
            String urlRecetaPdf
    ) {
        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.urlVideo = urlVideo;
        this.urlRecetaPdf = urlRecetaPdf;
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getUrlVideo() {
        return urlVideo;
    }

    public String getUrlRecetaPdf() {
        return urlRecetaPdf;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public void setUrlVideo(String urlVideo) {
        this.urlVideo = urlVideo;
    }

    public void setUrlRecetaPdf(String urlRecetaPdf) {
        this.urlRecetaPdf = urlRecetaPdf;
    }
}
