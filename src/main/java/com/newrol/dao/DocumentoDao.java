package com.newrol.dao;

import com.newrol.model.Documento;

public interface DocumentoDao extends GenericDao<Documento> {

	Documento findByNombre(String nombre);

}