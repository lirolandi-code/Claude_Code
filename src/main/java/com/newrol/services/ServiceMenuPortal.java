package com.newrol.services;


import java.util.List;

import com.newrol.model.MenuPortal;


public interface ServiceMenuPortal extends GenericService<MenuPortal> {
	public List<MenuPortal> getMenuesByPortalId(Integer id);

};


