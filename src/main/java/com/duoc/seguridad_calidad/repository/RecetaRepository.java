package com.duoc.seguridad_calidad.repository;

import com.duoc.seguridad_calidad.model.Receta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repositorio JPA para la entidad Receta.
 * Proporciona métodos de consulta personalizados además de los básicos de JpaRepository.
 */
@Repository
public interface RecetaRepository extends JpaRepository<Receta, Long> {

    /**
     * Encuentra recetas populares ordenadas por fecha de publicación descendente.
     * @return Lista de recetas populares
     */
    List<Receta> findByPopularTrueOrderByFechaPublicacionDesc();

    /**
     * Encuentra las recetas más recientes (últimos 30 días) ordenadas por fecha descendente.
     * @param fechaLimite Fecha límite para considerar una receta como reciente
     * @return Lista de recetas recientes
     */
    List<Receta> findByFechaPublicacionAfterOrderByFechaPublicacionDesc(LocalDate fechaLimite);

    /**
     * Búsqueda avanzada de recetas con filtros opcionales.
     * Todos los parámetros son opcionales (pueden ser null o vacíos).
     *
     * @param nombre Nombre de la receta (búsqueda parcial, case-insensitive)
     * @param tipo Tipo de receta
     * @param ingredientes Ingredientes (búsqueda parcial, case-insensitive)
     * @param pais País de origen
     * @param dificultad Nivel de dificultad
     * @return Lista de recetas que cumplen con los criterios
     */
    @Query("SELECT r FROM Receta r WHERE " +
           "(:nombre IS NULL OR :nombre = '' OR LOWER(r.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))) AND " +
           "(:tipo IS NULL OR :tipo = '' OR r.tipo = :tipo) AND " +
           "(:ingredientes IS NULL OR :ingredientes = '' OR LOWER(r.ingredientes) LIKE LOWER(CONCAT('%', :ingredientes, '%'))) AND " +
           "(:pais IS NULL OR :pais = '' OR r.pais = :pais) AND " +
           "(:dificultad IS NULL OR :dificultad = '' OR CAST(r.dificultad AS string) = :dificultad)")
    List<Receta> buscarConFiltros(
        @Param("nombre") String nombre,
        @Param("tipo") String tipo,
        @Param("ingredientes") String ingredientes,
        @Param("pais") String pais,
        @Param("dificultad") String dificultad
    );

    /**
     * Encuentra recetas por tipo específico.
     * @param tipo Tipo de receta
     * @return Lista de recetas del tipo especificado
     */
    List<Receta> findByTipo(String tipo);

    /**
     * Encuentra recetas por país de origen.
     * @param pais País de origen
     * @return Lista de recetas del país especificado
     */
    List<Receta> findByPais(String pais);

    /**
     * Encuentra recetas por dificultad.
     * @param dificultad Nivel de dificultad
     * @return Lista de recetas con la dificultad especificada
     */
    List<Receta> findByDificultad(Receta.Dificultad dificultad);

    /**
     * Cuenta el número total de recetas populares.
     * @return Número de recetas marcadas como populares
     */
    @Query("SELECT COUNT(r) FROM Receta r WHERE r.popular = true")
    long contarPopulares();

    /**
     * Obtiene todas las recetas ordenadas por fecha de publicación descendente.
     * @return Lista de todas las recetas ordenadas
     */
    List<Receta> findAllByOrderByFechaPublicacionDesc();
}
