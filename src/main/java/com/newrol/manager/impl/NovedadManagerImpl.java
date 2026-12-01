package com.newrol.manager.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.form.NovedadForm;
import com.newrol.form.mapper.NovedadMapper;
import com.newrol.manager.NovedadManager;
import com.newrol.model.Novedad;
import com.newrol.services.ServiceNovedad;

@Service("novedadManager")
public class NovedadManagerImpl implements NovedadManager{

	@Autowired
	ServiceNovedad novedadService;
	
	protected ServiceNovedad getService(){
		return novedadService;
	}

	protected NovedadMapper getMapper(){
		return new NovedadMapper();
	}

	@Override
	public NovedadForm getById(int numero) {
		return getMapper().getForm(novedadService.findById(numero));
	}

	@Override
	public List<NovedadForm> getAll() {
		List<Novedad> lista = novedadService.getAll();
		return getMapper().getFormList(lista);
	}
	@Override
	public void saveOrUpdate(NovedadForm novedad) {

		novedadService.saveOrUpdate(getMapper().getEntidad(novedad));
		
	}
	

	
}