package com.newrol.services;

import com.newrol.model.Documento;

public interface ServiceDocumento extends GenericService<Documento> {

	Documento findByNombre(String nombre);
}
