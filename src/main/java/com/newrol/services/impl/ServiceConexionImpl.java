package com.newrol.services.impl;

import com.newrol.dao.ColoresDao;
import com.newrol.dao.ConexionDao;
import com.newrol.dao.GenericDao;
import com.newrol.model.Color;
import com.newrol.model.Conexion;
import com.newrol.services.ServiceColores;
import com.newrol.services.ServiceConexion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("serviceConexion")
public class ServiceConexionImpl extends GenericServiceImpl<Conexion> implements ServiceConexion {

	@Autowired
	private ConexionDao conexionDao;

	@Override
	protected GenericDao getDao() {
		return conexionDao;
	}

	@Override
	public Integer getLastId() {
		return conexionDao.getLastId();
	}

	@Override
	public List<Conexion> getAllDistinctSessions() {
		return conexionDao.getAllDistinctSessions();
	}

	@Override
	public void deleteBySessionId(String sessionId) {
		conexionDao.deleteBySessionId(sessionId);
	}


}
