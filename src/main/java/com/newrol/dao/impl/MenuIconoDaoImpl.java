package com.newrol.dao.impl;

import java.io.Serializable;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.MenuIconoDao;
import com.newrol.model.MenuIcono;

@Transactional
@Repository("menuIconoDao")
public class MenuIconoDaoImpl extends GenericDaoImpl<MenuIcono> implements MenuIconoDao {

	@Override
	protected Class<MenuIcono> getEntityClass() {
		return MenuIcono.class;
	}

	@Override
	public Serializable saveManual(MenuIcono ent) {
		return null;
	}
}
