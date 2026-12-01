package com.newrol.manager;

import java.util.List;

import com.newrol.form.DataView;
import com.newrol.form.PatologiaForm;

public interface PatologiaManager {

	PatologiaForm getById(int numero);
	
	void saveOrUpdate (PatologiaForm patologia);

	public List<PatologiaForm> getAll();

	DataView delete(PatologiaForm patologia);
}
