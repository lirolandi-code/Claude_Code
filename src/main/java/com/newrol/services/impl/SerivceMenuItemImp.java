package com.newrol.services.impl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.dao.GenericDao;
import com.newrol.dao.MenuItemDao;
import com.newrol.model.MenuItem;
import com.newrol.services.ServiceMenuItem;
	
@Service("serviceMenuItem")
public class SerivceMenuItemImp extends GenericServiceImpl<MenuItem> implements ServiceMenuItem{

	
	@Autowired
	private MenuItemDao menuItemDao;
	@Override
	protected GenericDao getDao() {
		// TODO Auto-generated method stub
		return menuItemDao;
	}
	
}
