package com.newrol.manager.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.form.LegajosVistaForm;
import com.newrol.form.mapper.LegajosVistaMapper;
import com.newrol.manager.LegajosVistaManager;
import com.newrol.model.LegajosVista;
import com.newrol.services.ServiceLegajosVista;

@Service("legajosVistaManager")
public class LegajosVistaManagerImpl implements LegajosVistaManager{

	@Autowired
	ServiceLegajosVista legajosVistaService;
	
	protected ServiceLegajosVista getService(){
		return legajosVistaService;
	}

	protected LegajosVistaMapper getMapper(){
		return new LegajosVistaMapper();
	}
	
	@Override
	public List<LegajosVista> getAll() {
		List<LegajosVista> lista = legajosVistaService.getAll();
		return lista;
	}
	
}