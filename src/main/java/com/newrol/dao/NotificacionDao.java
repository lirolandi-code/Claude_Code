package com.newrol.dao;
import java.util.List;

import com.newrol.form.NotificacionForm;
import com.newrol.model.Notificacion;

public interface NotificacionDao extends GenericDao<Notificacion> {
	public List<Notificacion> getByUser(String user);
	
}