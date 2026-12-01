package com.newrol.manager.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.form.MenuItemForm;
import com.newrol.form.mapper.MenuItemMapper;
import com.newrol.manager.MenuItemManager;
import com.newrol.model.MenuItem;
import com.newrol.services.ServiceMenuItem;

@Service("menuItemManager")
public class MenuItemManagerImpl implements MenuItemManager{

	@Autowired
	ServiceMenuItem menuItemService;
	
	protected ServiceMenuItem getService(){
		return menuItemService;
	}

	protected MenuItemMapper getMapper(){
		return new MenuItemMapper();
	}

	@Override
	public MenuItemForm getById(int numero) {
		return getMapper().getForm(menuItemService.findById(numero));
	}

	@Override
	public List<MenuItemForm> getAll() {
		List<MenuItem> lista = menuItemService.getAll();
		return getMapper().getFormList(lista);
	}

	@Override
	public void saveOrUpdate(MenuItemForm menuItem) {

		menuItemService.saveOrUpdate(getMapper().getEntidad(menuItem));
		
	}

	
}