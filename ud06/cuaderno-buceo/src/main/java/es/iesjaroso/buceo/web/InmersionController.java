package es.iesjaroso.buceo.web;

import es.iesjaroso.buceo.dto.InmersionForm;
import es.iesjaroso.buceo.modelo.Inmersion;
import es.iesjaroso.buceo.seguridad.UsuarioPrincipal;
import es.iesjaroso.buceo.servicio.InmersionService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * CRUD del cuaderno de inmersiones del usuario autenticado.
 *
 * @AuthenticationPrincipal inyecta el UsuarioPrincipal que Spring Security guardó en la
 * sesión al hacer login: de ahí sacamos el id para filtrar. El id del propietario
 * NUNCA se recibe de la petición (ni de la URL ni del formulario).
 */
@Controller
@RequestMapping("/inmersiones")
public class InmersionController {

    private final InmersionService inmersionService;
    private final VistasRecientes vistasRecientes;

    public InmersionController(InmersionService inmersionService, VistasRecientes vistasRecientes) {
        this.inmersionService = inmersionService;
        this.vistasRecientes = vistasRecientes;
    }

    @GetMapping
    public String listado(@AuthenticationPrincipal UsuarioPrincipal yo, Model model) {
        List<Inmersion> inmersiones = inmersionService.delUsuario(yo.getId());
        model.addAttribute("inmersiones", inmersiones);
        model.addAttribute("profundidadRecord", inmersiones.stream()
                .mapToDouble(Inmersion::getProfundidadMaxima).max().orElse(0));
        model.addAttribute("minutosTotales", inmersiones.stream()
                .mapToInt(Inmersion::getDuracionMinutos).sum());
        return "inmersiones/listado";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, @AuthenticationPrincipal UsuarioPrincipal yo, Model model) {
        Inmersion inmersion = inmersionService.buscar(id, yo.getId());
        vistasRecientes.registrar(yo.getUsername(), inmersion);   // se guarda en la sesión
        model.addAttribute("inmersion", inmersion);
        model.addAttribute("vistasRecientes", vistasRecientes.de(yo.getUsername())); // ya incluye esta
        return "inmersiones/detalle";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("form", new InmersionForm());
        model.addAttribute("accion", "/inmersiones/nueva");
        return "inmersiones/formulario";
    }

    @PostMapping("/nueva")
    public String crear(@Valid @ModelAttribute("form") InmersionForm form, BindingResult errores,
                        @AuthenticationPrincipal UsuarioPrincipal yo, Model model, RedirectAttributes flash) {
        if (errores.hasErrors()) {
            model.addAttribute("accion", "/inmersiones/nueva");
            return "inmersiones/formulario";
        }
        Inmersion creada = inmersionService.crear(form, yo.getId());
        flash.addFlashAttribute("mensaje", "Inmersión en " + creada.getPuntoBuceo() + " añadida al cuaderno");
        return "redirect:/inmersiones";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, @AuthenticationPrincipal UsuarioPrincipal yo, Model model) {
        Inmersion inmersion = inmersionService.buscar(id, yo.getId());
        model.addAttribute("form", InmersionForm.desde(inmersion));
        model.addAttribute("accion", "/inmersiones/" + id + "/editar");
        return "inmersiones/formulario";
    }

    @PostMapping("/{id}/editar")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("form") InmersionForm form,
                             BindingResult errores, @AuthenticationPrincipal UsuarioPrincipal yo,
                             Model model, RedirectAttributes flash) {
        if (errores.hasErrors()) {
            model.addAttribute("accion", "/inmersiones/" + id + "/editar");
            return "inmersiones/formulario";
        }
        inmersionService.actualizar(id, form, yo.getId());
        flash.addFlashAttribute("mensaje", "Inmersión actualizada");
        return "redirect:/inmersiones/" + id;
    }

    /** Borrado solo por POST: un GET nunca debe modificar datos (y así lleva token CSRF). */
    @PostMapping("/{id}/borrar")
    public String borrar(@PathVariable Long id, @AuthenticationPrincipal UsuarioPrincipal yo,
                         RedirectAttributes flash) {
        inmersionService.borrar(id, yo.getId());
        vistasRecientes.quitar(id);
        flash.addFlashAttribute("mensaje", "Inmersión eliminada");
        return "redirect:/inmersiones";
    }
}
