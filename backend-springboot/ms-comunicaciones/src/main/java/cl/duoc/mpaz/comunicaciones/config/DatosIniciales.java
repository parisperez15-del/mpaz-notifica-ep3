package cl.duoc.mpaz.comunicaciones.config;

import cl.duoc.mpaz.comunicaciones.modelo.Apoderado;
import cl.duoc.mpaz.comunicaciones.modelo.Comunicacion;
import cl.duoc.mpaz.comunicaciones.modelo.Envio;
import cl.duoc.mpaz.comunicaciones.modelo.Estudiante;
import cl.duoc.mpaz.comunicaciones.modelo.Taller;
import cl.duoc.mpaz.comunicaciones.modelo.Usuario;
import cl.duoc.mpaz.comunicaciones.repositorio.ApoderadoRepository;
import cl.duoc.mpaz.comunicaciones.repositorio.ComunicacionRepository;
import cl.duoc.mpaz.comunicaciones.repositorio.EnvioRepository;
import cl.duoc.mpaz.comunicaciones.repositorio.EstudianteRepository;
import cl.duoc.mpaz.comunicaciones.repositorio.TallerRepository;
import cl.duoc.mpaz.comunicaciones.repositorio.UsuarioRepository;
import cl.duoc.mpaz.comunicaciones.servicio.AuthService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Base sintética inicial (100 % ficticia, RNF-04): los mismos datos que MockData.kt de la app.
 * Solo se carga si la base está vacía. Para empezar de cero, borrar la carpeta data/ y reiniciar.
 */
@Component
public class DatosIniciales implements CommandLineRunner {

    private static final String AVISO_FIRMA = "IMPORTANTE: esta autorización requiere firma manuscrita del apoderado. "
            + "Debe firmarse en papel y entregarse en el establecimiento.";

    private final UsuarioRepository usuarios;
    private final TallerRepository talleres;
    private final EstudianteRepository estudiantes;
    private final ApoderadoRepository apoderados;
    private final ComunicacionRepository comunicaciones;
    private final EnvioRepository envios;

    public DatosIniciales(UsuarioRepository usuarios, TallerRepository talleres, EstudianteRepository estudiantes,
                          ApoderadoRepository apoderados, ComunicacionRepository comunicaciones,
                          EnvioRepository envios) {
        this.usuarios = usuarios;
        this.talleres = talleres;
        this.estudiantes = estudiantes;
        this.apoderados = apoderados;
        this.comunicaciones = comunicaciones;
        this.envios = envios;
    }

    @Override
    public void run(String... args) {
        if (usuarios.count() > 0) return;

        usuarios.saveAll(List.of(
                new Usuario("U1", "Inspectoría General (demo)", "inspectoria@mpaznotifica.cl",
                        AuthService.hash("inspectoria123"), "INSPECTORIA_GENERAL", null),
                new Usuario("U2", "Profesor/a Jefe 4° A (demo)", "profesor.4basicoA@mpaznotifica.cl",
                        AuthService.hash("profesor123"), "PROFESOR_JEFE", "4° Básico A"),
                new Usuario("U3", "Profesor/a Jefe 2° A (demo)", "profesor.2basicoA@mpaznotifica.cl",
                        AuthService.hash("profesor123"), "PROFESOR_JEFE", "2° Básico A")));

        talleres.saveAll(List.of(new Taller("T1", "Taller de Robótica"), new Taller("T2", "Taller de Fútbol")));

        List<Apoderado> listaApoderados = List.of(
                new Apoderado("AP1", "Apoderado Ficticio 1", "apoderado1@ejemplo.cl", "+56900000001", "EMAIL"),
                new Apoderado("AP2", "Apoderado Ficticio 2", "apoderado2@ejemplo.cl", "+56900000002", "WHATSAPP"),
                new Apoderado("AP3", "Apoderado Ficticio 3", "apoderado3@ejemplo.cl", "+56900000003", "SMS"),
                new Apoderado("AP4", "Apoderado Ficticio 4", "apoderado4@ejemplo.cl", "+5690000", "SMS"),
                new Apoderado("AP5", "Apoderado Ficticio 5", "apoderado5@ejemplo.cl", "+56900000005", "EMAIL"),
                new Apoderado("AP6", "Apoderado Ficticio 6", "apoderado6@ejemplo.cl", "+56900000006", "WHATSAPP"));
        apoderados.saveAll(listaApoderados);

        estudiantes.saveAll(List.of(
                new Estudiante("E1", "Estudiante Ficticio 1", "4° Básico A", "AP1", List.of("T1")),
                new Estudiante("E2", "Estudiante Ficticio 2", "4° Básico A", "AP2", List.of()),
                new Estudiante("E3", "Estudiante Ficticio 3", "2° Básico A", "AP3", List.of("T2")),
                new Estudiante("E4", "Estudiante Ficticio 4", "8° Básico A", "AP1", List.of("T1", "T2")),
                new Estudiante("E5", "Estudiante Ficticio 5", "4° Básico A", "AP4", List.of("T2")),
                new Estudiante("E6", "Estudiante Ficticio 6", "1° Básico A", "AP5", List.of()),
                new Estudiante("E7", "Estudiante Ficticio 7", "3° Básico A", "AP6", List.of()),
                new Estudiante("E8", "Estudiante Ficticio 8", "5° Básico A", "AP6", List.of())));

        comunicaciones.saveAll(List.of(
                new Comunicacion("C1", "Reunión de apoderados 4° Básico A",
                        "Se cita a reunión de apoderados el viernes a las 18:00 hrs.", "CITACION", "CURSO",
                        "4° Básico A", null, false, "U2", "Profesor/a Jefe 4° A (demo)", "2026-09-01 10:00:00"),
                new Comunicacion("C2", "Salida pedagógica al museo",
                        "Se informa salida pedagógica al museo. La autorización debe firmarse en papel y devolverse "
                                + "al profesor jefe.\n\n" + AVISO_FIRMA,
                        "SALIDA_PEDAGOGICA", "COLEGIO_COMPLETO", null, null, true, "U1",
                        "Inspectoría General (demo)", "2026-09-15 09:30:00"),
                new Comunicacion("C3", "Suspensión de clases por capacitación",
                        "Se informa que el lunes no habrá clases por jornada de capacitación docente.",
                        "INSTITUCIONAL", "COLEGIO_COMPLETO", null, null, false, "U1",
                        "Inspectoría General (demo)", "2026-10-05 08:00:00")));

        List<Envio> lista = new ArrayList<>();
        lista.add(envio("EV1", "C1", "AP1", "EMAIL", true));
        lista.add(envio("EV2", "C1", "AP2", "WHATSAPP", true));
        lista.add(envio("EV3", "C1", "AP4", "SMS", false));
        for (int i = 0; i < listaApoderados.size(); i++) {
            Apoderado a = listaApoderados.get(i);
            lista.add(envio("EV" + (4 + i), "C2", a.getId(), "EMAIL", true));
            lista.add(envio("EV" + (10 + i), "C3", a.getId(), a.getCanalPreferente(), !a.getId().equals("AP4")));
        }
        envios.saveAll(lista);
    }

    private static Envio envio(String id, String comunicacionId, String apoderadoId, String canal, boolean ok) {
        return new Envio(id, comunicacionId, apoderadoId, canal, ok ? "DESPACHADO" : "FALLIDO",
                ok ? "Despachado (simulado)" : "Teléfono inválido o ausente");
    }
}
