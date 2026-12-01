package com.newrol.dao.impl;


import java.io.Serializable;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.IndicadorDependenciasDao;
import com.newrol.model.IndicadorDependencias;

@Transactional
@Repository("indicadorDependenciasDao")
public class IndicadorDependenciasDaoImpl extends GenericDaoImpl<IndicadorDependencias> implements IndicadorDependenciasDao{
	@Override
	protected Class<IndicadorDependencias> getEntityClass() {
		return IndicadorDependencias.class;
	}

	@Override
	public Serializable saveManual(IndicadorDependencias ent) {
		// TODO Auto-generated method stub
		return null;
	}

}
