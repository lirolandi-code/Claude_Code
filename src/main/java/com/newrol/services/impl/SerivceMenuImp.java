package com.newrol.services.impl;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.dao.GenericDao;
import com.newrol.dao.MenuDao;
import com.newrol.model.Menu;
import com.newrol.services.ServiceMenu;
	
@Service("serviceMenu")
public class SerivceMenuImp extends GenericServiceImpl<Menu> implements ServiceMenu{

	
	@Autowired
	private MenuDao menuDao;
	@Override
	protected GenericDao getDao() {
		// TODO Auto-generated method stub
		return menuDao;
	}
	@Override
	public List<Menu> getMenuesByPortalId(Integer idPortal) {
		// TODO Auto-generated method stub
		return menuDao.getMenuesByPortalId(idPortal);
	}
	public void flush(){
		menuDao.flush();
	}

}
