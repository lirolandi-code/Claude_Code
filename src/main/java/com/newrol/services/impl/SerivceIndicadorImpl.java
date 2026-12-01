package com.newrol.services.impl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.dao.GenericDao;
import com.newrol.dao.IndicadorDao;
import com.newrol.model.Indicador;
import com.newrol.services.ServiceIndicador;
	
@Service("serviceIndicador")
public class SerivceIndicadorImpl extends GenericServiceImpl<Indicador> implements ServiceIndicador{

	
	@Autowired
	private IndicadorDao indicadorDao;
	@Override
	protected GenericDao getDao() {
		// TODO Auto-generated method stub
		return indicadorDao;
	}

	public void flush(){
		indicadorDao.flush();
	}

}
