package cl.mastermartini.cursos.modelo;

import jakarta.persistence.*;
@Entity
@Table(name = "cursos")
public class Curso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String titulo;
    private String categoria;
    @Column(length = 500)
    private String descripcion;
    private String imagen;
    private String nivel;
    private int minutos;
    private int cupos;
    private String modalidades;
    private String leccionIds;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
    public String getNivel() { return nivel; }
    public void setNivel(String nivel) { this.nivel = nivel; }
    public int getMinutos() { return minutos; }
    public void setMinutos(int minutos) { this.minutos = minutos; }
    public int getCupos() { return cupos; }
    public void setCupos(int cupos) { this.cupos = cupos; }
    public String getModalidades() { return modalidades; }
    public void setModalidades(String modalidades) { this.modalidades = modalidades; }
    public String getLeccionIds() { return leccionIds; }
    public void setLeccionIds(String leccionIds) { this.leccionIds = leccionIds; }
}
