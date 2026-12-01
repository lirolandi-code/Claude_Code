package com.newrol.dao.impl;

import com.newrol.dao.ChatMensajeDao;
import com.newrol.model.ChatMensaje;
import org.hibernate.Criteria;
import org.hibernate.Query;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.*;

@Transactional
@Repository("chatMensajeDao")
public class ChatMensajeDaoImpl extends GenericDaoImpl<ChatMensaje> implements ChatMensajeDao {

    @Override
    protected Class<ChatMensaje> getEntityClass() {
        return ChatMensaje.class;
    }

    @Override
    public Serializable saveManual(ChatMensaje ent) {
        return null;
    }

    @Override
    public List<ChatMensaje> getMensajesEntreUsuarios(
            Long emisorIdUsuario,
            Long receptorIdUsuario) {

        Criteria ct = getSession().createCriteria(ChatMensaje.class);

        ct.add(Restrictions.or(
                Restrictions.and(
                        Restrictions.eq("emisorIdUsuario", emisorIdUsuario),
                        Restrictions.eq("receptorIdUsuario", receptorIdUsuario)
                ),
                Restrictions.and(
                        Restrictions.eq("emisorIdUsuario", receptorIdUsuario),
                        Restrictions.eq("receptorIdUsuario", emisorIdUsuario)
                )
        ));

        // NUEVO: excluir mensajes de difusión
        ct.add(Restrictions.or(
                Restrictions.eq("esDifusion", 0),
                Restrictions.isNull("esDifusion")
        ));

        ct.addOrder(Order.asc("fechaHora"));

        return (List<ChatMensaje>) ct.list();
    }
    @Override
    public void marcarMensajesLeidos(Long emisor, Long receptor) {

        Query query = getSession().createSQLQuery(
                "UPDATE chat_mensaje " +
                        "SET leido = 1 " +
                        "WHERE emisor_id_usuario = :emisor " +
                        "AND receptor_id_usuario = :receptor " +
                        "AND leido = 0"
        );

        query.setParameter("emisor", emisor);
        query.setParameter("receptor", receptor);

        query.executeUpdate();
    }

    @Override
    public List<Object[]> getCantidadNoLeidosPorEmisor(Long receptor) {

        Query query = getSession().createSQLQuery(
                "SELECT emisor_id_usuario, COUNT(*) " +
                        "FROM chat_mensaje " +
                        "WHERE receptor_id_usuario = :receptor " +
                        "AND leido = 0 " +
                        "AND (esDifusion = 0 OR esDifusion IS NULL) " +
                        "GROUP BY emisor_id_usuario"
        );

        query.setParameter("receptor", receptor);

        return query.list();
    }

    @Override
    public List<Object[]> getUltimaActividadPorUsuario(Long usuarioId) {

        String sql =
                "SELECT " +
                        "CASE " +
                        "WHEN emisor_id_usuario = :usuario THEN receptor_id_usuario " +
                        "ELSE emisor_id_usuario " +
                        "END AS otro_usuario, " +
                        "MAX(fecha_hora) AS ultima_fecha " +
                        "FROM chat_mensaje " +
                        "WHERE (emisor_id_usuario = :usuario " +
                        "OR receptor_id_usuario = :usuario) " +
                        "AND (esDifusion = 0 OR esDifusion IS NULL) " +
                        "GROUP BY otro_usuario";

        Query query = getSession().createSQLQuery(sql);
        query.setLong("usuario", usuarioId);

        return query.list();
    }
    @Override
    @SuppressWarnings("unchecked")
    public List<ChatMensaje> getMensajesPendientesNotificacion() {

        Criteria criteria = getSession()
                .createCriteria(ChatMensaje.class);

        criteria.add(Restrictions.eq("leido", 0));

        criteria.add(
                Restrictions.isNull("fechaNotificacionEmail")
        );

        criteria.addOrder(
                Order.asc("receptorIdUsuario")
        );

        criteria.addOrder(
                Order.asc("fechaHora")
        );

        return criteria.list();
    }
    @Override
    public void marcarNotificacionEmail(
            Long idMensaje,
            Date fecha) {

        Query query = getSession().createSQLQuery(
                "UPDATE chat_mensaje " +
                        "SET fecha_notificacion_email = :fecha " +
                        "WHERE id = :idMensaje"
        );

        query.setParameter(
                "fecha",
                fecha
        );

        query.setParameter(
                "idMensaje",
                idMensaje
        );

        query.executeUpdate();
    }
    @Override
    @SuppressWarnings("unchecked")
    public List<ChatMensaje> getMensajesPorEquipo(
            Integer idEquipo,
            Long receptorIdUsuario) {

        Criteria ct = getSession().createCriteria(ChatMensaje.class);

        ct.add(Restrictions.eq("idEquipo", idEquipo));
        ct.add(Restrictions.eq("esDifusion", 1));

        ct.addOrder(Order.asc("fechaHora"));
        ct.addOrder(Order.asc("id"));

        List<ChatMensaje> mensajes = ct.list();

        List<ChatMensaje> resultado = new ArrayList<>();
        Set<String> difusionesVistas = new HashSet<>();

        for (ChatMensaje mensaje : mensajes) {

            String idDifusion = mensaje.getIdDifusion();

            if (idDifusion == null || difusionesVistas.add(idDifusion)) {
                resultado.add(mensaje);
            }
        }

        return resultado;
    }
    @Override
    public List<Object[]> getCantidadNoLeidosPorEquipo(Long receptor) {

        Query query = getSession().createSQLQuery(
                "SELECT idEquipo, " +
                        "SUM(CASE WHEN leido = 0 THEN 1 ELSE 0 END) " +
                        "FROM chat_mensaje " +
                        "WHERE receptor_id_usuario = :receptor " +
                        "AND esDifusion = 1 " +
                        "AND idEquipo IS NOT NULL " +
                        "GROUP BY idEquipo"
        );

        query.setParameter("receptor", receptor);

        return query.list();
    }
    @Override
    public void marcarDifusionLeida(Integer idEquipo, Long receptor) {

        Query query = getSession().createSQLQuery(
                "UPDATE chat_mensaje " +
                        "SET leido = 1 " +
                        "WHERE idEquipo = :idEquipo " +
                        "AND receptor_id_usuario = :receptor " +
                        "AND esDifusion = 1 " +
                        "AND leido = 0"
        );

        query.setParameter("idEquipo", idEquipo);
        query.setParameter("receptor", receptor);

        query.executeUpdate();
    }
}