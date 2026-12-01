package com.newrol.dao.impl;

import java.io.Serializable;

import org.hibernate.Criteria;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.PanelesDao;
import com.newrol.model.Panel;

@Transactional
@Repository("panelesDao")
public class PanelesDaoImpl extends GenericDaoImpl<Panel> implements PanelesDao{
	@Override
	protected Class<Panel> getEntityClass() {
		return Panel.class;
	}

	@Override
	public Serializable saveManual(Panel ent) {
		// TODO Auto-generated method stub
		return null;
	}
	
}
