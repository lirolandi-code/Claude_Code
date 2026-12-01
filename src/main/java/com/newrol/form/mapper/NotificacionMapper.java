package com.newrol.form.mapper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import org.hibernate.LazyInitializationException;

import com.newrol.form.NotificacionForm;
import com.newrol.model.Notificacion;

public class NotificacionMapper extends MapperImpl<Notificacion, NotificacionForm> {

	public Notificacion getEntidad(NotificacionForm form) {
		Notificacion ent = new Notificacion();
		if (form != null) {
			if (form.getId() != 0) {
				ent.setId(form.getId());
			}
			ent.setMensaje(form.getMensaje());
			ent.setVigenteDesde(form.getVigenteDesde());
			ent.setVigenteHasta(form.getVigenteHasta());
			ent.setUsuario(form.getUsuario());
			ent.setLeido((form.getLeido().equals(true) ? "S" : "N"));
		}
		return ent;
	}

	public NotificacionForm getForm(Notificacion ent) {
		NotificacionForm form = new NotificacionForm();
		if (ent != null) {
			form.setId(ent.getId());
			form.setMensaje(ent.getMensaje());
			form.setVigenteDesde(ent.getVigenteDesde());
			form.setVigenteHasta(ent.getVigenteHasta());
			form.setUsuario(ent.getUsuario());
			form.setLeido((ent.getLeido().equals("S") ? true : false));
		}
			
		return form;
	}
	
	public List<NotificacionForm> getFormList(List<Notificacion> entList) {
		List<NotificacionForm> list = new ArrayList();
		for(int i=0; i < entList.size(); i++) {
			list.add(getForm(entList.get(i)));
		}
		return list;
	}

}