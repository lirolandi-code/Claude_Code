package com.newrol.manager.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.form.PerfilForm;
import com.newrol.form.PerfilMenuPortalForm;
import com.newrol.form.mapper.PerfilMapper;
import com.newrol.form.mapper.PerfilMenuPortalMapper;
import com.newrol.manager.MenuManager;
import com.newrol.manager.PerfilManager;
import com.newrol.manager.PerfilMenuPortalManager;
import com.newrol.manager.PortalManager;
import com.newrol.model.Perfil;
import com.newrol.model.PerfilMenuPortal;
import com.newrol.services.ServiceMenu;
import com.newrol.services.ServicePerfil;
import com.newrol.services.ServicePerfilMenuPortal;


@Service("perfilMenuPortalManager")
public class PerfilMenuPortalManagerImpl implements PerfilMenuPortalManager{

	@Autowired
	ServicePerfilMenuPortal perfilMenuPortalService;
	@Autowired

	
	protected ServicePerfilMenuPortal getService(){
		return perfilMenuPortalService;
	}

	protected PerfilMenuPortalMapper getMapper(){
		return new PerfilMenuPortalMapper();
	}

	@Override
	public PerfilMenuPortalForm getById(int numero) {
		return getMapper().getForm(perfilMenuPortalService.findById(numero));
	}

	@Override
	public List<PerfilMenuPortalForm> getAll() {
		List<PerfilMenuPortal> lista = perfilMenuPortalService.getAll();
		return getMapper().getFormList(lista);
	}
	public List<PerfilMenuPortalForm> getPortalesByPerfilId(Integer idPerfil){
		return getMapper().getFormList(perfilMenuPortalService.getPerfilMenuPortalById(idPerfil));
	
	}
	@Override
	public void saveOrUpdate(PerfilMenuPortalForm perfilMenuPortal) {

		perfilMenuPortalService.saveOrUpdate(getMapper().getEntidad(perfilMenuPortal));
		
	}
	}


