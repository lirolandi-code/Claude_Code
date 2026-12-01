package com.newrol.dao.impl;

import java.io.Serializable;
import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.MenuPortalDao;
import com.newrol.model.MenuPortal;

@Transactional
@Repository("menuPortalDao")
public class MenuPortalDaoImpl extends GenericDaoImpl<MenuPortal> implements MenuPortalDao{
	@Override
	protected Class<MenuPortal> getEntityClass() {
		return MenuPortal.class;
	}

	@Override
	public List<MenuPortal> getMenuesByPortalId(Integer idPortal) {
		Criteria ct = getSession().createCriteria(getEntityClass()); 
		ct.add(Restrictions.eq("portal.id", idPortal));
		ct.addOrder(Order.asc("posicion"));

		return ct.list();
	}

	@Override
	public Serializable saveManual(MenuPortal ent) {
		// TODO Auto-generated method stub
		return null;
	}
	
}
