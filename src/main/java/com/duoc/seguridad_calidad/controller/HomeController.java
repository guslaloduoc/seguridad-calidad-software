package com.duoc.seguridad_calidad.controller;

import com.duoc.seguridad_calidad.model.Receta;
import com.duoc.seguridad_calidad.service.RecetaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

/**
 * Controlador principal de la aplicación de recetas.
 * Maneja las rutas públicas (home, búsqueda) y privadas (detalle).
 */
@Controller
public class HomeController {

    private final RecetaService recetaService;

    @Autowired
    public HomeController(RecetaService recetaService) {
        this.recetaService = recetaService;
    }

    /**
     * Ruta raíz - redirige a /recetas
     */
    @GetMapping("/")
    public String index() {
        return "redirect:/recetas";
    }

    /**
     * Página principal (home) - PÚBLICA
     * Muestra recetas recientes y populares con banners ficticios.
     *
     * @param model Modelo de Spring MVC
     * @param authentication Información de autenticación (opcional)
     * @return Vista recetas.html
     */
    @GetMapping("/recetas")
    public String home(Model model, Authentication authentication) {
        // Obtener recetas recientes y populares
        List<Receta> recetasRecientes = recetaService.recientes();
        List<Receta> recetasPopulares = recetaService.populares();

        // Si no hay recetas recientes suficientes, obtener todas
        if (recetasRecientes.isEmpty()) {
            recetasRecientes = recetaService.obtenerTodas();
            if (recetasRecientes.size() > 6) {
                recetasRecientes = recetasRecientes.subList(0, 6);
            }
        }

        // Agregar al modelo
        model.addAttribute("recetasRecientes", recetasRecientes);
        model.addAttribute("recetasPopulares", recetasPopulares);
        model.addAttribute("totalRecetas", recetaService.contarTotal());
        model.addAttribute("totalPopulares", recetaService.contarPopulares());

        // Información de autenticación (si existe)
        if (authentication != null && authentication.isAuthenticated()) {
            model.addAttribute("usuarioAutenticado", authentication.getName());
        }

        // Banners ficticios para el home
        model.addAttribute("bannerPrincipal", "Descubre las mejores recetas del mundo");
        model.addAttribute("bannerSecundario", "Nuevas recetas cada semana");

        return "recetas";
    }

    /**
     * Página de búsqueda - PÚBLICA
     * Permite buscar recetas por nombre, tipo, ingredientes, país y dificultad.
     *
     * @param nombre Nombre de la receta (opcional)
     * @param tipo Tipo de receta (opcional)
     * @param ingredientes Ingredientes (opcional)
     * @param pais País de origen (opcional)
     * @param dificultad Nivel de dificultad (opcional)
     * @param model Modelo de Spring MVC
     * @return Vista buscar.html
     */
    @GetMapping("/buscar")
    public String buscar(
        @RequestParam(required = false) String nombre,
        @RequestParam(required = false) String tipo,
        @RequestParam(required = false) String ingredientes,
        @RequestParam(required = false) String pais,
        @RequestParam(required = false) String dificultad,
        Model model
    ) {
        // Realizar búsqueda (si hay al menos un parámetro)
        List<Receta> resultados;

        boolean hayFiltros = (nombre != null && !nombre.trim().isEmpty()) ||
                           (tipo != null && !tipo.trim().isEmpty()) ||
                           (ingredientes != null && !ingredientes.trim().isEmpty()) ||
                           (pais != null && !pais.trim().isEmpty()) ||
                           (dificultad != null && !dificultad.trim().isEmpty());

        if (hayFiltros) {
            resultados = recetaService.buscar(nombre, tipo, ingredientes, pais, dificultad);
            model.addAttribute("busquedaRealizada", true);
        } else {
            resultados = List.of();
            model.addAttribute("busquedaRealizada", false);
        }

        // Agregar resultados al modelo
        model.addAttribute("resultados", resultados);
        model.addAttribute("totalResultados", resultados.size());

        // Preservar valores de búsqueda en el formulario
        model.addAttribute("nombreBusqueda", nombre != null ? nombre : "");
        model.addAttribute("tipoBusqueda", tipo != null ? tipo : "");
        model.addAttribute("ingredientesBusqueda", ingredientes != null ? ingredientes : "");
        model.addAttribute("paisBusqueda", pais != null ? pais : "");
        model.addAttribute("dificultadBusqueda", dificultad != null ? dificultad : "");

        return "buscar";
    }

    /**
     * Página de detalle de receta - PRIVADA (requiere autenticación)
     * Muestra toda la información de una receta específica.
     *
     * @param id ID de la receta
     * @param model Modelo de Spring MVC
     * @param redirectAttributes Atributos para redirección
     * @param authentication Información de autenticación
     * @return Vista detalle.html o redirección si no existe
     */
    @GetMapping("/recetas/{id}")
    public String detalle(
        @PathVariable Long id,
        Model model,
        RedirectAttributes redirectAttributes,
        Authentication authentication
    ) {
        // Validar ID
        if (id == null || id <= 0) {
            redirectAttributes.addFlashAttribute("error", "ID de receta inválido");
            return "redirect:/recetas";
        }

        // Buscar receta
        Optional<Receta> recetaOpt = recetaService.detalle(id);

        if (recetaOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Receta no encontrada");
            return "redirect:/recetas";
        }

        Receta receta = recetaOpt.get();

        // Agregar al modelo
        model.addAttribute("receta", receta);
        model.addAttribute("usuarioAutenticado", authentication.getName());

        // Dividir ingredientes en lista (separados por coma)
        String[] ingredientesArray = receta.getIngredientes().split(",");
        model.addAttribute("ingredientesLista", ingredientesArray);

        return "detalle";
    }

    /**
     * Página de login - PÚBLICA
     * Formulario de inicio de sesión.
     *
     * @param error Indica si hubo un error de autenticación
     * @param logout Indica si se realizó un logout exitoso
     * @param model Modelo de Spring MVC
     * @return Vista login.html
     */
    @GetMapping("/login")
    public String login(
        @RequestParam(required = false) String error,
        @RequestParam(required = false) String logout,
        Model model
    ) {
        if (error != null) {
            model.addAttribute("error", "Credenciales inválidas. Por favor, intenta de nuevo.");
        }

        if (logout != null) {
            model.addAttribute("mensaje", "Sesión cerrada exitosamente.");
        }

        return "login";
    }
}
