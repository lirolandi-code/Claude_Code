package com.newrol.manager.impl;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.form.LiquidacionTareaUsuariosForm;
import com.newrol.form.mapper.LiquidacionTareaUsuariosMapper;
import com.newrol.manager.LiquidacionTareaUsuariosManager;
import com.newrol.services.ServiceLiquidacionTareaUsuarios;

@Service("liquidacionTareaUsuariosManager")
public class LiquidacionTareaUsuariosManagerImpl implements LiquidacionTareaUsuariosManager{

	@Autowired
	ServiceLiquidacionTareaUsuarios liquidacionTareaUsuariosService;
	
	protected ServiceLiquidacionTareaUsuarios getService(){
		return liquidacionTareaUsuariosService;
	}

	protected LiquidacionTareaUsuariosMapper getMapper(){
		return new LiquidacionTareaUsuariosMapper();
	}

	
	@Override
	public void saveOrUpdate(LiquidacionTareaUsuariosForm liquidacionTareaUsuarios) {
		liquidacionTareaUsuariosService.saveOrUpdate(getMapper().getEntidad(liquidacionTareaUsuarios));
	}
	
	@Override
	public void delete(LiquidacionTareaUsuariosForm liquidacionTareaUsuarios) {
		liquidacionTareaUsuariosService.delete(getMapper().getEntidad(liquidacionTareaUsuarios));
	}
}