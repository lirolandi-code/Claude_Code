package com.newrol.dao;

import java.util.Date;
import java.util.List;

import com.newrol.model.Evento;

public interface EventoDao extends GenericDao<Evento> {


	List<Evento> getByFilter(int anio, int mes, int userId);

	Long countEventos(int anio, int mes, int dia, int userId);

	Date getFechaById(Integer id);
}