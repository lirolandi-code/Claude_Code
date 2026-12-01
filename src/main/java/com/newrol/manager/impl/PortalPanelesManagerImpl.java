package com.newrol.manager.impl;

import java.util.Iterator;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.form.PortalPanelesForm;
import com.newrol.form.mapper.PortalPanelesMapper;
import com.newrol.manager.PortalPanelesManager;
import com.newrol.model.PortalPaneles;
import com.newrol.services.ServicePortalPaneles;



@Service("portalPanelesManager")
public class PortalPanelesManagerImpl implements PortalPanelesManager {
	@Autowired
	ServicePortalPaneles servicePortalPaneles;

	@Override
	public PortalPanelesForm getById(int numero) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<PortalPanelesForm> getAll() {
		// TODO Auto-generated method stub
		return null;
	}
	
	protected PortalPanelesMapper getMapper(){
		return new PortalPanelesMapper();
	}

	@Override
	public List<PortalPanelesForm> getPanelesByPortalId(Integer id) {
		List<PortalPaneles> lista = servicePortalPaneles.getPanelesByPortalId(id);
		return getMapper().getFormList(lista);

	}

	@Override
	public void deleteByIdPortal(int id) {
		servicePortalPaneles.deleteByIdPortal(id);
		
	}

}