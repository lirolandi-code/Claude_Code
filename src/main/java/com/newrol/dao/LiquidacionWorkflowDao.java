package com.newrol.dao;

import java.util.List;

import com.newrol.model.LiquidacionTareas;
import com.newrol.model.LiquidacionTipos;
import com.newrol.model.LiquidacionWorkflow;

public interface LiquidacionWorkflowDao {
	
	LiquidacionWorkflow getById(Integer id);
	
	List<LiquidacionWorkflow> getAll(String codLiquidacion);
	
	List<LiquidacionTipos> getTipos(String tipo);
	
	List<LiquidacionTareas> getTareasPorTipo(Integer tipo);
	
	void insert(LiquidacionWorkflow workNew);
	
	void updateTarea(LiquidacionWorkflow work);
	
	void delete(String codLiquidacion);
	
	Integer getLastId();

	LiquidacionWorkflow getByIdEvento(int idEvento);
}