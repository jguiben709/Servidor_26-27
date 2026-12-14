package es.iesjaroso.buceo.config;

import es.iesjaroso.buceo.modelo.Inmersion;
import es.iesjaroso.buceo.modelo.Rol;
import es.iesjaroso.buceo.modelo.Usuario;
import es.iesjaroso.buceo.repositorio.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Carga usuarios y datos de prueba al arrancar.
 *
 * Se hace en Java y no con data.sql porque las contraseñas tienen que guardarse
 * ya cifradas con el PasswordEncoder de la aplicación.
 *
 * Usuarios de prueba:  admin / admin1234 (ADMIN) · ana / ana12345 · luis / luis1234
 */
@Component
public class DatosIniciales implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatosIniciales.class);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public DatosIniciales(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarioRepository.count() > 0) {
            return;
        }

        var admin = new Usuario("admin", passwordEncoder.encode("admin1234"), "Administración del club", Rol.ADMIN);

        var ana = new Usuario("ana", passwordEncoder.encode("ana12345"), "Ana Martínez", Rol.USER);
        ana.anadirInmersion(new Inmersion(LocalDate.now().minusDays(40), "Isleta del Moro", 18.5, 52,
                "Mucha visibilidad. Meros y una morena en la piedra grande."));
        ana.anadirInmersion(new Inmersion(LocalDate.now().minusDays(25), "Cala de San Pedro", 12.0, 61,
                "Pradera de posidonia en buen estado."));
        ana.anadirInmersion(new Inmersion(LocalDate.now().minusDays(6), "Las Negras", 24.3, 45,
                "Algo de corriente en el primer tramo."));

        var luis = new Usuario("luis", passwordEncoder.encode("luis1234"), "Luis Fernández", Rol.USER);
        luis.anadirInmersion(new Inmersion(LocalDate.now().minusDays(30), "Agua Amarga", 15.0, 48,
                "Primera inmersión tras el curso Open Water."));
        luis.anadirInmersion(new Inmersion(LocalDate.now().minusDays(3), "Los Escullos", 9.8, 70,
                "Inmersión tranquila, fotos de nudibranquios."));

        usuarioRepository.save(admin);
        usuarioRepository.save(ana);
        usuarioRepository.save(luis);   // las inmersiones se guardan en cascada

        log.info("Datos de prueba cargados: admin/admin1234 (ADMIN), ana/ana12345, luis/luis1234");
    }
}
