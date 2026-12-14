# Cuaderno de buceo · Spring Security (UD6 DWES)

Aplicación de prueba para trabajar sesión, autenticación y autorización con Spring Security.
Cada usuario inicia sesión y ve **solo sus inmersiones**; el administrador ve todo.

**Stack:** Spring Boot 4.2 · Java 25 · Gradle 9 (wrapper) · Thymeleaf + `thymeleaf-extras-springsecurity6` · Spring Data JPA · H2 en memoria.

## Arrancar

```bash
./gradlew bootRun        # Windows: gradlew.bat bootRun
./gradlew test           # pruebas de seguridad
```

Abrir <http://localhost:8080>. Gradle usa una *toolchain* de Java 25: si no la encuentra instalada, avisa.

| Usuario | Contraseña | Rol |
|---|---|---|
| `admin` | `admin1234` | ADMIN |
| `ana` | `ana12345` | USER |
| `luis` | `luis1234` | USER |

Consola H2: <http://localhost:8080/h2-console> · JDBC URL `jdbc:h2:mem:buceo` · usuario `sa`, sin contraseña.
Los datos se regeneran en cada arranque.

## Dónde está cada cosa

| Concepto | Fichero |
|---|---|
| Cadena de filtros, login/logout, reglas por URL, CSRF, fijación de sesión | `config/SecurityConfig.java` |
| `PasswordEncoder` con BCrypt | `config/SecurityConfig.java` |
| `UserDetailsService` contra la tabla `usuarios` | `seguridad/UsuarioDetailsService.java` |
| Principal propio con id y nombre (lo que se guarda en la sesión) | `seguridad/UsuarioPrincipal.java` |
| Registro con validación y contraseña cifrada | `web/RegistroController.java`, `servicio/UsuarioService.java` |
| Filtrado "solo lo mío" | `repositorio/InmersionRepository.java` (`findByIdAndUsuarioId`) |
| Autorización por método `@PreAuthorize` | `web/AdminController.java`, servicios |
| `sec:authorize` / `sec:authentication` en vistas | `templates/fragmentos/layout.html` |
| Bean `@SessionScope` (vistas recientemente) | `web/VistasRecientes.java` |
| `HttpSession` directa (atributos, id, caducidad) | `web/SesionController.java`, `templates/mi-sesion.html` |
| Configuración de la cookie de sesión | `application.properties` |
| Ataque controlado automatizado (302, 403, 404, CSRF) | `src/test/.../SeguridadTest.java` |

## Experimentos para clase

1. **Sin sesión:** abre `/inmersiones` en una ventana privada → te redirige a `/login`.
2. **403:** entra como `ana` y escribe `/admin` en la barra → página de acceso denegado.
3. **Lo ajeno no existe:** como `ana`, abre una inmersión y cambia el número de la URL por uno de `luis` → 404.
4. **Fijación de sesión:** mira el id en *Mi sesión*, cierra sesión, vuelve a entrar → el id ha cambiado.
5. **La sesión se mantiene:** abre varias inmersiones y navega; la lista *Vistas recientemente* te acompaña en todas las páginas. Al cerrar sesión desaparece.
6. **Cookie:** en las herramientas del navegador (Aplicación → Cookies) observa `JSESSIONID` con `HttpOnly` y `SameSite=Lax`. Bórrala a mano y recarga.
7. **CSRF:** en el inspector, borra el `<input type="hidden" name="_csrf">` del formulario de borrar y envíalo → 403.
8. **Contraseñas:** en la consola H2, `SELECT username, password FROM usuarios;` → solo hashes `$2a$10$…`.
9. **Caducidad:** pon `server.servlet.session.timeout=1m`, espera un minuto sin tocar nada y navega.
