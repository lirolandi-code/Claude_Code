package com.newrol.dao;

import java.util.List;

import com.newrol.model.PerfilMenuPortal;


public interface PerfilMenuPortalDao extends GenericDao<PerfilMenuPortal> {

	public List<PerfilMenuPortal>  getPerfilMenuPortalById(Integer idPerfil);

	
	
}