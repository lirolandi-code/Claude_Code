package com.newrol.services.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.dao.GenericDao;
import com.newrol.dao.MenuIconoDao;
import com.newrol.model.MenuIcono;
import com.newrol.services.ServiceMenuIcono;

@Service("serviceMenuIcono")
public class ServiceMenuIconoImpl extends GenericServiceImpl<MenuIcono> implements ServiceMenuIcono {

	@Autowired
	private MenuIconoDao menuIconoDao;

	@SuppressWarnings("rawtypes")
	@Override
	protected GenericDao getDao() {
		return menuIconoDao;
	}
}
