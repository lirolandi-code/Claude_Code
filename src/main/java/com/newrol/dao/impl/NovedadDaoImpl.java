package com.newrol.dao.impl;

import java.io.Serializable;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.NovedadDao;
import com.newrol.model.Novedad;

@Transactional
@Repository("novedadDao")
public class NovedadDaoImpl extends GenericDaoImpl<Novedad> implements NovedadDao{
	@Override
	protected Class<Novedad> getEntityClass() {
		return Novedad.class;
	}

	@Override
	public Serializable saveManual(Novedad ent) {
		// TODO Auto-generated method stub
		return null;
	}


	
}
