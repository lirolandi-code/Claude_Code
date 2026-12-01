package com.newrol.manager;

import java.util.List;

import com.newrol.form.MenuForm;

public interface MenuManager {

	MenuForm getById(int numero);
	
	void saveOrUpdate (MenuForm menu);
	
	void update(MenuForm menuForm);

	public List<MenuForm> getAll();

	MenuForm create();

	List<MenuForm> getMenuByPortalId(Integer id);

	String delete(int id);



		
}
