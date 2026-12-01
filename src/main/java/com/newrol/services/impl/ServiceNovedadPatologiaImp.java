package com.newrol.services.impl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import com.newrol.dao.GenericDao;
import com.newrol.dao.NovedadPatologiaDao;
import com.newrol.form.PatologiaForm;
import com.newrol.model.LegajoFoto;
import com.newrol.model.NovedadPatologia;
import com.newrol.model.Patologia;
import com.newrol.services.ServiceNovedadPatologia;
	
@Service("serviceNovedadPatologia")
public class ServiceNovedadPatologiaImp extends GenericServiceImpl<NovedadPatologia> implements ServiceNovedadPatologia{

	
	@Autowired
	private NovedadPatologiaDao novedadPatologiaDao;
	@Override
	protected GenericDao getDao() {
		// TODO Auto-generated method stub
		return novedadPatologiaDao;
	}
	
	@Override
	public NovedadPatologia findByNroNovedad(Integer nronovedad) {
		// TODO Auto-generated method stub
		return novedadPatologiaDao.findByNroNovedad(nronovedad);
	}

	@Override
	public List<NovedadPatologia> findByPatologia(Patologia patologia) {
		// TODO Auto-generated method stub
		return novedadPatologiaDao.findByPatologia(patologia);
	}

}
