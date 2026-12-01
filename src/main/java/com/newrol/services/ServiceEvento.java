package com.newrol.services;


import java.util.Date;
import java.util.List;

import com.newrol.model.Evento;


public interface ServiceEvento extends GenericService<Evento> {

	Date getFechaById(Integer id);

	List<Evento> getByFilter(int anio, int mes, int userId);

	Long countEventos(int anio, int mes, int dia, int userId);

}
