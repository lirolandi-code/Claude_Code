package com.newrol.services;


import java.util.List;

import com.newrol.model.UsuarioAccesosVista;


public interface ServiceUsuarioAccesosVista extends GenericService<UsuarioAccesosVista> {
	
	List<Object> getByFilter(int portalId, int userId);
	
}
