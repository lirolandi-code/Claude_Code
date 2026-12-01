package com.newrol.manager;

import java.util.List;

import com.newrol.form.UsuarioAccesosVistaForm;

public interface UsuarioAccesosVistaManager {
	
	List<Object> getByFilter(int portalId, int userId);

}
