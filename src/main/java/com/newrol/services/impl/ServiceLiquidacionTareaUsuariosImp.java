package com.newrol.services.impl;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.dao.GenericDao;
import com.newrol.dao.LiquidacionTareaUsuariosDao;
import com.newrol.model.LiquidacionTareaUsuarios;
import com.newrol.services.ServiceLiquidacionTareaUsuarios;
	
@Service("serviceLiquidacionTareaUsuarios")
public class ServiceLiquidacionTareaUsuariosImp extends GenericServiceImpl<LiquidacionTareaUsuarios> implements ServiceLiquidacionTareaUsuarios{
	@Autowired
	private LiquidacionTareaUsuariosDao liquidacionTareaUsuariosDao;
	
	@Override
	protected GenericDao getDao() {
		// TODO Auto-generated method stub
		return liquidacionTareaUsuariosDao;
	}
	
	@Override
	public List<LiquidacionTareaUsuarios> getByIdLiquidacionTarea(Integer idLiquidacionTarea) {
		return liquidacionTareaUsuariosDao.getByIdLiquidacionTarea(idLiquidacionTarea);
	}
}
