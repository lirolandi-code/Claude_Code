package com.newrol.dao;

import java.util.List;

import com.newrol.model.PortalPaneles;


public interface PortalPanelesDao extends GenericDao<PortalPaneles> {
	List<PortalPaneles> getPanelesByPortalId(Integer idPortal);

	void deleteByIdPortal(int id);


}