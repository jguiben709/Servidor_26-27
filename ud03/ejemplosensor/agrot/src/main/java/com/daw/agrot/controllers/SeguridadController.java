package com.daw.agrot.controllers;

import com.daw.agrot.dto.RegistroForm;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SeguridadController {

    @GetMapping("/login")
    public String login() {
        return "seguridad/login";
    }

    @GetMapping("/acceso-denegado")
    public String accesoDenegado() {
        return "seguridad/acceso-denegado";
    }

    @GetMapping("/registro")
    public String registro(Model model) {
        model.addAttribute("registro", new RegistroForm());
        return "seguridad/registro";
    }


}
