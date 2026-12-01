package com.newrol.manager.impl;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mysql.jdbc.exceptions.MySQLIntegrityConstraintViolationException;
import com.newrol.form.DataView;
import com.newrol.form.MenuForm;
import com.newrol.form.MenuItemForm;
import com.newrol.form.MenuItemListadoForm;
import com.newrol.form.mapper.MenuMapper;
import com.newrol.manager.MenuManager;
import com.newrol.manager.PortalManager;
import com.newrol.manager.ServicioManager;
import com.newrol.model.Menu;
import com.newrol.model.MenuItem;
import com.newrol.model.MenuItemListado;
import com.newrol.model.MenuPortal;
import com.newrol.model.Portal;
import com.newrol.model.Servicio;
import com.newrol.services.ServiceMenu;
import com.newrol.services.ServiceMenuItem;
import com.newrol.services.ServiceMenuPortal;

@Service("menuManager")
public class MenuManagerImpl implements MenuManager {

	@Autowired
	ServiceMenu menuService;
	@Autowired
	ServiceMenuItem menuItemService;
	@Autowired
	ServicioManager servicioManager;
	@Autowired
	ServiceMenuPortal serviceMenuPortal;
	@Autowired
	PortalManager portalManager;

	protected ServiceMenu getService() {
		return menuService;
	}

	protected MenuMapper getMapper() {
		return new MenuMapper();
	}

	@Override
	@Transactional
	public MenuForm getById(int numero) {
		return getMapper().getForm(menuService.findById(numero));
	}

	@Override
	public List<MenuForm> getAll() {
		List<Menu> lista = menuService.getAll();
		return getMapper().getFormList(lista);
	}

	@Transactional
	public void saveOrUpdate(MenuForm menuForm) {
		DataView respuesta = new DataView();

		Menu menu = getMapper().getEntidad(menuForm);
		menuService.saveOrUpdate(menu);
		
	}

	@Transactional
	public void update(MenuForm menuForm) {
		DataView respuesta = new DataView();
		Menu menu = menuService.findById(menuForm.getId());
		checkAndDeleteMenuItems(menu, menuForm);
		checkAndDeletePortales(menu, menuForm);
		addMenuesItems(menu, menuForm);
		addPortales(menu, menuForm);
		addMenuContextual(menu, menuForm);
		getMapper().updateEntidad(menu, menuForm);

	}

	public void checkAndDeleteMenuItems(Menu menu, MenuForm menuForm) {
		boolean stillExists = false;
		if (menu.getMenuesItems() != null && menu.getMenuesItems().size() > 0) {
			Iterator<MenuItem> i = menu.getMenuesItems().iterator();
			while (i.hasNext()) {
				MenuItem menuItem = i.next(); // must be called before you can
												// call i.remove()
				stillExists = false;
				for (MenuItemForm menuItemForm : menuForm.getMenuesItems()) {
					if (menuItem.getId() == menuItemForm.getId()) {
						stillExists = true;
						menuItem.setCall(menuItemForm.getCall());
						menuItem.setDescripcion(menuItemForm.getDescripcion());
						menuItem.setNombre(menuItemForm.getNombre());
						menuItem.setUrl(menuItemForm.getUrl());
						menuItem.setUrlDestino(menuItemForm.getUrlDestino());
						Servicio servicio = new Servicio();
						servicio.setId(menuItemForm.getIdServicio());
						menuItem.setServicio(servicio);
						menuItem.setPosicion(menuItemForm.getPosicion());
						menuItem.setAdministrafotoengap(menuItemForm.getAdministrafotoengap());
						menuItem.setActivo(menuItemForm.getActivo());
						if (menuItemForm.getIdSubMenu() != null && menuItemForm.getIdSubMenu() != 0) {
							Menu subMenu = new Menu();
							subMenu.setId(menuItemForm.getIdSubMenu());
							// menuItem.setIdSubMenu(subMenu);
							menuItem.setIdSubMenu(menuItemForm.getIdSubMenu());
						}
						break;
					}
				}
				if (stillExists == false) {
					i.remove();
				}
			}
		}

	}

	public void checkAndDeletePortales(Menu menu, MenuForm menuForm) {
		boolean stillExists = false;
		Iterator<MenuPortal> i = menu.getMenuPortal().iterator();
		while (i.hasNext()) {
			MenuPortal menuPortal = i.next(); // must be called before you can
												// call i.remove()
			stillExists = false;
			for (Integer idPortal : menuForm.getPortalesSelected()) {
				if (menuPortal.getPortal() != null) {
					if (idPortal.equals(menuPortal.getPortal().getId())) {
						stillExists = true;
						break;
					}
				}
			}
			if (stillExists == false) {
				i.remove();
			}
		}

	}

	public void addMenuContextual(Menu menu, MenuForm menuForm) {

		for (MenuItem menuItem : menu.getMenuesItems()) {
			Iterator<MenuItemListado> i = menuItem.getMenuesItemsListado().iterator();
			while (i.hasNext()) {
				MenuItemListado menuItemListado = i.next();
				i.remove();
			}
		}

		Set listaMenuesItemListado = null;
		for (MenuItem menuItem : menu.getMenuesItems()) {
			listaMenuesItemListado = new HashSet();
			for (MenuItemForm menuItemForm : menuForm.getMenuesItems()) {
				if (menuItem.getId() == menuItemForm.getId()) {

					if (menuItemForm.getMenuesItemListado() != null) {

						for (MenuItemListadoForm menuItemListadoForm : menuItemForm.getMenuesItemListado()) {
							MenuItemListado menuItemListado = new MenuItemListado();
							menuItemListado.setNombre(menuItemListadoForm.getNombre());
							menuItemListado.setUrl(menuItemListadoForm.getUrl());
							menuItemListado.setMenuItem(menuItem);
							menuItemListado.setPosicion(menuItemListadoForm.getPosicion());
							listaMenuesItemListado.add(menuItemListado);
						}
					}
				}

			}
			if (menuItem.getMenuesItemsListado() == null) {
				menuItem.setMenuesItemsListado(listaMenuesItemListado);
			} else {
				menuItem.getMenuesItemsListado().retainAll(listaMenuesItemListado);
				menuItem.getMenuesItemsListado().addAll(listaMenuesItemListado);
			}
			menuItemService.saveOrUpdate(menuItem);

		}

	}

	public void addMenuesItems(Menu menuToSave, MenuForm menuForm) {
		boolean needToAdd = false;

		for (MenuItemForm menuItemForm : menuForm.getMenuesItems()) {
			needToAdd = true;
			for (MenuItem menuItem : menuToSave.getMenuesItems()) {
				if (menuItem.getId() == menuItemForm.getId()) {
					needToAdd = false;
					break;
				}
			}

			if (needToAdd == true) {
				MenuItem newMenuItem = new MenuItem();
				newMenuItem.setMenu(menuToSave);
				newMenuItem.setCall(menuItemForm.getCall());
				newMenuItem.setDescripcion(menuItemForm.getDescripcion());
				newMenuItem.setNombre(menuItemForm.getNombre());
				newMenuItem.setUrl(menuItemForm.getUrl());
				newMenuItem.setUrlDestino(menuItemForm.getUrlDestino());
				Servicio servicio = new Servicio();
                servicio.setId(menuItemForm.getIdServicio());
				newMenuItem.setServicio(servicio);
				newMenuItem.setAdministrafotoengap(menuItemForm.getAdministrafotoengap());
				newMenuItem.setPosicion(menuItemForm.getPosicion());
				newMenuItem.setActivo(menuItemForm.getActivo());
				if (menuItemForm.getIdSubMenu() != null && menuItemForm.getIdSubMenu() != 0) {
					// Menu subMenu =new Menu();
					// subMenu.setId(menuItemForm.getIdSubMenu());
					newMenuItem.setIdSubMenu(menuItemForm.getIdSubMenu());

				}

				menuItemService.saveOrUpdate(newMenuItem);
			}
		}
	}

	public void addPortales(Menu menuToSave, MenuForm menuForm) {
		boolean needToAdd = false;

		for (Integer idPortal : menuForm.getPortalesSelected()) {
			needToAdd = true;
			for (MenuPortal menuPortal : menuToSave.getMenuPortal()) {
				if (menuPortal.getPortal() != null && idPortal.equals(menuPortal.getPortal().getId())) {
					needToAdd = false;
					break;
				}
			}

			if (needToAdd == true) {
				MenuPortal newMenuPortal = new MenuPortal();
				Portal portal = new Portal();
				portal.setId(idPortal);
				newMenuPortal.setMenu(menuToSave);
				newMenuPortal.setPortal(portal);
				serviceMenuPortal.saveOrUpdate(newMenuPortal);
			}
		}
	}

	@Override
	public MenuForm create() {
		MenuForm menu = new MenuForm();
		menu.setMenues(this.getAll());
		menu.setServicios(servicioManager.getAll());
		menu.setPortales(portalManager.getAll());
		return menu;
	}

	public ServiceMenu getMenuService() {
		return menuService;
	}

	public void setMenuService(ServiceMenu menuService) {
		this.menuService = menuService;
	}

	public ServiceMenuItem getMenuItemService() {
		return menuItemService;
	}

	public void setMenuItemService(ServiceMenuItem menuItemService) {
		this.menuItemService = menuItemService;
	}

	public ServicioManager getServicioManager() {
		return servicioManager;
	}

	public void setServicioManager(ServicioManager servicioManager) {
		this.servicioManager = servicioManager;
	}

	public PortalManager getPortalManager() {
		return portalManager;
	}

	public void setPortalManager(PortalManager portalManager) {
		this.portalManager = portalManager;
	}

	@Override
	public List<MenuForm> getMenuByPortalId(Integer id) {
		List<Menu> lista = menuService.getMenuesByPortalId(id);
		return getMapper().getFormList(lista);

	}

	@Override
	public String delete(int id) {
		Menu menu = new Menu();
		menu.setId(id);
		return menuService.delete(menu);
	}

}