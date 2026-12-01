package com.newrol.form.mapper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.hibernate.LazyInitializationException;

import com.newrol.form.MenuForm;
import com.newrol.model.Menu;
import com.newrol.model.MenuItem;
import com.newrol.model.MenuPortal;
import com.newrol.model.Portal;

public class MenuMapper extends MapperImpl<Menu, MenuForm> {

	private MenuItemMapper menuItemMapper = new MenuItemMapper();
	private PortalMapper portalMapper = new PortalMapper();

	public Menu getEntidad(MenuForm form) {
		Menu ent = new Menu();
		if (form != null) {
			if (form.getId() != 0) {
				ent.setId(form.getId());
			}
			ent.setDescripcion(form.getDescripcion());
			ent.setNombre(form.getNombre());
			ent.setActivo(form.getActivo());
			// Portal portal =new Portal();
			// portal.setId(form.getIdPortal());
			// ent.setPortal(portal);

			ent.setMenuesItems(new HashSet<MenuItem>(menuItemMapper.getEntidadList(form.getMenuesItems())));
			for (MenuItem menuItems : ent.getMenuesItems()) {
				menuItems.setMenu(ent);
			}

			if (form.getPortales() != null && form.getPortales().size() > 0) {
				List<Portal> lista = portalMapper.getEntidadList(form.getPortales());
				Set<MenuPortal> set = new HashSet<MenuPortal>();
				for (Portal portal : lista) {
					MenuPortal menuPortal = new MenuPortal();
					menuPortal.setMenu(ent);
					menuPortal.setPortal(portal);
					set.add(menuPortal);
				}
				ent.setMenuPortal(set);
			}

		}
		return ent;
	}

	public Menu updateEntidad(Menu ent, MenuForm form) {
		if (form != null) {
			if (form.getId() != 0) {
				ent.setId(form.getId());
			}
			ent.setDescripcion(form.getDescripcion());
			ent.setNombre(form.getNombre());
			ent.setActivo(form.getActivo());
		}
		// ent.setMenuPortal(new
		// HashSet<MenuPortal>(menuPortalMapper.getEntidadList(form.getMenuPortales())));
		// for (MenuItem menuItems : ent.getMenuesItems()) {
		// menuItems.setMenu(ent);
		// }
		return ent;
	}

	public MenuForm getForm(Menu ent) {
		MenuForm menu = new MenuForm();
		if (ent != null) {
			menu.setId(ent.getId());
			menu.setDescripcion(ent.getDescripcion());
			menu.setNombre(ent.getNombre());
			if (ent.getActivo() != null) {
				menu.setActivo(ent.getActivo());
			} else {
				menu.setActivo("A");
			}
		}
		
		List portalesSelected = new ArrayList();
		
		for (MenuPortal menuPortal : ent.getMenuPortal()) {
			if (menuPortal.getPortal() != null) {
				portalesSelected.add(menuPortal.getPortal().getId());
			}
		}
		int[] listaEnteros = new int[portalesSelected.size()];
		Iterator<Integer> iterator = portalesSelected.iterator();
		for (int i = 0; i < listaEnteros.length; i++) {
			listaEnteros[i] = iterator.next().intValue();
		}
		menu.setPortalesLista(listaEnteros);
		menu.setPortalesSelected(portalesSelected);
		
		try {
			menu.setMenuesItems(menuItemMapper.getFormList(new ArrayList<MenuItem>(ent.getMenuesItems())));
		} catch (LazyInitializationException e) {
			System.out.println("s");
		}

		return menu;
	}

}