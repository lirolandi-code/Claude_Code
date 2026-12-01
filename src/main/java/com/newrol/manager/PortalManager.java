package com.newrol.manager;

import java.util.List;

import com.newrol.form.PortalForm;

public interface PortalManager {

	PortalForm getById(int numero);
	
	void saveOrUpdate (PortalForm portal);

	public List<PortalForm> getAll();

	String delete(int id);

	PortalForm create();


}
