package es.iesjaroso.buceo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos del formulario de alta de usuario. */
public class RegistroForm {

    @NotBlank(message = "Elige un nombre de usuario")
    @Size(min = 3, max = 40, message = "Entre 3 y 40 caracteres")
    @Pattern(regexp = "[a-zA-Z0-9._-]+", message = "Solo letras, números, punto, guion y guion bajo")
    private String username;

    @NotBlank(message = "Indica tu nombre")
    @Size(max = 80, message = "Máximo 80 caracteres")
    private String nombre;

    @NotBlank(message = "Escribe una contraseña")
    @Size(min = 8, max = 72, message = "Entre 8 y 72 caracteres") // 72: límite de BCrypt
    private String password;

    @NotBlank(message = "Repite la contraseña")
    private String confirmacion;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getConfirmacion() { return confirmacion; }
    public void setConfirmacion(String confirmacion) { this.confirmacion = confirmacion; }
}
