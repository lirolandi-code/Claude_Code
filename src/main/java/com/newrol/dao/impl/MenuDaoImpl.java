package com.newrol.dao.impl;


import java.io.Serializable;
import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.MenuDao;
import com.newrol.model.Menu;
@Transactional
@Repository("menuDao")
public class MenuDaoImpl extends GenericDaoImpl<Menu> implements MenuDao{
	@Override
	protected Class<Menu> getEntityClass() {
		return Menu.class;
	}

	@Override
	public List<Menu> getMenuesByPortalId(Integer idPortal) {
		Criteria ct = getSession().createCriteria(getEntityClass()); 
		ct.add(Restrictions.eq("portal.id", idPortal));
		return ct.list();
	}

	@Override
	public Serializable saveManual(Menu ent) {
		// TODO Auto-generated method stub
		return null;
	}


	
}
