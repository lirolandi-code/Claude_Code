package com.newrol.manager;

import java.util.List;

import com.newrol.form.NovedadForm;

public interface NovedadManager {

	NovedadForm getById(int numero);
	
	void saveOrUpdate (NovedadForm portal);

	public List<NovedadForm> getAll();
}
