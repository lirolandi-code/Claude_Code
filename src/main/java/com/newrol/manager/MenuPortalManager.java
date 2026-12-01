package com.newrol.manager;

import java.util.List;

import com.newrol.form.MenuPortalForm;
import com.newrol.form.PerfilForm;
import com.newrol.model.MenuPortal;

public interface MenuPortalManager {

	PerfilForm getById(int numero);
	
	void saveOrUpdate (MenuPortalForm menuPortal);
	void update (MenuPortalForm menuPortal);


	public List<MenuPortalForm> getAll();

	MenuPortalForm create();
	List<MenuPortalForm> getMenuesByPortalId(Integer id);



		
}
