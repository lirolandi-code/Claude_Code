package com.newrol.form.mapper;

import com.newrol.form.EventoForm;
import com.newrol.model.Evento;
import com.newrol.model.Patologia;
import com.newrol.model.Usuario;

public class EventoMapper extends MapperImpl<Evento,EventoForm>{


	public Evento getEntidad(EventoForm form) {
		Evento ent = new Evento();
		if (form != null){		
			if (form.getId()!=0){
				ent.setId(form.getId());
			}	
			ent.setTitulo(form.getTitulo());
			ent.setDescripcion(form.getDescripcion());
			ent.setFechaHoraDesde(form.getFechaHoraDesde());
			ent.setFechaHoraHasta(form.getFechaHoraHasta());
			ent.setImportancia(form.getImportancia());
			ent.setDiaCompleto(form.getDiaCompleto());
			
			if (form.getIdUsuario()!=null && form.getIdUsuario()!=0){
				Usuario usuario = new Usuario();
				usuario.setId(form.getIdUsuario());
				ent.setUsuario(usuario);	
			}
			
		}
		return ent;
	}

	public EventoForm getForm(Evento ent) {
		EventoForm evento = new EventoForm();
		if (ent != null){
			evento.setId(ent.getId());
			evento.setTitulo(ent.getTitulo());
			evento.setDescripcion(ent.getDescripcion());
			evento.setFechaHoraDesde(ent.getFechaHoraDesde());
			evento.setFechaHoraHasta(ent.getFechaHoraHasta());
			evento.setImportancia(ent.getImportancia());
			evento.setDiaCompleto(ent.getDiaCompleto());
			evento.setIdUsuario(ent.getUsuario().getId());
		}
		return evento;
	}


}