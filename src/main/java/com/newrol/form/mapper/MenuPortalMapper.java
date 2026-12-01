package com.newrol.form.mapper;

import com.newrol.form.MenuPortalForm;
import com.newrol.model.MenuPortal;

public class MenuPortalMapper extends MapperImpl<MenuPortal, MenuPortalForm>{
   
	private MenuMapper menuMapper = new MenuMapper();
	private PortalMapper portalMapper = new PortalMapper();
	
	public MenuPortal getEntidad(MenuPortalForm form) {
		MenuPortal ent = new MenuPortal();
		if (form != null){		
			if (form.getId()!=0){
				ent.setId(form.getId());
				ent.setMenu(menuMapper.getEntidad(form.getMenuForm()));
				ent.setPortal(portalMapper.getEntidad(form.getPortalForm()));
			}
		}
		return ent;
	}
	
	public MenuPortal updateEntidad(MenuPortal ent, MenuPortalForm form) {
		if (form != null){		
			if (form.getId()!=0){
				ent.setId(form.getId());			
			}
			ent.setMenu(menuMapper.getEntidad(form.getMenuForm()));
			ent.setPortal(portalMapper.getEntidad(form.getPortalForm()));
		}
		return ent;
	}

	public MenuPortalForm getForm(MenuPortal ent) {
		MenuPortalForm menuPortal = new MenuPortalForm();
		if (ent != null){
			menuPortal.setId(ent.getId());
			menuPortal.setMenuForm(menuMapper.getForm(ent.getMenu()));
			menuPortal.setPortalForm(portalMapper.getForm(ent.getPortal()));

		}
		return menuPortal;
	}



}