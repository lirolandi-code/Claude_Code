package com.newrol.dao.impl;


import java.io.Serializable;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.PerfilDao;

import com.newrol.model.Perfil;
@Transactional
@Repository("perfilDao")
public class PerfilDaoImpl extends GenericDaoImpl<Perfil> implements PerfilDao{
	@Override
	protected Class<Perfil> getEntityClass() {
		return Perfil.class;
	}

	@Override
	public Serializable saveManual(Perfil ent) {
		// TODO Auto-generated method stub
		return null;
	}


	
}
