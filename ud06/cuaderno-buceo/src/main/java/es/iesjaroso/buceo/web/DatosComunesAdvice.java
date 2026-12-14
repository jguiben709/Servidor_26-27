package es.iesjaroso.buceo.web;

import es.iesjaroso.buceo.seguridad.UsuarioPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

/**
 * Añade al modelo de TODAS las páginas la lista de "vistas recientemente" de la sesión,
 * para pintarla en la barra lateral del layout común.
 */
@ControllerAdvice
public class DatosComunesAdvice {

    private final VistasRecientes vistasRecientes;

    public DatosComunesAdvice(VistasRecientes vistasRecientes) {
        // Se inyecta un proxy: en cada petición delega en la instancia de la sesión actual
        this.vistasRecientes = vistasRecientes;
    }

    @ModelAttribute("vistasRecientes")
    public List<VistasRecientes.Vista> vistasRecientes(@AuthenticationPrincipal UsuarioPrincipal yo) {
        // Usuario anónimo -> yo es null. No tocamos el bean para no crear sesiones innecesarias.
        return yo == null ? List.of() : vistasRecientes.de(yo.getUsername());
    }
}
