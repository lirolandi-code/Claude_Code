package com.newrol.dao;

import java.util.List;

import com.newrol.model.MenuPortal;


public interface MenuPortalDao extends GenericDao<MenuPortal> {
	List<MenuPortal> getMenuesByPortalId(Integer idPortal);


}