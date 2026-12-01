package com.newrol.dao.impl;

import java.io.Serializable;
import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.criterion.Expression;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.PerfilMenuPortalDao;
import com.newrol.model.PerfilMenuPortal;

@Transactional
@Repository("perfilMenuPortalDao")
public class PerfilMenuPortalDaoImpl extends GenericDaoImpl<PerfilMenuPortal> implements PerfilMenuPortalDao{
	@Override
	protected Class<PerfilMenuPortal> getEntityClass() {
		return PerfilMenuPortal.class;
	}

	@Override
	public List<PerfilMenuPortal> getPerfilMenuPortalById(Integer idPerfil) {
		Criteria ct = getSession().createCriteria(getEntityClass()); 
		ct.add(Restrictions.eq("perfil.id", idPerfil));
		ct.addOrder(Order.asc("posicion"));
		ct.add(Expression.isNotNull("portal"));		
		return ct.list();
		
	}

	@Override
	public Serializable saveManual(PerfilMenuPortal ent) {
		// TODO Auto-generated method stub
		return null;
	}


	
}
