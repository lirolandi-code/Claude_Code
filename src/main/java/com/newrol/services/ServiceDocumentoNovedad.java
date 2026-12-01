package com.newrol.services;

import java.util.List;

import com.newrol.model.DocumentoNovedad;

public interface ServiceDocumentoNovedad extends GenericService<DocumentoNovedad> {

	public List<DocumentoNovedad> findByNumeroNovedad(Integer numeroNovedad);
	public DocumentoNovedad findByNumeroDocumento(Integer numeroDocumento);

	public Boolean tieneDocumentos(int numNovedad);


}
