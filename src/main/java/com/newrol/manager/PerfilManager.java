package com.newrol.manager;

import java.util.List;

import com.newrol.form.DataView;
import com.newrol.form.PerfilForm;

public interface PerfilManager {

	PerfilForm getById(int numero);
	
	void saveOrUpdate (PerfilForm perfil);
	void update (PerfilForm perfil);


	public List<PerfilForm> getAll();

	PerfilForm create();

	void getPortales();

	DataView delete(int id);



		
}
