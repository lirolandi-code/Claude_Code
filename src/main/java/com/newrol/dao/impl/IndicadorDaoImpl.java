package com.newrol.dao.impl;


import java.io.Serializable;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.IndicadorDao;
import com.newrol.model.Indicador;
@Transactional
@Repository("indicadorDao")
public class IndicadorDaoImpl extends GenericDaoImpl<Indicador> implements IndicadorDao{
	@Override
	protected Class<Indicador> getEntityClass() {
		return Indicador.class;
	}


	@Override
	public Serializable saveManual(Indicador ent) {
		// TODO Auto-generated method stub
		return null;
	}


	
}
