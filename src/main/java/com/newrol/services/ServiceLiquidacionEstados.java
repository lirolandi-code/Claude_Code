package com.newrol.services;


import com.newrol.model.LiquidacionEstados;


public interface ServiceLiquidacionEstados extends GenericService<LiquidacionEstados>{

	public LiquidacionEstados getByCodigo(String codLiquidacion);
	
}
