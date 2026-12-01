package com.newrol.dao.impl;

import java.io.Serializable;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.ServicioDao;
import com.newrol.model.Servicio;
@Transactional
@Repository("servicioDao")
public class ServicioDaoImpl extends GenericDaoImpl<Servicio> implements ServicioDao {
	@Override
	protected Class<Servicio> getEntityClass() {
		return Servicio.class;
	}

	@Override
	public Serializable saveManual(Servicio ent) {
		// TODO Auto-generated method stub
		return null;
	}
	
}
