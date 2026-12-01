package com.newrol.manager;

import java.util.List;

import com.newrol.form.IndicadorForm;

public interface IndicadorManager {

	IndicadorForm getById(int id);
	
	void saveOrUpdate (IndicadorForm indicador);
	
	void update(IndicadorForm indicador);

	public List<IndicadorForm> getAll();

	IndicadorForm create();


	String delete(int id);



		
}
