package com.newrol.dao.impl;

import java.io.Serializable;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.ColoresDao;
import com.newrol.model.Color;

@Transactional
@Repository("coloresDao")
public class ColoresDaoImpl extends GenericDaoImpl<Color> implements ColoresDao{
	@Override
	protected Class<Color> getEntityClass() {
		return Color.class;
	}

	@Override
	public Serializable saveManual(Color ent) {
		// TODO Auto-generated method stub
		return null;
	}
}
