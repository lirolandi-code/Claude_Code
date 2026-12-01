package com.newrol.services.impl;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.dao.GenericDao;
import com.newrol.dao.MenuPortalDao;
import com.newrol.model.MenuPortal;
import com.newrol.services.ServiceMenuPortal;
	
@Service("serviceMenuPortal")
public class SerivceMenuPortalImp extends GenericServiceImpl<MenuPortal> implements ServiceMenuPortal {

	@Autowired
	private MenuPortalDao menuPortalDao;
	@Override
	protected GenericDao getDao() {
		return menuPortalDao;
	}
	@Override
	public List<MenuPortal> getMenuesByPortalId(Integer id) {
		// TODO Auto-generated method stub
		return menuPortalDao.getMenuesByPortalId(id);
	}

}
