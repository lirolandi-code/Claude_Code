package com.newrol.manager.impl;

import java.util.Calendar;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.form.DataView;
import com.newrol.form.EventoForm;
import com.newrol.form.mapper.EventoMapper;
import com.newrol.manager.EventoManager;
import com.newrol.model.Evento;
import com.newrol.model.LiquidacionWorkflow;
import com.newrol.services.ServiceEvento;
import com.newrol.services.ServiceLiquidacionWorkflow;

@Service("eventoManager")
public class EventoManagerImpl implements EventoManager{

	@Autowired
	ServiceEvento eventoService;
	
	@Autowired
	ServiceLiquidacionWorkflow liquidacionWorkflowService;
	
	protected ServiceEvento getService(){
		return eventoService;
	}

	protected EventoMapper getMapper(){
		return new EventoMapper();
	}

	@Override
	public EventoForm getById(int id) {
		return getMapper().getForm(eventoService.findById(id));
	}

	@Override
	public List<EventoForm> getAll() {
		List<Evento> lista = eventoService.getAll();
		return getMapper().getFormList(lista);
	}
	
	@Override
	public void saveOrUpdate(EventoForm evento) {
		eventoService.saveOrUpdate(getMapper().getEntidad(evento));
	}
	
	@Override
	public DataView delete(EventoForm evento) {
		DataView respuesta = new DataView();
		eventoService.delete(getMapper().getEntidad(evento));
		return respuesta;
	}

	@Override
	public List<EventoForm> getByFilter(String datetime, int userId) {
		Calendar calendar = Calendar.getInstance();
		calendar.setTimeInMillis(Long.parseLong(datetime));
		int year = calendar.get(Calendar.YEAR); 
		int month = calendar.get(Calendar.MONTH) + 1; 
		
		List<Evento> lista = eventoService.getByFilter(year, month, userId);
		List<EventoForm> listaForm = getMapper().getFormList(lista);
		
		for(EventoForm eventoForm : listaForm) {
			LiquidacionWorkflow work = liquidacionWorkflowService.getByIdEvento(eventoForm.getId());
			if(work != null) {
				eventoForm.setTipoLiquidacion(true);
			}
		}
		
		return listaForm;
	}

	@Override
	public Long countEventos(int userId) {
		Calendar calendar = Calendar.getInstance();
		
		int year = calendar.get(Calendar.YEAR); 
		int month = calendar.get(Calendar.MONTH) + 1; 
		int day = calendar.get(Calendar.DAY_OF_MONTH); 
		
		Long eventos = eventoService.countEventos(year, month, day, userId);
		return eventos;
	}

	
}