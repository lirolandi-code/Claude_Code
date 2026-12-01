package com.newrol.manager.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.form.UsuarioAccesosForm;
import com.newrol.form.mapper.UsuarioAccesosMapper;
import com.newrol.manager.UsuarioAccesosManager;
import com.newrol.model.UsuarioAccesos;
import com.newrol.services.ServiceUsuarioAccesos;

@Service("usuarioAccesosManager")
public class UsuarioAccesosManagerImpl implements UsuarioAccesosManager{

	@Autowired
	ServiceUsuarioAccesos usuarioAccesosService;
	
	protected ServiceUsuarioAccesos getService(){
		return usuarioAccesosService;
	}

	protected UsuarioAccesosMapper getMapper(){
		return new UsuarioAccesosMapper();
	}
	
	@Override
	public void saveOrUpdate(UsuarioAccesosForm usuarioAccesos) {

		usuarioAccesosService.saveOrUpdate(getMapper().getEntidad(usuarioAccesos));
		
	}
	
}