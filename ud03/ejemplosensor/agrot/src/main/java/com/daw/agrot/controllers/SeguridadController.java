package com.daw.agrot.controllers;

import org.springframework.stereotype.Controller;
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

}
