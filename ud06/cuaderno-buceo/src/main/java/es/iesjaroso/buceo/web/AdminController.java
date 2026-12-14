package es.iesjaroso.buceo.web;

import es.iesjaroso.buceo.servicio.InmersionService;
import es.iesjaroso.buceo.servicio.UsuarioService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Panel de administración. Está protegido tres veces:
 *  1. Regla de URL en SecurityConfig: /admin/** -> hasRole("ADMIN").
 *  2. @PreAuthorize en este controlador.
 *  3. @PreAuthorize en los métodos de servicio que usa.
 * Ocultar el enlace en la vista (sec:authorize) es comodidad, no seguridad.
 */
@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UsuarioService usuarioService;
    private final InmersionService inmersionService;

    public AdminController(UsuarioService usuarioService, InmersionService inmersionService) {
        this.usuarioService = usuarioService;
        this.inmersionService = inmersionService;
    }

    @GetMapping
    public String panel(Model model) {
        model.addAttribute("usuarios", usuarioService.resumen());
        model.addAttribute("inmersiones", inmersionService.todas());
        return "admin/panel";
    }
}
