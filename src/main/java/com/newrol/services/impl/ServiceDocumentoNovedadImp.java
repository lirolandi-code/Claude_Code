package com.newrol.services.impl;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.dao.DocumentoDao;
import com.newrol.dao.DocumentoNovedadDao;
import com.newrol.dao.GenericDao;
import com.newrol.model.Documento;
import com.newrol.model.DocumentoNovedad;
import com.newrol.services.ServiceDocumento;
import com.newrol.services.ServiceDocumentoNovedad;
	
@Service("serviceDocumentoNovedad")
public class ServiceDocumentoNovedadImp extends GenericServiceImpl<DocumentoNovedad> implements ServiceDocumentoNovedad {

	
	@Autowired
	private DocumentoNovedadDao documentoNovedadDao;
	
	@Override
	protected GenericDao getDao() {
		return documentoNovedadDao;
	}

	public DocumentoNovedadDao getDocumentoNovedadDao() {
		return documentoNovedadDao;
	}

	public void setDocumentoNovedadDao(DocumentoNovedadDao documentoNovedadDao) {
		this.documentoNovedadDao = documentoNovedadDao;
	}

	@Override
	public List<DocumentoNovedad> findByNumeroNovedad(Integer numeroNovedad) {
		// TODO Auto-generated method stub
		return documentoNovedadDao.findByNumeroNovedad(numeroNovedad);
	}


	public DocumentoNovedad findByNumeroDocumento(Integer numeroDocumento) {
		// TODO Auto-generated method stub
		return documentoNovedadDao.findByNumeroDocumento(numeroDocumento);
	}

	
	public Boolean tieneDocumentos(int numNovedad) {
		return documentoNovedadDao.tieneDocumentos(numNovedad);
	}

}
