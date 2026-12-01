package com.newrol.services;


import java.util.List;

import com.newrol.model.PortalPaneles;


public interface ServicePortalPaneles extends GenericService<PortalPaneles> {
	public List<PortalPaneles> getPanelesByPortalId(Integer id);

	public void deleteByIdPortal(int id);
	
};


