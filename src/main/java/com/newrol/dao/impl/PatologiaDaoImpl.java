package com.newrol.dao.impl;

import java.io.Serializable;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.PatologiaDao;
import com.newrol.model.Patologia;

@Transactional
@Repository("patologiaDao")
public class PatologiaDaoImpl extends GenericDaoImpl<Patologia> implements PatologiaDao{
	@Override
	protected Class<Patologia> getEntityClass() {
		return Patologia.class;
	}

	@Override
	public Serializable saveManual(Patologia ent) {
		// TODO Auto-generated method stub
		return null;
	}


	
}
