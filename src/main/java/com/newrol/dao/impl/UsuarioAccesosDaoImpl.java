package com.newrol.dao.impl;

import java.io.Serializable;

import org.hibernate.Criteria;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.UsuarioAccesosDao;
import com.newrol.model.UsuarioAccesos;
@Transactional
@Repository("usuarioAccesosDao")
public class UsuarioAccesosDaoImpl extends GenericDaoImpl<UsuarioAccesos> implements UsuarioAccesosDao{
	@Override
	protected Class<UsuarioAccesos> getEntityClass() {
		return UsuarioAccesos.class;
	}

	@Override
	public Serializable saveManual(UsuarioAccesos ent) {
		// TODO Auto-generated method stub
		return null;
	}
}
