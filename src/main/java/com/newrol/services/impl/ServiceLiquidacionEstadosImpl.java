package com.newrol.services.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.GenericDao;
import com.newrol.dao.LiquidacionEstadosDao;
import com.newrol.model.LiquidacionEstados;
import com.newrol.services.ServiceLiquidacionEstados;
	
@Service("serviceLiquidacionEstados")
@Transactional
public class ServiceLiquidacionEstadosImpl extends GenericServiceImpl<LiquidacionEstados> implements ServiceLiquidacionEstados {	
	@Autowired
	private LiquidacionEstadosDao liquidacionEstadosDao;

	@Override
	public LiquidacionEstados getByCodigo(String codLiquidacion) {
		return liquidacionEstadosDao.getByCodigo(codLiquidacion);
	}

	@Override
	protected GenericDao getDao() {
		return liquidacionEstadosDao;
	}

	
	
}
