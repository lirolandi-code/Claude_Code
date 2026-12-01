package com.newrol.manager;

import java.util.List;

import com.newrol.form.EquipoForm;

public interface EquipoManager {
	EquipoForm getById(int numero);
	public List<EquipoForm> getAll();
	
}
