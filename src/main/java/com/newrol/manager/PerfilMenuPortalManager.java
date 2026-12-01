package com.newrol.manager;

import java.util.List;

import com.newrol.form.PerfilMenuPortalForm;
import com.newrol.model.PerfilMenuPortal;

public interface PerfilMenuPortalManager {

	PerfilMenuPortalForm getById(int numero);
	
	void saveOrUpdate (PerfilMenuPortalForm perfilMenuPortal);

	public List<PerfilMenuPortalForm> getAll();

	public List<PerfilMenuPortalForm> getPortalesByPerfilId(Integer idPerfil);


		
}
