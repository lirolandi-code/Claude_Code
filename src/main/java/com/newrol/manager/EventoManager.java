package com.newrol.manager;

import java.util.List;

import com.newrol.form.DataView;
import com.newrol.form.EventoForm;

public interface EventoManager {

	EventoForm getById(int numero);
	
	void saveOrUpdate (EventoForm evento);

	public List<EventoForm> getAll();

	DataView delete(EventoForm evento);

	List<EventoForm> getByFilter(String datetime, int userId);

	Long countEventos(int userId);
}
