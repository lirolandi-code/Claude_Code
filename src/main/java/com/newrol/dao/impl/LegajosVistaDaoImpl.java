package com.newrol.dao.impl;

import java.io.Serializable;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.Query;
import org.hibernate.criterion.Restrictions;
import org.hibernate.type.StandardBasicTypes;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.LegajosVistaDao;
import com.newrol.form.LegajosVistaForm;
import com.newrol.model.LegajosVista;
import com.newrol.model.Usuario;

@Transactional
@Repository("legajosVistaDao")
public class LegajosVistaDaoImpl extends GenericDaoImpl<LegajosVista> implements LegajosVistaDao {
	@Override
	protected Class<LegajosVista> getEntityClass() {
		return LegajosVista.class;
	}

	@Override
	public Serializable saveManual(LegajosVista ent) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<LegajosVista> getAll() {
		Criteria ct = getSession().createCriteria(LegajosVista.class);
		// ct.add(Restrictions.eq("idUsuario", userId));
		// ct.add(Restrictions.eq("idPortal", portalId));
		return (List<LegajosVista>) ct.list();

	}

	@Override
	public LegajosVista getDetalleByLegajo(Integer legajo) {
		// Criteria ct = getSession().createCriteria(LegajosVista.class);
		// ct.add(Restrictions.eq("legajo", legajo));
		// return (LegajosVista) ct.uniqueResult();
		Query query = getSession().createSQLQuery("SELECT * FROM legajos_v WHERE legajo = " + legajo);
		Object[] result = (Object[]) query.uniqueResult();
		LegajosVista detalle = new LegajosVista();
		int i = 0;
		if( result!=null){
			for (Object obj : result) {
				if(i==0){
					detalle.setLegajo((Integer)obj);
				} else if(i==1){
					detalle.setNombre((String)obj);
				} else if(i==2){
					detalle.setFechaNacimiento((String)obj);
				} else if(i==4){
					detalle.setNrodocumento((int)obj);
				} else if(i==5) {
					detalle.setUbicacionfisica_1((String)obj);
				} else if(i==9) {
					detalle.setFechaingreso((String)obj);
				}
				i++;
			}
		}


		return detalle;
	}

}
