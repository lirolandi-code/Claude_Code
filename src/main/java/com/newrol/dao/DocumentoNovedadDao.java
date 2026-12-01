package com.newrol.dao;

import java.util.List;

import com.newrol.model.DocumentoNovedad;

public interface DocumentoNovedadDao extends GenericDao<DocumentoNovedad> {

	public List<DocumentoNovedad> findByNumeroNovedad(Integer numeroNovedad);
	public DocumentoNovedad findByNumeroDocumento(Integer numeroDocumento);

	public Boolean tieneDocumentos(int numNovedad);

}