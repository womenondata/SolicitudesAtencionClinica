package com.clinica.solicitudes.infraestructura.config;

import com.clinica.solicitudes.aplicacion.casouso.AsignarMedicoServicio;
import com.clinica.solicitudes.aplicacion.casouso.CerrarSolicitudServicio;
import com.clinica.solicitudes.aplicacion.casouso.ConsultarSolicitudesServicio;
import com.clinica.solicitudes.aplicacion.casouso.GestionarMedicosServicio;
import com.clinica.solicitudes.aplicacion.casouso.RegistrarSolicitudServicio;
import com.clinica.solicitudes.aplicacion.casouso.RevisarSolicitudServicio;
import com.clinica.solicitudes.aplicacion.puerto.entrada.AsignarMedico;
import com.clinica.solicitudes.aplicacion.puerto.entrada.CerrarSolicitud;
import com.clinica.solicitudes.aplicacion.puerto.entrada.ConsultarSolicitudes;
import com.clinica.solicitudes.aplicacion.puerto.entrada.GestionarMedicos;
import com.clinica.solicitudes.aplicacion.puerto.entrada.NuevoMedico;
import com.clinica.solicitudes.aplicacion.puerto.entrada.RegistrarSolicitud;
import com.clinica.solicitudes.aplicacion.puerto.entrada.RevisarSolicitud;
import com.clinica.solicitudes.aplicacion.puerto.salida.MedicoRepositorio;
import com.clinica.solicitudes.aplicacion.puerto.salida.NotificadorPort;
import com.clinica.solicitudes.aplicacion.puerto.salida.SolicitudRepositorio;
import com.clinica.solicitudes.aplicacion.puerto.salida.Transacciones;
import com.clinica.solicitudes.dominio.PoliticaPrioridad;
import com.clinica.solicitudes.dominio.PoliticaPrioridadPorSintomas;
import com.clinica.solicitudes.infraestructura.notificacion.NotificadorRegistro;
import com.clinica.solicitudes.infraestructura.persistencia.MedicoJpaRepository;
import com.clinica.solicitudes.infraestructura.persistencia.MedicoRepositorioJpa;
import com.clinica.solicitudes.infraestructura.persistencia.SolicitudJpaRepository;
import com.clinica.solicitudes.infraestructura.persistencia.SolicitudRepositorioJpa;
import com.clinica.solicitudes.infraestructura.transaccion.TransaccionesSpring;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Raiz de composicion: el unico lugar que conoce todas las capas. Elige los adaptadores y se los entrega a los
 * casos de uso, que solo ven puertos. Cambiar la base de datos o el canal de notificacion es cambiar un @Bean.
 */
@Configuration
@EnableConfigurationProperties(PropiedadesClinica.class)
public class ConfiguracionClinica {

    @Bean
    Clock reloj() {
        return Clock.systemUTC();
    }

    @Bean
    Supplier<UUID> generadorIds() {
        return UUID::randomUUID;
    }

    @Bean
    PoliticaPrioridad politicaPrioridad(PropiedadesClinica propiedades) {
        return new PoliticaPrioridadPorSintomas(propiedades.prioridad().terminosAlta(),
                propiedades.prioridad().terminosMedia());
    }

    @Bean
    Transacciones transacciones(PlatformTransactionManager gestor) {
        return new TransaccionesSpring(new TransactionTemplate(gestor));
    }

    @Bean
    NotificadorPort notificador() {
        return new NotificadorRegistro();
    }

    @Bean
    SolicitudRepositorio solicitudRepositorio(SolicitudJpaRepository jpa) {
        return new SolicitudRepositorioJpa(jpa);
    }

    @Bean
    MedicoRepositorio medicoRepositorio(MedicoJpaRepository jpa) {
        return new MedicoRepositorioJpa(jpa);
    }

    @Bean
    RegistrarSolicitud registrarSolicitud(SolicitudRepositorio repositorio, PoliticaPrioridad politica,
                                          Transacciones transacciones, NotificadorPort notificador, Clock reloj,
                                          Supplier<UUID> generadorIds) {
        return new RegistrarSolicitudServicio(repositorio, politica, transacciones, notificador, reloj, generadorIds);
    }

    @Bean
    RevisarSolicitud revisarSolicitud(SolicitudRepositorio repositorio, Transacciones transacciones,
                                      NotificadorPort notificador, Clock reloj) {
        return new RevisarSolicitudServicio(repositorio, transacciones, notificador, reloj);
    }

    @Bean
    AsignarMedico asignarMedico(SolicitudRepositorio solicitudes, MedicoRepositorio medicos,
                                Transacciones transacciones, NotificadorPort notificador, Clock reloj) {
        return new AsignarMedicoServicio(solicitudes, medicos, transacciones, notificador, reloj);
    }

    @Bean
    CerrarSolicitud cerrarSolicitud(SolicitudRepositorio solicitudes, MedicoRepositorio medicos,
                                    Transacciones transacciones, NotificadorPort notificador, Clock reloj) {
        return new CerrarSolicitudServicio(solicitudes, medicos, transacciones, notificador, reloj);
    }

    @Bean
    ConsultarSolicitudes consultarSolicitudes(SolicitudRepositorio repositorio) {
        return new ConsultarSolicitudesServicio(repositorio);
    }

    @Bean
    GestionarMedicos gestionarMedicos(MedicoRepositorio repositorio, Transacciones transacciones,
                                      Supplier<UUID> generadorIds) {
        return new GestionarMedicosServicio(repositorio, transacciones, generadorIds);
    }

    /** Carga los medicos de clinica.medicos-iniciales si la tabla esta vacia. Desactivable en produccion. */
    @Bean
    @ConditionalOnProperty(name = "clinica.carga-inicial", havingValue = "true", matchIfMissing = true)
    ApplicationRunner cargaInicialMedicos(PropiedadesClinica propiedades, GestionarMedicos medicos) {
        return argumentos -> {
            if (medicos.listar(java.util.Optional.empty()).isEmpty()) {
                propiedades.medicosIniciales()
                        .forEach(m -> medicos.registrar(new NuevoMedico(m.nombre(), m.especialidad())));
            }
        };
    }
}
