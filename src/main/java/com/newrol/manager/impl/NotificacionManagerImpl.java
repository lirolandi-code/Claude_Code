package com.newrol.manager.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.form.IndicadorForm;
import com.newrol.form.NotificacionForm;
import com.newrol.form.mapper.NotificacionMapper;
import com.newrol.manager.NotificacionManager;
import com.newrol.model.Notificacion;
import com.newrol.services.ServiceNotificacion;

@Service("notificacionManager")
public class NotificacionManagerImpl implements NotificacionManager {

	@Autowired
	ServiceNotificacion notificacionService;

	protected NotificacionMapper getMapper() {
		return new NotificacionMapper();
	}

	@Override
	@Transactional
	public NotificacionForm getById(int id) {
		return getMapper().getForm(notificacionService.findById(id));
	}

	@Override
	public List<NotificacionForm> getAll() {
		List<Notificacion> lista = notificacionService.getAll();
		return getMapper().getFormList(lista);
	}
	
	@Override
	public NotificacionForm create() {
		NotificacionForm notificacion = new NotificacionForm();

		return notificacion;
	}

	@Override
	public List<NotificacionForm> getByUser(String user) {
		List<NotificacionForm> lista = getMapper().getFormList(notificacionService.getByUser(user));
		return lista;
	}

	@Override
	public void saveOrUpdate(List<NotificacionForm> notificaciones) {
		for(int i = 0; i < notificaciones.size(); i++) {
			notificacionService.saveOrUpdate(getMapper().getEntidad(notificaciones.get(i)));
		}
		
	}
	
}