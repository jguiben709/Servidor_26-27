package es.iesjaroso.buceo.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Páginas públicas: portada, formulario de login y acceso denegado. */
@Controller
public class InicioController {

    @GetMapping("/")
    public String inicio() {
        return "index";
    }

    /** Solo muestra el formulario. El POST /login lo atiende Spring Security. */
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/acceso-denegado")
    public String accesoDenegado() {
        return "acceso-denegado";
    }
}
