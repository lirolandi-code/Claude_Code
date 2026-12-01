package com.newrol.manager.impl;

import java.util.Iterator;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.form.MenuForm;
import com.newrol.form.MenuPortalForm;
import com.newrol.form.PerfilForm;
import com.newrol.form.PerfilMenuPortalForm;
import com.newrol.form.mapper.MenuMapper;
import com.newrol.form.mapper.MenuPortalMapper;
import com.newrol.form.mapper.PerfilMapper;
import com.newrol.manager.MenuManager;
import com.newrol.manager.MenuPortalManager;
import com.newrol.manager.PerfilManager;
import com.newrol.manager.PerfilMenuPortalManager;
import com.newrol.manager.PortalManager;
import com.newrol.model.Menu;
import com.newrol.model.MenuPortal;
import com.newrol.model.Perfil;
import com.newrol.model.PerfilMenuPortal;
import com.newrol.model.Portal;
import com.newrol.services.ServiceMenu;
import com.newrol.services.ServiceMenuPortal;
import com.newrol.services.ServicePerfil;
import com.newrol.services.ServicePerfilMenuPortal;

@Service("menuPortalManager")
public class MenuPortalManagerImpl implements MenuPortalManager {



	@Autowired
	ServiceMenuPortal serviceMenuPortal;

	@Override
	public PerfilForm getById(int numero) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void saveOrUpdate(MenuPortalForm menuPortal) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void update(MenuPortalForm menuPortal) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public List<MenuPortalForm> getAll() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public MenuPortalForm create() {
		// TODO Auto-generated method stub
		return null;
	}

	protected MenuPortalMapper getMapper(){
		return new MenuPortalMapper();
	}
	@Override
	public List<MenuPortalForm> getMenuesByPortalId(Integer id) {
		List<MenuPortal> lista = serviceMenuPortal.getMenuesByPortalId(id);
		return getMapper().getFormList(lista);

	}


	

}