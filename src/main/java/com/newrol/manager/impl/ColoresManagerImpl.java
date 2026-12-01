package com.newrol.manager.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.form.ColorForm;
import com.newrol.form.mapper.ColorMapper;
import com.newrol.manager.ColoresManager;
import com.newrol.model.Color;
import com.newrol.services.ServiceColores;

@Service("coloresManager")
public class ColoresManagerImpl implements ColoresManager{

	@Autowired
	ServiceColores coloresService;
	
	protected ServiceColores getService(){
		return coloresService;
	}

	protected ColorMapper getMapper(){
		return new ColorMapper();
	}

	@Override
	public ColorForm getById(int id) {
		return getMapper().getForm(coloresService.findById(id));
	}
	
	@Override
	public List<ColorForm> getAll() {
		List<Color> lista = coloresService.getAll();
		return getMapper().getFormList(lista);
	}
	
	@Override
	public void saveOrUpdate(ColorForm variable) {
		coloresService.saveOrUpdate(getMapper().getEntidad(variable));
	}
	
	@Override
	public void delete(ColorForm color) {
		coloresService.delete(getMapper().getEntidad(color));
	}
}