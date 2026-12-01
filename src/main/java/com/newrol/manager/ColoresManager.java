package com.newrol.manager;

import java.util.List;

import com.newrol.form.ColorForm;

public interface ColoresManager {

	ColorForm getById(int id);
	
	void saveOrUpdate (ColorForm color);

	public List<ColorForm> getAll();

	void delete(ColorForm variable);
	
}
