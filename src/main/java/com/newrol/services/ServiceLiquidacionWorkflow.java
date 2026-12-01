package com.newrol.services;


import java.util.Date;
import java.util.List;

import com.newrol.model.Evento;
import com.newrol.model.LiquidacionTareas;
import com.newrol.model.LiquidacionTipos;
import com.newrol.model.LiquidacionWorkflow;
import com.newrol.model.Tarea;
import com.newrol.model.Usuario;

 
public interface ServiceLiquidacionWorkflow {
	public LiquidacionWorkflow getById(Integer id);

	public List<LiquidacionWorkflow> getAll(String codLiquidacion);
	
	public List<LiquidacionTipos> getTipos(String tipo);
	
	public List<LiquidacionTareas> getTareasPorTipo(Integer tipo);
	
	public void insert(LiquidacionWorkflow workNew);
	
	public void updateTarea(LiquidacionWorkflow work);
	
	public void delete(String codLiquidacion);
	
	public void insertEvento(LiquidacionWorkflow work, Evento evento, Tarea tarea);
	
	public void updateEvento(LiquidacionWorkflow work, Date fecha);

	public LiquidacionWorkflow getByIdEvento(int idEvento);
	
	public Integer getLastId();
}
