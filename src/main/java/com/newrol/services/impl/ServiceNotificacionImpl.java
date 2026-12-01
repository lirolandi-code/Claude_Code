package com.newrol.services.impl;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.dao.GenericDao;
import com.newrol.dao.NotificacionDao;
import com.newrol.form.NotificacionForm;
import com.newrol.model.Notificacion;
import com.newrol.services.ServiceNotificacion;
	
@Service("serviceNotificacion")
public class ServiceNotificacionImpl extends GenericServiceImpl<Notificacion> implements ServiceNotificacion{

	
	@Autowired
	private NotificacionDao notificacionDao;
	@Override
	protected GenericDao getDao() {
		// TODO Auto-generated method stub
		return notificacionDao;
	}

	public void flush(){
		notificacionDao.flush();
	}

	@Override
	public List<Notificacion> getByUser(String user) {
		List<Notificacion> lista = notificacionDao.getByUser(user);
		return lista;
	}

}
