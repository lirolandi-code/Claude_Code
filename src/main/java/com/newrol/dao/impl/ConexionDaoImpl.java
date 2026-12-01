package com.newrol.dao.impl;

import com.newrol.dao.ConexionDao;
import com.newrol.model.Conexion;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Transactional
@Repository("conexionDao")
public class ConexionDaoImpl extends GenericDaoImpl<Conexion> implements ConexionDao {

    private SessionFactory sessionFactory;

    @Autowired
    public ConexionDaoImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    protected Class<Conexion> getEntityClass() {
        return Conexion.class;
    }

    @Override
    public Serializable saveManual(Conexion ent) {
        return null;
    }

    @Override
    public Integer getLastId() {
        final Session session =  sessionFactory.getCurrentSession();
        Integer lastId = (int) ((BigInteger) session.createSQLQuery("SELECT LAST_INSERT_ID()").uniqueResult()).longValue();
        return lastId;
    }

    @Override
    public List<Conexion> getAllDistinctSessions() {
        final Session session =  sessionFactory.getCurrentSession();
        List<Object[]> objects = session.createSQLQuery("SELECT Id, IdSesionSV, FechaHoraUltimaActividad\n" +
                "FROM conexiones c1\n" +
                "GROUP BY Id, IdSesionSV, FechaHoraUltimaActividad\n" +
                "HAVING FechaHoraUltimaActividad = (SELECT MAX(FechaHoraUltimaActividad) FROM conexiones c2 WHERE c1.IdSesionSV = c2.IdSesionSV)").list();
        List<Conexion> conexiones = new ArrayList<Conexion>();
        for(int i = 0; i<objects.size(); i++) {
            Conexion conexion = new Conexion();
            conexion.setId((int) objects.get(i)[0]);
            conexion.setIdSesionSV((String) objects.get(i)[1]);
            conexion.setFechaHoraUltimaActividad((Date) objects.get(i)[2]);
            conexiones.add(conexion);
        }
        return conexiones;
    }

    @Override
    public void deleteBySessionId(String sessionId) {
        Criteria ct = getSession().createCriteria(getEntityClass());
        List<Conexion> conexionList = ct.add(Restrictions.eq("idSesionSV", sessionId)).list();
        for(Conexion conexion : conexionList) {
            getSession().delete(conexion);
        }
    }
}
