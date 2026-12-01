package com.newrol.dao.impl;


import java.io.Serializable;

import org.hibernate.Criteria;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.MenuItemDao;
import com.newrol.model.LegajoFoto;
import com.newrol.model.MenuItem;

@Transactional
@Repository("menuItemDao")
public class MenuItemDaoImpl extends GenericDaoImpl<MenuItem> implements MenuItemDao{
	@Override
	protected Class<MenuItem> getEntityClass() {
		return MenuItem.class;
	}

	@Override
	public Serializable saveManual(MenuItem ent) {
		// TODO Auto-generated method stub
		return null;
	}

}
