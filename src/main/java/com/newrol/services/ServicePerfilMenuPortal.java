package com.newrol.services;


import java.util.List;

import com.newrol.model.MenuPortal;
import com.newrol.model.PerfilMenuPortal;


public interface ServicePerfilMenuPortal extends GenericService<PerfilMenuPortal> {
	public List<PerfilMenuPortal> getPerfilMenuPortalById(Integer idPerfil);
};


