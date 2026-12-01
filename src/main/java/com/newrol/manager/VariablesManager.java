package com.newrol.manager;

import java.util.List;

import com.newrol.form.VariableForm;

public interface VariablesManager {

	VariableForm getById(int id);
	
	void saveOrUpdate (VariableForm variable);

	public List<VariableForm> getAll();

	void delete(VariableForm variable);
	
	public VariableForm getByCodigo(String codigo);
}
