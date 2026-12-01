package com.newrol.services;

import com.newrol.model.ChatMensaje;

import java.util.Date;
import java.util.List;

public interface ChatMensajeService {

    public void guardar(ChatMensaje chatMensaje);

    public List<ChatMensaje> getMensajesEntreUsuarios(Long emisorIdUsuario, Long receptorIdUsuario);

    public void marcarMensajesLeidos(Long emisor, Long receptor);

    List<Object[]> getCantidadNoLeidosPorEmisor(Long receptor);
    List<Object[]> getCantidadNoLeidosPorEquipo(Long receptor);
    public void enviarDifusion(Long emisorIdUsuario, Integer idEquipo, String mensaje);

    public List<Object[]> getUltimaActividadPorUsuario(Long usuarioId);

    List<ChatMensaje> getMensajesPendientesNotificacion();
    void marcarNotificacionEmail(
            Long idMensaje,
            Date fecha
    );

    List<ChatMensaje> getMensajesPorEquipo(
            Integer idEquipo,
            Long receptorIdUsuario
    );
    void marcarDifusionLeida(Integer idEquipo, Long receptor);


}
