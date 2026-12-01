package com.newrol.manager;

import java.util.List;

import com.newrol.form.PortalPanelesForm;
import com.newrol.model.PortalPaneles;

public interface PortalPanelesManager {

	PortalPanelesForm getById(int numero);
	public List<PortalPanelesForm> getAll();
	List<PortalPanelesForm> getPanelesByPortalId(Integer id);
	public void deleteByIdPortal(int id);
}
