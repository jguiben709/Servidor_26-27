package es.iesjaroso.buceo;

import es.iesjaroso.buceo.repositorio.InmersionRepository;
import es.iesjaroso.buceo.repositorio.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * "Ataque controlado" automatizado: comprueba que la seguridad hace lo que decimos.
 * Usa los usuarios de prueba que carga DatosIniciales.
 */
@SpringBootTest
class SeguridadTest {

    @Autowired WebApplicationContext context;
    @Autowired UsuarioRepository usuarioRepository;
    @Autowired InmersionRepository inmersionRepository;

    MockMvc mvc;

    @BeforeEach
    void preparar() {
        // MockMvc con la cadena de filtros de Spring Security aplicada
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void anonimoEsRedirigidoAlLogin() throws Exception {
        mvc.perform(get("/inmersiones"))
           .andExpect(status().is3xxRedirection())
           .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void paginasPublicasAccesiblesSinLogin() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
        mvc.perform(get("/login")).andExpect(status().isOk());
        mvc.perform(get("/registro")).andExpect(status().isOk());
    }

    @Test
    void loginCorrectoAutentica() throws Exception {
        mvc.perform(formLogin("/login").user("ana").password("ana12345"))
           .andExpect(authenticated().withUsername("ana").withRoles("USER"))
           .andExpect(redirectedUrl("/inmersiones"));
    }

    @Test
    void loginIncorrectoNoAutentica() throws Exception {
        mvc.perform(formLogin("/login").user("ana").password("mala"))
           .andExpect(unauthenticated())
           .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    @WithUserDetails("ana")
    void cadaUsuarioVeSoloSusInmersiones() throws Exception {
        mvc.perform(get("/inmersiones"))
           .andExpect(status().isOk())
           .andExpect(content().string(containsString("Isleta del Moro")))     // de ana
           .andExpect(content().string(not(containsString("Agua Amarga")))); // de luis
    }

    @Test
    @WithUserDetails("ana")
    void detalleDeInmersionSeRenderiza() throws Exception {
        Long id = usuarioRepository.findByUsername("ana")
                .map(u -> inmersionRepository.findByUsuarioIdOrderByFechaDesc(u.getId()).getFirst().getId())
                .orElseThrow();

        mvc.perform(get("/inmersiones/" + id))
           .andExpect(status().isOk());
    }

    @Test
    @WithUserDetails("ana")
    void noSePuedeVerLaInmersionDeOtroCambiandoElId() throws Exception {
        Long idDeLuis = usuarioRepository.findByUsername("luis")
                .map(u -> inmersionRepository.findByUsuarioIdOrderByFechaDesc(u.getId()).getFirst().getId())
                .orElseThrow();

        mvc.perform(get("/inmersiones/" + idDeLuis))
           .andExpect(status().isNotFound());
    }

    @Test
    @WithUserDetails("ana")
    void usuarioSinRolAdminRecibe403() throws Exception {
        mvc.perform(get("/admin"))
           .andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails("admin")
    void adminEntraEnElPanel() throws Exception {
        mvc.perform(get("/admin"))
           .andExpect(status().isOk())
           .andExpect(content().string(containsString("Agua Amarga")));
    }

    @Test
    @WithUserDetails("ana")
    void postSinTokenCsrfEsRechazado() throws Exception {
        mvc.perform(post("/inmersiones/nueva").param("puntoBuceo", "Intento CSRF"))
           .andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails("ana")
    void postConTokenCsrfYDatosInvalidosVuelveAlFormulario() throws Exception {
        mvc.perform(post("/inmersiones/nueva").with(csrf()).param("puntoBuceo", ""))
           .andExpect(status().isOk())
           .andExpect(view().name("inmersiones/formulario"));
    }
}
