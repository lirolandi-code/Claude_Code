package com.newrol.services;


import java.util.List;

import com.newrol.model.Menu;


public interface ServiceMenu extends GenericService<Menu> {

	List<Menu> getMenuesByPortalId(Integer idPortal);
	public void flush();

}
