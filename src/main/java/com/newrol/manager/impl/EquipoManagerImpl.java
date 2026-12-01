package com.newrol.manager.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.form.EquipoForm;
import com.newrol.form.mapper.EquipoMapper;
import com.newrol.manager.EquipoManager;
import com.newrol.model.Equipo;
import com.newrol.services.ServiceEquipo;

@Service("equipoManager")
public class EquipoManagerImpl implements EquipoManager{

	@Autowired
	ServiceEquipo equipoService;
	
	protected ServiceEquipo getService(){
		return equipoService;
	}

	protected EquipoMapper getMapper(){
		return new EquipoMapper();
	}

	@Override
	public EquipoForm getById(int id) {
		return getMapper().getForm(equipoService.findById(id));
	}
	

	@Override
	public List<EquipoForm> getAll() {
		List<Equipo> lista = equipoService.getAll();
		return getMapper().getFormList(lista);
	}

	
}