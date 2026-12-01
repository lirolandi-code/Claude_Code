package com.newrol.manager;

import java.util.List;
import com.newrol.form.NotificacionForm;

public interface NotificacionManager {

	NotificacionForm getById(int id);
	public List<NotificacionForm> getAll();
	public List<NotificacionForm> getByUser(String user);
	NotificacionForm create();
	void saveOrUpdate(List<NotificacionForm> notificaciones);

}
