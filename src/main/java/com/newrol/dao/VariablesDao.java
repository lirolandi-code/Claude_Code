package com.newrol.dao;

import com.newrol.model.Variable;

public interface VariablesDao extends GenericDao<Variable> {
	public Variable findByCodigo(String codigo);

}