package com.newrol.manager;

import java.util.List;

import com.newrol.form.LookupForm;

public interface LookupManager {

	LookupForm getById(int numero);
	
	void saveOrUpdate (LookupForm lookup);

	public List<LookupForm> getAll();

	LookupForm getByCodigo(String codigoLookup,String codigo);



		
}
