package com.newrol.dao.impl;

import java.io.Serializable;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.PortalesDao;
import com.newrol.model.Portal;

@Transactional
@Repository("portalesDao")
public class PortalesDaoImpl extends GenericDaoImpl<Portal> implements PortalesDao{
	@Override
	protected Class<Portal> getEntityClass() {
		return Portal.class;
	}

	@Override
	public Serializable saveManual(Portal ent) {
		// TODO Auto-generated method stub
		return null;
	}


	
}
