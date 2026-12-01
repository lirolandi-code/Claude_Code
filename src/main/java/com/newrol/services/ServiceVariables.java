package com.newrol.services;


import com.newrol.model.Variable;


public interface ServiceVariables extends GenericService<Variable> {
	public Variable findByCodigo(String codigo);

}
