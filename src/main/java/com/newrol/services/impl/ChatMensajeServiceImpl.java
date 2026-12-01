package com.newrol.services.impl;

import com.newrol.dao.ChatMensajeDao;
import com.newrol.dao.UsuarioDao;
import com.newrol.model.ChatMensaje;
import com.newrol.model.Usuario;
import com.newrol.services.ChatMensajeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;
import java.util.UUID;
import java.util.Date;
import java.util.List;

@Service("chatMensajeService")
@Transactional
public class ChatMensajeServiceImpl implements ChatMensajeService {

    @Autowired
    private ChatMensajeDao chatMensajeDao;
    @Autowired
    private UsuarioDao usuarioDao;

    @Autowired
    private PlatformTransactionManager transactionManager;



    @Override
    public void guardar(ChatMensaje chatMensaje) {
        chatMensajeDao.save(chatMensaje);
    }

    @Override
    public List<ChatMensaje> getMensajesEntreUsuarios(Long emisorIdUsuario, Long receptorIdUsuario) {

        return chatMensajeDao.getMensajesEntreUsuarios(
                emisorIdUsuario,
                receptorIdUsuario
        );
    }

    @Override
    public List<ChatMensaje> getMensajesPorEquipo(
            Integer idEquipo,
            Long receptorIdUsuario) {

        return chatMensajeDao.getMensajesPorEquipo(
                idEquipo,
                receptorIdUsuario
        );
    }

    @Override
    public void marcarMensajesLeidos(Long emisor, Long receptor) {
        chatMensajeDao.marcarMensajesLeidos(emisor, receptor);
    }

    @Override
    public List<Object[]> getCantidadNoLeidosPorEmisor(Long receptor) {
        return chatMensajeDao.getCantidadNoLeidosPorEmisor(receptor);
    }

    @Override
    public List<Object[]> getCantidadNoLeidosPorEquipo(Long receptor) {

        return chatMensajeDao.getCantidadNoLeidosPorEquipo(receptor);
    }

    @Override
    public void enviarDifusion(Long emisorIdUsuario,
                               Integer idEquipo,
                               String mensaje) {

        List<Usuario> usuarios =
                usuarioDao.getUsersByEquipo(idEquipo);

        // NUEVO: generar un identificador único por envío
        String idDifusion = UUID.randomUUID().toString();

        for (Usuario usuario : usuarios) {

            if (usuario.getId() == emisorIdUsuario.intValue()) {
                continue;
            }

            ChatMensaje chatMensaje = new ChatMensaje();

            chatMensaje.setEmisorIdUsuario(emisorIdUsuario);
            chatMensaje.setReceptorIdUsuario(
                    Long.valueOf(usuario.getId())
            );

            chatMensaje.setMensaje(mensaje);
            chatMensaje.setFechaHora(new Date());
            chatMensaje.setLeido(0);

            chatMensaje.setIdEquipo(idEquipo);
            chatMensaje.setEsDifusion(1);

            // NUEVO: mismo ID para todos los destinatarios
            chatMensaje.setIdDifusion(idDifusion);

            chatMensajeDao.save(chatMensaje);
        }
    }

    @Override
    public List<Object[]> getUltimaActividadPorUsuario(Long usuarioId) {
        return chatMensajeDao.getUltimaActividadPorUsuario(usuarioId);
    }

    @Override
    public List<ChatMensaje> getMensajesPendientesNotificacion() {

        TransactionTemplate transactionTemplate =
                new TransactionTemplate(transactionManager);

        transactionTemplate.setReadOnly(true);

        return transactionTemplate.execute(
                new TransactionCallback<List<ChatMensaje>>() {

                    @Override
                    public List<ChatMensaje> doInTransaction(
                            TransactionStatus status) {

                        return chatMensajeDao
                                .getMensajesPendientesNotificacion();
                    }
                }
        );
    }
    @Override
    public void marcarNotificacionEmail(
            Long idMensaje,
            Date fecha) {

        chatMensajeDao.marcarNotificacionEmail(
                idMensaje,
                fecha
        );
    }
    @Override
    public void marcarDifusionLeida(Integer idEquipo, Long receptor) {

        chatMensajeDao.marcarDifusionLeida(idEquipo, receptor);
    }

}