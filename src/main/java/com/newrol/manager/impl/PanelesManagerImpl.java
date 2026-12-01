package com.newrol.manager.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.form.PanelForm;
import com.newrol.form.mapper.PanelMapper;
import com.newrol.manager.PanelesManager;
import com.newrol.model.Panel;
import com.newrol.services.ServicePaneles;

@Service("panelesManager")
public class PanelesManagerImpl implements PanelesManager{

	@Autowired
	ServicePaneles panelesService;
	
	protected ServicePaneles getService(){
		return panelesService;
	}

	protected PanelMapper getMapper(){
		return new PanelMapper();
	}

	@Override
	public List<PanelForm> getAll() {
		List<Panel> lista = panelesService.getAll();
		return getMapper().getFormList(lista);
	}

	
}