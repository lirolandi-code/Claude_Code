package com.newrol.manager.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.form.MenuForm;
import com.newrol.form.PortalForm;
import com.newrol.form.mapper.PortalMapper;
import com.newrol.manager.PanelesManager;
import com.newrol.manager.PortalManager;
import com.newrol.manager.PortalPanelesManager;
import com.newrol.model.Portal;
import com.newrol.model.Usuario;
import com.newrol.services.ServicePortal;
import com.newrol.services.ServicePortalPaneles;

@Service("portalManager")
public class PortalManagerImpl implements PortalManager{

	@Autowired
	ServicePortal portalService;
	@Autowired
	PanelesManager panelesManager;
	@Autowired
	ServicePortalPaneles portalPanelesService;
	
	protected ServicePortal getService(){
		return portalService;
	}

	protected PortalMapper getMapper(){
		return new PortalMapper();
	}

	@Override
	public PortalForm getById(int numero) {
		return getMapper().getForm(portalService.findById(numero));
	}

	@Override
	public List<PortalForm> getAll() {
		List<Portal> lista = portalService.getAll();
		return getMapper().getFormList(lista);
	}
	
	@Override
	public void saveOrUpdate(PortalForm portal) {
		if(portal.getId()!=0){
		portalPanelesService.deleteByIdPortal(portal.getId());

		}
		portalService.saveOrUpdate(getMapper().getEntidad(portal));
	}

	@Override
	public String delete(int id) {
		Portal portal = new Portal();
		portal.setId(id);
		return portalService.delete(portal);
	}

	@Override
	public PortalForm create() {
		PortalForm portal = new PortalForm();
		portal.setPortales(this.getAll());
		//portal.setServicios(servicioManager.getAll());
		portal.setPaneles(panelesManager.getAll());
		return portal;
	}
	

	
}