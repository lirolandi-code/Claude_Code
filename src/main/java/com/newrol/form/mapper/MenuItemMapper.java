package com.newrol.form.mapper;

import java.util.ArrayList;
import java.util.HashSet;

import com.newrol.form.MenuForm;
import com.newrol.form.MenuItemForm;
import com.newrol.form.MenuItemListadoForm;
import com.newrol.model.Menu;
import com.newrol.model.MenuItem;
import com.newrol.model.MenuItemListado;
import com.newrol.model.Servicio;

public class MenuItemMapper extends MapperImpl<MenuItem,MenuItemForm>{


	public MenuItem getEntidad(MenuItemForm form) {
		MenuItem ent = new MenuItem();
		if (form != null){		
			if (form != null){		
				if (form.getId()!=0){
					ent.setId(form.getId());
				}
				ent.setId(form.getId());
				ent.setDescripcion(form.getDescripcion());
				ent.setNombre(form.getNombre());
				ent.setCall(form.getCall());
				ent.setPosicion(form.getPosicion());
				ent.setUrl(form.getUrl());
				ent.setUrlDestino(form.getUrlDestino());
//				ent.setServicioJava(form.getServicioJava());
				Servicio servicio=new Servicio();
				servicio.setId(form.getIdServicio());
				ent.setServicio(servicio);
				ent.setPosicion(form.getPosicion());
				ent.setAdministrafotoengap(form.getAdministrafotoengap());
				ent.setActivo(form.getActivo());
				ent.setLoginInfinite(form.getLoginInfinite());
				
//				ent.setMuestraMenu("S");
				if (form.getIdMenu()!=null && form.getIdMenu()!=0){
					Menu menu =new Menu();
					menu.setId(form.getIdMenu());
					ent.setMenu(menu);	
				}
				if (form.getIdSubMenu()!=null && form.getIdSubMenu()!=0){
					ent.setIdSubMenu(form.getIdSubMenu());	
				}
				HashSet menuItemsListado = new HashSet();
				if (form.getMenuesItemListado()!=null){
					for (MenuItemListadoForm menuItemListadoForm : form.getMenuesItemListado()) {
						MenuItemListado menuItemListado = new MenuItemListado();
						menuItemListado.setNombre(menuItemListadoForm.getNombre());
						menuItemListado.setUrl(menuItemListadoForm.getUrl());
						menuItemListado.setPosicion(menuItemListadoForm.getPosicion());
						menuItemListado.setMenuItem(ent);
						
						if (menuItemListado.getId()!=0){
							menuItemListado.setId(menuItemListadoForm.getId());

						}
						menuItemsListado.add(menuItemListado);
					}
					ent.setMenuesItemsListado(menuItemsListado);	
				}
			}
			
		}
		return ent;
	}
	

	public MenuItemForm getForm(MenuItem ent) {
		MenuItemForm menuItem=new MenuItemForm();
		if (ent != null){
			menuItem.setId(ent.getId());
			menuItem.setDescripcion(ent.getDescripcion());
			menuItem.setNombre(ent.getNombre());
			menuItem.setCall(ent.getCall());
//			menuItem.setMuestraMenu(ent.getMuestraMenu());
			menuItem.setUrl(ent.getUrl());
			menuItem.setUrlDestino(ent.getUrlDestino());
			menuItem.setIdMenu(ent.getMenu().getId());
			menuItem.setIdSubMenu(ent.getIdSubMenu());
			menuItem.setNombreMenu(ent.getMenu().getNombre());
			menuItem.setIdServicio(ent.getServicio().getId());
			menuItem.setPosicion(ent.getPosicion());
			menuItem.setCodigoServicio(ent.getServicio().getCodigo());
			menuItem.setLoginInfinite(ent.getLoginInfinite());
			
			if(ent.getActivo() != null){
				menuItem.setActivo(ent.getActivo());
			}else{
				menuItem.setActivo("A");
			}
			
			menuItem.setAdministrafotoengap(ent.getAdministrafotoengap());
			MenuForm menuForm =new MenuForm();
			menuForm.setId(ent.getMenu().getId());
			menuForm.setNombre(ent.getMenu().getNombre());
			
		}
		ArrayList menuItemsListado = new ArrayList();
		if (ent.getMenuesItemsListado()!=null){
			for (MenuItemListado menuItemListado : ent.getMenuesItemsListado()) {
				MenuItemListadoForm menuItemListadoForm = new MenuItemListadoForm();
				menuItemListadoForm.setNombre(menuItemListado.getNombre());
				menuItemListadoForm.setUrl(menuItemListado.getUrl());
				menuItemListadoForm.setPosicion(menuItemListado.getPosicion());
				menuItemListadoForm.setId(menuItemListado.getId());
				menuItemsListado.add(menuItemListadoForm);
			}
			menuItem.setMenuesItemListado(menuItemsListado);	
		}
		
		return menuItem;
	}


}