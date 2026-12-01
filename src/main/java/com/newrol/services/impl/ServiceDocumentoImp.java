package com.newrol.services.impl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.dao.DocumentoDao;
import com.newrol.dao.GenericDao;
import com.newrol.model.Documento;
import com.newrol.services.ServiceDocumento;
	
@Service("serviceDocumento")
public class ServiceDocumentoImp extends GenericServiceImpl<Documento> implements ServiceDocumento {

	
	@Autowired
	private DocumentoDao DocumentoDao;
	
	@Override
	protected GenericDao getDao() {
		return DocumentoDao;
	}

	@Override
	public Documento findByNombre(String nombre) {
		return DocumentoDao.findByNombre(nombre);
	}

	public DocumentoDao getDocumentoDao() {
		return DocumentoDao;
	}

	public void setDocumentoDao(DocumentoDao documentoDao) {
		DocumentoDao = documentoDao;
	}
	
}
