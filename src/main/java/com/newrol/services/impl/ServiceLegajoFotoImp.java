package com.newrol.services.impl;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.dao.DocumentoDao;
import com.newrol.dao.DocumentoNovedadDao;
import com.newrol.dao.FotoDao;
import com.newrol.dao.GenericDao;
import com.newrol.dao.LegajoFotoDao;
import com.newrol.form.FotoForm;
import com.newrol.model.Documento;
import com.newrol.model.DocumentoNovedad;
import com.newrol.model.Foto;
import com.newrol.model.LegajoFoto;
import com.newrol.services.ServiceDocumento;
import com.newrol.services.ServiceDocumentoNovedad;
import com.newrol.services.ServiceFotoLegajo;
	
@Service("serviceLegajoFoto")
public class ServiceLegajoFotoImp extends GenericServiceImpl<LegajoFoto> implements ServiceFotoLegajo{

	
	@Autowired
	private LegajoFotoDao legajoFotoDao;
	@Autowired
	private FotoDao fotoDao;
	
	@Override
	protected GenericDao getDao() {
		return legajoFotoDao;
	}

	public LegajoFotoDao getLegajoFotoDao() {
		return legajoFotoDao;
	}

	public void saveFoto(Foto ent){
        fotoDao.saveOrUpdate(ent);
	}

	public void setLegajoFotoDao(LegajoFotoDao legajoFotoDao) {
		this.legajoFotoDao = legajoFotoDao;
	}



	@Override
	public LegajoFoto findByLegajo(Integer legajo) {
		// TODO Auto-generated method stub
		return legajoFotoDao.findByLegajo(legajo);
	}



	public FotoDao getFotoDao() {
		return fotoDao;
	}



	public void setFotoDao(FotoDao fotoDao) {
		this.fotoDao = fotoDao;
	}



	
}
