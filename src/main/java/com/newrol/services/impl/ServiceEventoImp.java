package com.newrol.services.impl;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.dao.GenericDao;
import com.newrol.dao.EventoDao;
import com.newrol.model.Evento;
import com.newrol.services.ServiceEvento;
	
@Service("serviceEvento")
public class ServiceEventoImp extends GenericServiceImpl<Evento> implements ServiceEvento{
	@Autowired
	private EventoDao eventoDao;
	
	@Override
	protected GenericDao getDao() {
		// TODO Auto-generated method stub
		return eventoDao;
	}
	@Override
	public List<Evento> getByFilter(int anio, int mes, int userId) {
		// TODO Auto-generated method stub
		return eventoDao.getByFilter(anio, mes, userId);
	}
	@Override
	public Long countEventos(int anio, int mes, int dia, int userId) {
		// TODO Auto-generated method stub
		return eventoDao.countEventos(anio, mes, dia, userId);
	}
	@Override
	public Date getFechaById(Integer id) {
		return eventoDao.getFechaById(id);
	}
}
