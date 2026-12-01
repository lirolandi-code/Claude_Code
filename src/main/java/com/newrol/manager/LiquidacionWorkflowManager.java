package com.newrol.manager;

import java.util.Date;
import java.util.List;

import com.newrol.form.DataView;
import com.newrol.form.EventoForm;
import com.newrol.form.LiquidacionTareaDatosUsuarioForm;
import com.newrol.form.LiquidacionTipoForm;
import com.newrol.form.LiquidacionWorkflowForm;
import com.newrol.form.TareaForm;
import com.newrol.model.LiquidacionWorkflow;


public interface LiquidacionWorkflowManager {
	public LiquidacionWorkflow getById(Integer id);

	public DataView getAll(String codLiquidacion);
	
	public List<LiquidacionTipoForm> getTipos(String tipo);
	
	public void insert(String codLiquidacion, Integer tipo, String usuario);
	
	public void updateTarea(LiquidacionWorkflowForm work);
	
	public void delete(String codLiquidacion);
	
	public void insertEvento(LiquidacionWorkflowForm work, EventoForm evento, TareaForm tarea);

	public void updateEvento(LiquidacionWorkflowForm work, Date fecha);
	
	public DataView getEquipo(LiquidacionWorkflowForm work);
	
	public void confirmarEquipo(List<LiquidacionTareaDatosUsuarioForm> usuarios);
	
	public Integer getCantidadUsuariosEquipo(LiquidacionWorkflowForm work);
}
