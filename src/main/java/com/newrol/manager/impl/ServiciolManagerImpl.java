package com.newrol.manager.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.form.ServicioForm;
import com.newrol.form.mapper.ServicioMapper;
import com.newrol.manager.PerfilManager;
import com.newrol.manager.ServicioManager;
import com.newrol.model.Servicio;
import com.newrol.services.ServiceServicio;

@Service("servicioManager")
public class ServiciolManagerImpl implements ServicioManager {

	@Autowired
	ServiceServicio servicioService;
	@Autowired
	PerfilManager perfilManager;
	
	protected ServiceServicio getService(){
		return servicioService;
	}

	protected ServicioMapper getMapper(){
		return new ServicioMapper();
	}

	@Override
	public List<ServicioForm> getAll() {
		List<Servicio> lista = servicioService.getAll();
		return getMapper().getFormList(lista);
	}
}