package com.newrol.form.mapper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.newrol.form.PortalForm;
import com.newrol.model.MenuPortal;
import com.newrol.model.Panel;
import com.newrol.model.Portal;
import com.newrol.model.PortalPaneles;

public class PortalMapper extends MapperImpl<Portal,PortalForm>{


	private PanelMapper panelMapper = new PanelMapper();
	
	
	public Portal getEntidad(PortalForm form) {
		Portal ent = new Portal();
		if (form != null){		
			if (form.getId()!=0){
				ent.setId(form.getId());
			}
			ent.setDescripcion(form.getDescripcion());	
			ent.setNombre(form.getNombre());
			ent.setFileImagen(form.getFileImagen());
			ent.setActivo(form.getActivo());
			
			if (form.getPaneles() != null && form.getPaneles().size() > 0) {
				List<Panel> lista = panelMapper.getEntidadList(form.getPaneles());
				Set<PortalPaneles> set = new HashSet<PortalPaneles>();
				for (Panel panel : lista) {
					PortalPaneles portalPaneles = new PortalPaneles();
					portalPaneles.setPortal(ent);
					portalPaneles.setPanel(panel);
					set.add(portalPaneles);
				}
				ent.setPortalPaneles(set);
			}
		}
		return ent;
	}

	public PortalForm getForm(Portal ent) {
		PortalForm portal=new PortalForm();
		if (ent != null){
			portal.setId(ent.getId());
			portal.setDescripcion(ent.getDescripcion());	
			portal.setNombre(ent.getNombre());
			portal.setFileImagen(ent.getFileImagen());
			if(ent.getActivo() != null){
				portal.setActivo(ent.getActivo());
			}else{
				portal.setActivo("A");
			}
		}
		
		List panelesSelected = new ArrayList();
		
		for (PortalPaneles portalPaneles : ent.getPortalPaneles()) {
			if (portalPaneles.getPanel() != null) {
				panelesSelected.add(portalPaneles.getPanel().getId());
			}
		}
		
		portal.setPanelesSelected(panelesSelected);
		
		return portal;
	}


}