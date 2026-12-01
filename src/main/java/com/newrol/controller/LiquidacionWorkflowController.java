package com.newrol.controller;


import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.newrol.form.DataView;
import com.newrol.form.EventoForm;
import com.newrol.form.LiquidacionTareaDatosUsuarioForm;
import com.newrol.form.LiquidacionTipoForm;
import com.newrol.form.LiquidacionWorkflowEventoForm;
import com.newrol.form.LiquidacionWorkflowForm;
import com.newrol.form.TareaForm;
import com.newrol.manager.LiquidacionTareaUsuariosManager;
import com.newrol.manager.LiquidacionWorkflowManager;
import com.newrol.model.LiquidacionTareaUsuarios;
import com.newrol.model.LiquidacionWorkflow;


@Controller
public class LiquidacionWorkflowController extends GeneralOperationsController{
	

	@Autowired
	private LiquidacionWorkflowManager liquidacionWorkflowManager;
	
	
	@RequestMapping(value = "liquidacionesWorkflow/listado/{sessionId}/{codLiquidacion}", method = RequestMethod.GET)
	public @ResponseBody DataView getLiquidacionWorkflow(@PathVariable("sessionId") String sessionId, @PathVariable("codLiquidacion") String codLiquidacion) {

		DataView respuesta = liquidacionWorkflowManager.getAll(codLiquidacion);
		return respuesta;
		
	}
	
	@RequestMapping(value = "liquidacionesWorkflow/tipos/{sessionId}/{tipo}", method = RequestMethod.GET)
	public @ResponseBody DataView getLiquidacionTipos(@PathVariable("sessionId") String sessionId, @PathVariable("tipo") String tipo) {

		List<LiquidacionTipoForm> tipos = liquidacionWorkflowManager.getTipos(tipo);
		DataView respuesta = new DataView();
		respuesta.getResponse().put("tipos", tipos);
		return respuesta;
		
	}
	
	@RequestMapping(value = "liquidacionesWorkflow/insert/{sessionId}/{codLiquidacion}/{tipo}/{usuario}", method = RequestMethod.POST)
	public @ResponseBody DataView insert(@PathVariable("sessionId") String sessionId, 
			@PathVariable("codLiquidacion") String codLiquidacion, @PathVariable("tipo") Integer tipo, @PathVariable("usuario") String usuario) {

		liquidacionWorkflowManager.insert(codLiquidacion, tipo, usuario);
		DataView respuesta = new DataView();
		respuesta.setResponseString("Las tareas se crearon con exito!");
		return respuesta;
		  
	}
	
	@RequestMapping(value = "liquidacionesWorkflow/update/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView updateTarea(@PathVariable("sessionId") String sessionId, @RequestBody LiquidacionWorkflowForm work, HttpServletRequest  request) {

		liquidacionWorkflowManager.updateTarea(work);
		DataView respuesta = new DataView();
		respuesta.setResponseString("La tarea se modifico con exito!");
		return respuesta;
		  
	}
	
	@RequestMapping(value = "liquidacionesWorkflow/delete/{sessionId}/{codLiquidacion}", method = RequestMethod.POST)
	public @ResponseBody DataView delete(@PathVariable("sessionId") String sessionId, @PathVariable("codLiquidacion") String codLiquidacion) {

		liquidacionWorkflowManager.delete(codLiquidacion);
		DataView respuesta = new DataView();
		respuesta.setResponseString("Las tareas se eliminaron con exito!");
		return respuesta;
	}
	
	@RequestMapping(value = "liquidacionesWorkflow/insertEvento/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView insertEvento(@PathVariable("sessionId") String sessionId, @RequestBody LiquidacionWorkflowEventoForm work, HttpServletRequest request) {
		
		Integer cantidadUsuariosEquipo = liquidacionWorkflowManager.getCantidadUsuariosEquipo(work.getWork());
		
		if(cantidadUsuariosEquipo == 0) {
			liquidacionWorkflowManager.insertEvento(work.getWork(), work.getEvento(), work.getTarea());
		} else {
			liquidacionWorkflowManager.updateEvento(work.getWork(), work.getEvento().getFechaHoraDesde());
		}
		
		DataView respuesta = new DataView();
		respuesta.setResponseString("La tarea se modifico con exito!");
		return respuesta;
		  
	}
	
	@RequestMapping(value = "liquidacionesWorkflow/getEquipo/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getEquipo(@PathVariable("sessionId") String sessionId, @RequestBody LiquidacionWorkflowForm work, HttpServletRequest request) {
		
		DataView respuesta = liquidacionWorkflowManager.getEquipo(work);
		return respuesta;
	}
	
	@RequestMapping(value = "liquidacionesWorkflow/confirmarEquipo/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView confirmarEquipo(@PathVariable("sessionId") String sessionId, @RequestBody List<LiquidacionTareaDatosUsuarioForm> usuarios, HttpServletRequest request) {
		
		liquidacionWorkflowManager.confirmarEquipo(usuarios);
		
		DataView respuesta = new DataView();
		respuesta.setResponseString("El equipo se confirmo con exito!");
		return respuesta;
	}
	
}
