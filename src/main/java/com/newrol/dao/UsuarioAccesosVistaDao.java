package com.newrol.dao;

import java.util.List;

import com.newrol.model.UsuarioAccesosVista;

public interface UsuarioAccesosVistaDao extends GenericDao<UsuarioAccesosVista> {
	
	List<Object> getByFilter(int portalId, int userId);
}