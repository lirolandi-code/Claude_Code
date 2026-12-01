package com.newrol.dao;

import com.newrol.model.LiquidacionEstados;
import com.newrol.model.LiquidacionProcesosActivos;
import com.newrol.model.MenuBotoneraLiquidaciones;

import java.util.List;

public interface LiquidacionEstadosDao extends GenericDao<LiquidacionEstados>{
	public LiquidacionProcesosActivos chequearValorizar();

	public List<MenuBotoneraLiquidaciones> getBotoneraLiquidaciones();

	public LiquidacionEstados getPorcentajeByCodigo(String codLiquidacion);

	public LiquidacionEstados getByCodigo(String codLiquidacion);
}
