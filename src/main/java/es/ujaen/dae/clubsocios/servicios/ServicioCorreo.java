package es.ujaen.dae.clubsocios.servicios;

import es.ujaen.dae.clubsocios.entidades.Actividad;
import es.ujaen.dae.clubsocios.entidades.Solicitud;
import es.ujaen.dae.clubsocios.entidades.Usuario;
import es.ujaen.dae.clubsocios.repositorios.RepositorioActividades;
import jakarta.validation.constraints.NotNull;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ServicioCorreo {

    @Autowired
    private JavaMailSender emailSender;

    @Autowired
    private RepositorioActividades repositorioActividades;

    // Método para enviar un correo simple
    public void enviarCorreo(String destinatario, String asunto, String texto) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(destinatario);
        message.setSubject(asunto);
        message.setText(texto);

        try {
            emailSender.send(message);
        } catch (MailSendException ex) {
            // Si no se ha podido enviar el mail (servidor offline), se ignora
        }
    }


    @Transactional
    public void notificarEstadoFinalSolicitudes() {
        StringBuilder mensaje = new StringBuilder();
        String asunto = "Estado Final de Solicitudes";
        String email = "directivo@mail.es";

        // Actividades con fecha de fin de inscripción del día anterior. A tener en cuenta que este método se llamará
        // después de ejecutar revisarSolicitudesAutomaticamente, que revisa las solicitudes del día anterior (se ejecuta a las 00:01)
        List<Long> ids = repositorioActividades.obtenerIdsDeActividadesConFinDeInscripcion(LocalDate.now().minusDays(1));
        for (long id : ids) {
            Actividad actividad = repositorioActividades.buscarActividadPorId(id).get();
            if (actividad.getSolicitudes() != null && actividad.getSolicitudes().size() > 0) {
                mensaje.append("\n\n");
                mensaje.append("Actividad: ")
                        .append(actividad.getTitulo())
                        .append(" con ")
                        .append(actividad.getPlazasDisponibles())
                        .append(" plazas disponibles")
                        .append("\n");
                final LocalDate fechaActual = LocalDate.now();
                if (actividad.getFechaFinInscripcion().isAfter(fechaActual) || actividad.getFechaFinInscripcion().isEqual(fechaActual)) {
                    List<Solicitud> solicitudes = actividad.getSolicitudes();
                    for (Solicitud solicitud : solicitudes) {
                        mensaje.append("Solicitud: ")
                                .append(solicitud.getId())
                                .append(" con estado: ");
                        if (solicitud.getNAcompaniantes() <= solicitud.getPlazasConcedidas()) {
                            mensaje.append("Inscrito")
                                    .append("\n");

                        } else {
                            mensaje.append("En lista de espera con ")
                                    .append(solicitud.getNAcompaniantes() - solicitud.getPlazasConcedidas())
                                    .append("plazas pendientes")
                                    .append("\n");
                        }

                    }
                    enviarCorreo(email, asunto, String.valueOf(mensaje));
                }
            }
        }
    }


    /**
     * @brief Notifica via email el estado de la solicitud
     * @param socio
     */
    public void notificarEstadoSolicitud(@NotNull Usuario socio) {
        List<Solicitud> solicitudesUsuario = repositorioActividades.obtenerSolicitudesDeUsuarioId(socio.getEmail());
        if (!solicitudesUsuario.isEmpty()) {
            String estado;
            int calculo;
            // Obtener la última solicitud
            Solicitud ultimaSolicitud = solicitudesUsuario.get(solicitudesUsuario.size() - 1);
            System.out.println(ultimaSolicitud.getPlazasConcedidas() + " - " + ultimaSolicitud.getNAcompaniantes());
            // Determinar el estado según la última solicitud
            if (ultimaSolicitud.getNAcompaniantes()<=ultimaSolicitud.getPlazasConcedidas()) {
                estado = "Inscrito";
            } else{
                calculo = ultimaSolicitud.getNAcompaniantes()-ultimaSolicitud.getPlazasConcedidas();
                estado = "En lista de espera" + ", queda(n) " + calculo + " plaza(s) pendiente(s)";
            }

            // Construir el mensaje después de determinar el estado
            String mensaje = "Hola, " + socio.getEmail() + ". " +
                    " " +
                    "Su última solicitud está en estado: " + estado;
            String asunto = "Estado de solicitud iniciada";

            enviarCorreo(socio.getEmail(), asunto, mensaje);

        } else {
            System.out.println("No hay solicitud");
        }
    }
}
