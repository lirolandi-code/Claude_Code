package com.newrol.dao;


import java.util.List;

import com.newrol.model.Menu;



public interface MenuDao extends GenericDao<Menu> {

	List<Menu> getMenuesByPortalId(Integer idPortal);

	

	
	
}