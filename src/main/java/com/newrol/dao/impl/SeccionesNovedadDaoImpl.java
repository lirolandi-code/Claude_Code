package com.newrol.dao.impl;

import java.io.Serializable;
import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.SeccionesNovedadDao;
import com.newrol.model.SeccionesNovedad;
@Transactional
@Repository("seccionesNovedadDao")
public class SeccionesNovedadDaoImpl extends GenericDaoImpl<SeccionesNovedad> implements SeccionesNovedadDao{
	@Override
	protected Class<SeccionesNovedad> getEntityClass() {
		return SeccionesNovedad.class;
	}

	@Override
	public List getPasosNovedadByCodNovedad(String codigoNovedad) {
		Criteria ct = getSession().createCriteria(SeccionesNovedad.class);
		ct.add(Restrictions.like("cod_nov", codigoNovedad));
		ct.addOrder(Order.asc("paso"));
		// TODO Auto-generated method stub
		return ct.list();
	}

	@Override
	public Serializable saveManual(SeccionesNovedad ent) {
		// TODO Auto-generated method stub
		return null;
	}
	
}
