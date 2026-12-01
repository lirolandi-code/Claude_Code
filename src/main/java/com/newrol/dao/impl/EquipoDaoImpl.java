package com.newrol.dao.impl;

import java.io.Serializable;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.EquipoDao;
import com.newrol.model.Equipo;

@Transactional
@Repository("equipoDao")
public class EquipoDaoImpl extends GenericDaoImpl<Equipo> implements EquipoDao{
	@Override
	protected Class<Equipo> getEntityClass() {
		return Equipo.class;
	}
	@Override
	public Serializable saveManual(Equipo ent) {
		// TODO Auto-generated method stub
		return null;
	}


	
}
