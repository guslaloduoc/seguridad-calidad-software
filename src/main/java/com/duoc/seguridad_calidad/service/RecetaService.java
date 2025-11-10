package com.duoc.seguridad_calidad.service;

import com.duoc.seguridad_calidad.model.Receta;
import com.duoc.seguridad_calidad.repository.RecetaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Servicio de lógica de negocio para las recetas.
 * Proporciona métodos para operaciones CRUD y búsquedas específicas.
 */
@Service
@Transactional(readOnly = true)
public class RecetaService {

    private final RecetaRepository recetaRepository;

    @Autowired
    public RecetaService(RecetaRepository recetaRepository) {
        this.recetaRepository = recetaRepository;
    }

    /**
     * Obtiene todas las recetas del sistema.
     * @return Lista de todas las recetas
     */
    public List<Receta> obtenerTodas() {
        return recetaRepository.findAllByOrderByFechaPublicacionDesc();
    }

    /**
     * Obtiene las recetas más recientes (publicadas en los últimos 30 días).
     * @return Lista de recetas recientes
     */
    public List<Receta> recientes() {
        LocalDate hace30Dias = LocalDate.now().minusDays(30);
        return recetaRepository.findByFechaPublicacionAfterOrderByFechaPublicacionDesc(hace30Dias);
    }

    /**
     * Obtiene las recetas marcadas como populares.
     * @return Lista de recetas populares
     */
    public List<Receta> populares() {
        return recetaRepository.findByPopularTrueOrderByFechaPublicacionDesc();
    }

    /**
     * Busca recetas aplicando múltiples filtros opcionales.
     * Todos los parámetros son opcionales (pueden ser null o vacíos).
     *
     * @param nombre Nombre de la receta (búsqueda parcial)
     * @param tipo Tipo de receta
     * @param ingredientes Ingredientes a buscar (búsqueda parcial)
     * @param pais País de origen
     * @param dificultad Nivel de dificultad
     * @return Lista de recetas que cumplen con los criterios
     */
    public List<Receta> buscar(String nombre, String tipo, String ingredientes, String pais, String dificultad) {
        // Sanitizar parámetros vacíos a null para la consulta
        String nombreLimpio = (nombre != null && nombre.trim().isEmpty()) ? null : nombre;
        String tipoLimpio = (tipo != null && tipo.trim().isEmpty()) ? null : tipo;
        String ingredientesLimpio = (ingredientes != null && ingredientes.trim().isEmpty()) ? null : ingredientes;
        String paisLimpio = (pais != null && pais.trim().isEmpty()) ? null : pais;
        String dificultadLimpia = (dificultad != null && dificultad.trim().isEmpty()) ? null : dificultad;

        return recetaRepository.buscarConFiltros(
            nombreLimpio,
            tipoLimpio,
            ingredientesLimpio,
            paisLimpio,
            dificultadLimpia
        );
    }

    /**
     * Obtiene el detalle de una receta por su ID.
     *
     * @param id ID de la receta
     * @return Optional con la receta si existe, vacío si no
     */
    public Optional<Receta> detalle(Long id) {
        if (id == null || id <= 0) {
            return Optional.empty();
        }
        return recetaRepository.findById(id);
    }

    /**
     * Guarda o actualiza una receta.
     *
     * @param receta Receta a guardar
     * @return Receta guardada
     */
    @Transactional
    public Receta guardar(Receta receta) {
        if (receta == null) {
            throw new IllegalArgumentException("La receta no puede ser null");
        }
        return recetaRepository.save(receta);
    }

    /**
     * Elimina una receta por su ID.
     *
     * @param id ID de la receta a eliminar
     * @return true si se eliminó, false si no existía
     */
    @Transactional
    public boolean eliminar(Long id) {
        if (id == null || id <= 0) {
            return false;
        }
        if (recetaRepository.existsById(id)) {
            recetaRepository.deleteById(id);
            return true;
        }
        return false;
    }

    /**
     * Cuenta el total de recetas en el sistema.
     * @return Número total de recetas
     */
    public long contarTotal() {
        return recetaRepository.count();
    }

    /**
     * Cuenta el total de recetas populares.
     * @return Número de recetas populares
     */
    public long contarPopulares() {
        return recetaRepository.contarPopulares();
    }

    /**
     * Obtiene recetas por tipo específico.
     *
     * @param tipo Tipo de receta
     * @return Lista de recetas del tipo especificado
     */
    public List<Receta> obtenerPorTipo(String tipo) {
        if (tipo == null || tipo.trim().isEmpty()) {
            return List.of();
        }
        return recetaRepository.findByTipo(tipo);
    }

    /**
     * Obtiene recetas por país de origen.
     *
     * @param pais País de origen
     * @return Lista de recetas del país especificado
     */
    public List<Receta> obtenerPorPais(String pais) {
        if (pais == null || pais.trim().isEmpty()) {
            return List.of();
        }
        return recetaRepository.findByPais(pais);
    }
}
