package es.iesjaroso.buceo.web;

import es.iesjaroso.buceo.dto.RegistroForm;
import es.iesjaroso.buceo.servicio.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/registro")
public class RegistroController {

    private final UsuarioService usuarioService;

    public RegistroController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String formulario(Model model) {
        model.addAttribute("registro", new RegistroForm());
        return "registro";
    }

    @PostMapping
        public String registrar(@Valid @ModelAttribute("registro") RegistroForm form,
                                BindingResult errores,
                                RedirectAttributes flash) {
            // Validaciones que dependen de varios campos o de la base de datos
            if (!errores.hasFieldErrors("confirmacion")
                    && form.getPassword() != null && !form.getPassword().equals(form.getConfirmacion())) {
                errores.rejectValue("confirmacion", "noCoincide", "Las contraseñas no coinciden");
            }
            if (!errores.hasFieldErrors("username") && usuarioService.existe(form.getUsername().trim())) {
                errores.rejectValue("username", "duplicado", "Ese nombre de usuario ya está cogido");
            }
            if (errores.hasErrors()) {
                return "registro";
            }

            usuarioService.registrar(form);
            flash.addFlashAttribute("mensaje", "Cuenta creada. Ya puedes iniciar sesión.");
            return "redirect:/login";
        }
}
