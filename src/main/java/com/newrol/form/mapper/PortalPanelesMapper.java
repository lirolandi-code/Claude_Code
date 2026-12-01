package com.newrol.form.mapper;

import com.newrol.form.PortalPanelesForm;
import com.newrol.model.PortalPaneles;

public class PortalPanelesMapper extends MapperImpl<PortalPaneles, PortalPanelesForm>{
   
	private PanelMapper panelMapper = new PanelMapper();
	private PortalMapper portalMapper = new PortalMapper();
	
	public PortalPaneles getEntidad(PortalPanelesForm form) {
		PortalPaneles ent = new PortalPaneles();
		if (form != null){		
			if (form.getId()!=0){
				ent.setId(form.getId());
				ent.setPanel(panelMapper.getEntidad(form.getPanelForm()));
				ent.setPortal(portalMapper.getEntidad(form.getPortalForm()));
			}
		}
		return ent;
	}
	
	public PortalPaneles updateEntidad(PortalPaneles ent, PortalPanelesForm form) {
		if (form != null){		
			if (form.getId()!=0){
				ent.setId(form.getId());			
			}
			ent.setPanel(panelMapper.getEntidad(form.getPanelForm()));
			ent.setPortal(portalMapper.getEntidad(form.getPortalForm()));
		}
		return ent;
	}

	public PortalPanelesForm getForm(PortalPaneles ent) {
		PortalPanelesForm portalPaneles = new PortalPanelesForm();
		if (ent != null){
			portalPaneles.setId(ent.getId());
			portalPaneles.setPanelForm(panelMapper.getForm(ent.getPanel()));
			portalPaneles.setPortalForm(portalMapper.getForm(ent.getPortal()));

		}
		return portalPaneles;
	}



}