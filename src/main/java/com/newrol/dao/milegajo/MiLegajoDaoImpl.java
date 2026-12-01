package com.newrol.dao.milegajo;

import com.newrol.form.SvHabpdat0Dto;
import org.hibernate.SQLQuery;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.transform.Transformers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository("miLegajoDao")

public class MiLegajoDaoImpl {
    @Autowired
    @Qualifier("sessionFactory2")
    private SessionFactory sessionFactory;

    @Transactional(value = "transactionManager2", readOnly = true)
    public List<Object[]> getLiquidacionesLookup(Integer legajo) {
        Session session = sessionFactory.getCurrentSession();

        String sql = "SELECT t.TABCOD, t.TABITE, t.TABNOM, s.S40A18, s.S40A01 " +
                "FROM nr_infinite_tabpdat2 t " +
                "LEFT JOIN sv_usrps40 s ON t.TABITE = s.S40A18 " +
                "WHERE t.TABCOD = 'EMP' " +
                "AND s.S40A01 = :legajo ORDER BY t.tabite ASC";

        List<Object[]> resultados = session.createSQLQuery(sql)
                .setParameter("legajo", legajo)
                .list();

        System.out.println("LOOKUP - Legajo: " + legajo);
        System.out.println("LOOKUP - Cantidad empresas: " + resultados.size());

        return resultados;
    }
    @Transactional(value = "transactionManager2", readOnly = true)
    public List<SvHabpdat0Dto> buscarLiquidaciones(String habtip, String habest,String codigoEmpresa) {

        Session session = sessionFactory.getCurrentSession();

        String sql = "SELECT " +
                "HABTIP as habtip, " +
                "HABEMP as habemp, " +
                "LPAD(HABSEC, 2, '0') AS habsec, " +
                "HABPRO as habpro, " +
                "HABDES as habdes, " +
                "HABPEL as habpel, " +
                "HABMES as harmes, " +
                "HABAÑO as habaño, " +
                "HABFES as habfes, " +
                "HABBAN as habban, " +
                "HABFED as habfed, " +
                "HABPED as harped, " +
                "HABLEG as hableg, " +
                "HABSEL as habsel, " +
                "HABAUT as habaut, " +
                "HABNOV as habnov, " +
                "HABSUB as habsub, " +
                "HABPRC as habprc, " +
                "HABSEG as habseg, " +
                "HABEST as habest, " +
                "HABSBS as habsbs, " +
                "HABCTB as habctb, " +
                "HABTIT as habtit, " +
                "HABEMT as habemt, " +
                "HABSET as habset, " +
                "HABPRT as harprt, " +
                "HABCOM as habcom " +
                "FROM sv_habpdat0 " +
                "WHERE HABTIP = :habtip " +
                "AND HABEMP = :codigoEmpresa ";


        if ("C".equals(habest)) {
            sql += " AND HABEST = 'C' ";
        } else {
            sql += " AND HABEST <> 'C' ";
        }

        SQLQuery query = session.createSQLQuery(sql);
        query.setParameter("habtip", habtip);
        query.setParameter("codigoEmpresa", codigoEmpresa);

        query.setResultTransformer(Transformers.aliasToBean(SvHabpdat0Dto.class));

        return query.list();
    }
}
