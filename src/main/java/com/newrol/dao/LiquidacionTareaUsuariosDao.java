package com.newrol.dao;

import java.util.List;

import com.newrol.model.LiquidacionTareaUsuarios;

public interface LiquidacionTareaUsuariosDao extends GenericDao<LiquidacionTareaUsuarios> {
	List<LiquidacionTareaUsuarios> getByIdLiquidacionTarea(Integer idLiquidacionTarea);
}