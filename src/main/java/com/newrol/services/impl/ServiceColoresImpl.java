package com.newrol.services.impl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.dao.GenericDao;
import com.newrol.dao.ColoresDao;
import com.newrol.model.Color;
import com.newrol.services.ServiceColores;
	
@Service("serviceColores")
public class ServiceColoresImpl extends GenericServiceImpl<Color> implements ServiceColores{

	@Autowired
	private ColoresDao coloresDao;
	@Override
	protected GenericDao getDao() {
		// TODO Auto-generated method stub
		return coloresDao;
	}

	public void flush(){
		coloresDao.flush();
	}

}
