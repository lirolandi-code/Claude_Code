
package com.newrol.manager.impl;

import java.io.Serializable;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.form.DocumentoForm;
import com.newrol.form.mapper.DocumentoMapper;
import com.newrol.manager.DocumentoManager;
import com.newrol.model.Documento;
import com.newrol.services.ServiceDocumento;

@Service("documentoManager")
public class DocumentoManagerImpl implements DocumentoManager {

	@Autowired
	ServiceDocumento documentoService;
	
	public DocumentoManagerImpl() {
		
	}
	
	protected ServiceDocumento getService(){
		return documentoService;
	}

	protected DocumentoMapper getMapper(){
		return new DocumentoMapper();
	}

	@Override
	public DocumentoForm getById(int numero) {
		return getMapper().getForm(documentoService.findById(numero));
	}

	@Override
	public int saveOrUpdate(DocumentoForm documento) {
		Documento entidad = getMapper().getEntidad(documento);
		documentoService.saveOrUpdate(entidad);
		return entidad.getId();
	}
	@Override
	public int saveManual(DocumentoForm doc) {
		Documento entidad = getMapper().getEntidad(doc);
		documentoService.saveManual(entidad);
		return entidad.getId();
	}


	@Override
	public List<DocumentoForm> getAll() {
		List<Documento> lista = documentoService.getAll();
		return getMapper().getFormList(lista);
	}

	@Override
	public DocumentoForm getByNombre(String nombre) {
		return getMapper().getForm(documentoService.findByNombre(nombre));
	}

	public ServiceDocumento getDocumentoService() {
		return documentoService;
	}

	public void setDocumentoService(ServiceDocumento documentoService) {
		this.documentoService = documentoService;
	}

	@Override
	public void delete(DocumentoForm doc) {
		Documento entidad = getMapper().getEntidad(doc);
		documentoService.delete(entidad);
	
		
	}

	
}