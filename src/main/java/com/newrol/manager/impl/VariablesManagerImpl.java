package com.newrol.manager.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.form.VariableForm;
import com.newrol.form.mapper.VariableMapper;
import com.newrol.manager.VariablesManager;
import com.newrol.model.Variable;
import com.newrol.services.ServiceVariables;

@Service("variablesManager")
public class VariablesManagerImpl implements VariablesManager{

	@Autowired
	ServiceVariables variablesService;
	
	protected ServiceVariables getService(){
		return variablesService;
	}

	protected VariableMapper getMapper(){
		return new VariableMapper();
	}

	@Override
	public VariableForm getById(int id) {
		return getMapper().getForm(variablesService.findById(id));
	}
	
	@Override
	public VariableForm getByCodigo(String codigo) {
		return getMapper().getForm(variablesService.findByCodigo(codigo));
	}

	@Override
	public List<VariableForm> getAll() {
		List<Variable> lista = variablesService.getAll();
		return getMapper().getFormList(lista);
	}
	
	@Override
	public void saveOrUpdate(VariableForm variable) {

		variablesService.saveOrUpdate(getMapper().getEntidad(variable));
		
	}
	
	@Override
	public void delete(VariableForm variable) {

		variablesService.delete(getMapper().getEntidad(variable));
		
	}

	
}