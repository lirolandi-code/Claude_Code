package com.newrol.manager.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.form.UsuarioAccesosVistaForm;
import com.newrol.form.mapper.UsuarioAccesosVistaMapper;
import com.newrol.manager.UsuarioAccesosVistaManager;
import com.newrol.model.UsuarioAccesosVista;
import com.newrol.services.ServiceUsuarioAccesosVista;

@Service("usuarioAccesosVistaManager")
public class UsuarioAccesosVistaManagerImpl implements UsuarioAccesosVistaManager{

	@Autowired
	ServiceUsuarioAccesosVista usuarioAccesosVistaService;
	
	protected ServiceUsuarioAccesosVista getService(){
		return usuarioAccesosVistaService;
	}

	protected UsuarioAccesosVistaMapper getMapper(){
		return new UsuarioAccesosVistaMapper();
	}
	
	@Override
	public List<Object> getByFilter(int portalId, int userId) {
		List<Object> lista = usuarioAccesosVistaService.getByFilter(portalId, userId);
		return lista;
	}
	
}