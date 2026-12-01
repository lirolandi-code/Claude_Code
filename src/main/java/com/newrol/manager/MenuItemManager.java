package com.newrol.manager;

import java.util.List;

import com.newrol.form.MenuItemForm;

public interface MenuItemManager {

	MenuItemForm getById(int numero);

	void saveOrUpdate (MenuItemForm menuItem);

	public List<MenuItemForm> getAll();

}
