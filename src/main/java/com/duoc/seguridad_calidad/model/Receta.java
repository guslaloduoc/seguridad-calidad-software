package com.duoc.seguridad_calidad.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Entidad JPA que representa una receta de cocina.
 * Mapea a la tabla 'receta' en PostgreSQL.
 */
@Entity
@Table(name = "receta", indexes = {
    @Index(name = "idx_receta_popular", columnList = "popular"),
    @Index(name = "idx_receta_nombre", columnList = "nombre"),
    @Index(name = "idx_receta_tipo", columnList = "tipo"),
    @Index(name = "idx_receta_pais", columnList = "pais"),
    @Index(name = "idx_receta_fecha_publicacion", columnList = "fecha_publicacion")
})
public class Receta {

    /**
     * Enum para el nivel de dificultad de la receta.
     * Debe coincidir con el tipo ENUM en PostgreSQL.
     */
    public enum Dificultad {
        FACIL, MEDIA, DIFICIL
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false, length = 120)
    private String nombre;

    @Column(name = "tipo", nullable = false, length = 60)
    private String tipo;

    @Column(name = "ingredientes", nullable = false, columnDefinition = "TEXT")
    private String ingredientes;

    @Column(name = "pais", nullable = false, length = 60)
    private String pais;

    @Enumerated(EnumType.STRING)
    @Column(name = "dificultad", nullable = false, columnDefinition = "dificultad")
    private Dificultad dificultad;

    @Column(name = "tiempo_min", nullable = false)
    private Integer tiempoMin;

    @Column(name = "popular", nullable = false)
    private Boolean popular = false;

    @Column(name = "fecha_publicacion", nullable = false)
    private LocalDate fechaPublicacion;

    @Column(name = "imagen_url", length = 255)
    private String imagenUrl;

    // Constructores

    public Receta() {
    }

    public Receta(String nombre, String tipo, String ingredientes, String pais,
                  Dificultad dificultad, Integer tiempoMin, Boolean popular,
                  LocalDate fechaPublicacion, String imagenUrl) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.ingredientes = ingredientes;
        this.pais = pais;
        this.dificultad = dificultad;
        this.tiempoMin = tiempoMin;
        this.popular = popular;
        this.fechaPublicacion = fechaPublicacion;
        this.imagenUrl = imagenUrl;
    }

    // Getters y Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getIngredientes() {
        return ingredientes;
    }

    public void setIngredientes(String ingredientes) {
        this.ingredientes = ingredientes;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public Dificultad getDificultad() {
        return dificultad;
    }

    public void setDificultad(Dificultad dificultad) {
        this.dificultad = dificultad;
    }

    public Integer getTiempoMin() {
        return tiempoMin;
    }

    public void setTiempoMin(Integer tiempoMin) {
        this.tiempoMin = tiempoMin;
    }

    public Boolean getPopular() {
        return popular;
    }

    public void setPopular(Boolean popular) {
        this.popular = popular;
    }

    public LocalDate getFechaPublicacion() {
        return fechaPublicacion;
    }

    public void setFechaPublicacion(LocalDate fechaPublicacion) {
        this.fechaPublicacion = fechaPublicacion;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    // equals y hashCode

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Receta receta = (Receta) o;
        return Objects.equals(id, receta.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Receta{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", tipo='" + tipo + '\'' +
                ", pais='" + pais + '\'' +
                ", dificultad=" + dificultad +
                ", tiempoMin=" + tiempoMin +
                ", popular=" + popular +
                ", fechaPublicacion=" + fechaPublicacion +
                '}';
    }
}
