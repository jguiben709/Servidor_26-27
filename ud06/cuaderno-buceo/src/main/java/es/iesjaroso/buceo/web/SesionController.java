package es.iesjaroso.buceo.web;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.List;

/**
 * Página didáctica "Mi sesión": enseña qué hay dentro de la HttpSession.
 * Útil para ver que el id cambia al hacer login (fijación de sesión) y que el
 * SecurityContext y el bean de vistas recientes viven ahí.
 */
@Controller
public class SesionController {

    @GetMapping("/mi-sesion")
    public String miSesion(HttpSession session, Model model) {
        // Contador propio guardado directamente en la sesión con setAttribute
        Integer visitas = (Integer) session.getAttribute("visitasMiSesion");
        visitas = (visitas == null) ? 1 : visitas + 1;
        session.setAttribute("visitasMiSesion", visitas);

        List<String> atributos = Collections.list(session.getAttributeNames());

        model.addAttribute("idSesion", session.getId());
        model.addAttribute("creada", aFecha(session.getCreationTime()));
        model.addAttribute("ultimoAcceso", aFecha(session.getLastAccessedTime()));
        model.addAttribute("caducaTrasMinutos", session.getMaxInactiveInterval() / 60);
        model.addAttribute("atributos", atributos);
        model.addAttribute("visitas", visitas);
        return "mi-sesion";
    }

    private static LocalDateTime aFecha(long millis) {
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(millis), ZoneId.systemDefault());
    }
}
