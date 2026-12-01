package com.newrol.dao;

import java.util.List;

import com.newrol.model.SeccionesNovedad;

public interface SeccionesNovedadDao extends GenericDao<SeccionesNovedad> {

	List getPasosNovedadByCodNovedad(String codigoNovedad);
	

	
	
}