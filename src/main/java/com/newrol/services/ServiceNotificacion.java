package com.newrol.services;


import java.util.List;

import com.newrol.form.NotificacionForm;
import com.newrol.model.Notificacion;


public interface ServiceNotificacion extends GenericService<Notificacion> {

	public void flush();
	
	public List<Notificacion> getByUser(String user);

}
