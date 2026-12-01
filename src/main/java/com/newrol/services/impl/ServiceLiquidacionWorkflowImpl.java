package com.newrol.services.impl;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import com.newrol.dao.GenericDao;
import com.newrol.dao.LiquidacionWorkflowDao;
import com.newrol.model.Evento;
import com.newrol.model.LiquidacionTareaUsuarios;
import com.newrol.model.LiquidacionTareas;
import com.newrol.model.LiquidacionTipos;
import com.newrol.model.LiquidacionWorkflow;
import com.newrol.model.Tarea;
import com.newrol.model.Usuario;
import com.newrol.services.ServiceEvento;
import com.newrol.services.ServiceLiquidacionTareaUsuarios;
import com.newrol.services.ServiceLiquidacionWorkflow;
import com.newrol.services.ServiceTarea;
import com.newrol.services.ServiceUsuario;
	
@Service("serviceLiquidacionWorkflow")
@Transactional
public class ServiceLiquidacionWorkflowImpl implements ServiceLiquidacionWorkflow {	
	@Autowired
	private LiquidacionWorkflowDao liquidacionWorkflowDao;
	
	@Autowired
	private ServiceEvento eventoService;
	
	@Autowired
	private ServiceTarea tareaService;
	
	@Autowired
	private ServiceUsuario usuarioService;
	
	@Autowired
	private ServiceLiquidacionTareaUsuarios liquidacionTareaUsuariosService;
	
	@Override
	public LiquidacionWorkflow getById(Integer id) {
		return liquidacionWorkflowDao.getById(id);
	}

	
	@Override
	public List<LiquidacionWorkflow> getAll(String codLiquidacion) {
		return liquidacionWorkflowDao.getAll(codLiquidacion);
	}

	@Override
	public List<LiquidacionTipos> getTipos(String tipo) {
		return liquidacionWorkflowDao.getTipos(tipo);
	}

	@Override
	public List<LiquidacionTareas> getTareasPorTipo(Integer tipo) {
		return liquidacionWorkflowDao.getTareasPorTipo(tipo);
	}

	@Override
	public void insert(LiquidacionWorkflow workNew) {
		liquidacionWorkflowDao.insert(workNew);
	
	}

	@Override
	public void updateTarea(LiquidacionWorkflow work) {
		liquidacionWorkflowDao.updateTarea(work);
		if(work.getIdTarea() != null) {
			Tarea tarea = tareaService.findById(work.getIdTarea());
			if(work.getEstado() == null) {
				tarea.setEstado("A");
			} else {
				tarea.setEstado("C");
			}
			tareaService.saveOrUpdate(tarea);
		}
	}

	@Override
	public void delete(String codLiquidacion) {
		List<LiquidacionWorkflow> workflow = liquidacionWorkflowDao.getAll(codLiquidacion);
		
		for(LiquidacionWorkflow work : workflow) {
			List<LiquidacionTareaUsuarios> liquidacionTareaUsuarios = liquidacionTareaUsuariosService.getByIdLiquidacionTarea(work.getId());
			if(liquidacionTareaUsuarios != null) {
				for(LiquidacionTareaUsuarios liquidacionTarea : liquidacionTareaUsuarios) {
					Integer idEvento = liquidacionTarea.getIdEvento();
					Integer idTarea = liquidacionTarea.getIdTarea();
					
					//se elimina primero por la constrain de evento y tarea
					liquidacionTareaUsuariosService.delete(liquidacionTarea);
					
					Evento evento = eventoService.findById(idEvento);
					eventoService.delete(evento);
					Tarea tarea = tareaService.findById(idTarea);
					tareaService.delete(tarea);
				}
			}
		}
		
		liquidacionWorkflowDao.delete(codLiquidacion);
	}

	@Override
	public void insertEvento(LiquidacionWorkflow work, Evento evento, Tarea tarea) {
		eventoService.saveOrUpdate(evento);
		Integer idEvento = liquidacionWorkflowDao.getLastId();
		
		tareaService.saveOrUpdate(tarea);
		Integer idTarea = liquidacionWorkflowDao.getLastId();
		
//		work.setIdEvento(idEvento);
//		work.setIdTarea(idTarea);
		liquidacionWorkflowDao.updateTarea(work);
		
		List<Usuario> usuariosEquipo = getEquipo(work.getUsuario());
		if(usuariosEquipo != null) {
			for(Usuario usuario : usuariosEquipo) {
				LiquidacionTareaUsuarios liquidacionTareaUsuarios = new LiquidacionTareaUsuarios();
				if(!usuario.getAlias().equalsIgnoreCase(work.getUsuario())) {
					Evento eventoUsuarioEquipo = clonarEvento(evento);
					eventoUsuarioEquipo.setUsuario(usuario);
					eventoService.saveOrUpdate(eventoUsuarioEquipo);
					Integer idEventoUsuarioEquipo = liquidacionWorkflowDao.getLastId();
					
					Tarea tareaUsuarioEquipo = clonarTarea(tarea);
					tareaUsuarioEquipo.setIdUsuario(usuario.getId());
					tareaService.saveOrUpdate(tareaUsuarioEquipo);
					Integer idTareaUsuarioEquipo = liquidacionWorkflowDao.getLastId();
					
					liquidacionTareaUsuarios.setIdEvento(idEventoUsuarioEquipo);
					liquidacionTareaUsuarios.setIdTarea(idTareaUsuarioEquipo);
					liquidacionTareaUsuarios.setIdLiquidacionWorkflow(work.getId());
					liquidacionTareaUsuarios.setIdUsuario(usuario.getId());
					liquidacionTareaUsuariosService.saveOrUpdate(liquidacionTareaUsuarios);
				} else {
					liquidacionTareaUsuarios.setIdEvento(idEvento);
					liquidacionTareaUsuarios.setIdTarea(idTarea);
					liquidacionTareaUsuarios.setIdLiquidacionWorkflow(work.getId());
					liquidacionTareaUsuarios.setIdUsuario(usuario.getId());
					liquidacionTareaUsuariosService.saveOrUpdate(liquidacionTareaUsuarios);
				}
			}
		} else {
			LiquidacionTareaUsuarios liquidacionTareaUsuarios = new LiquidacionTareaUsuarios();
			liquidacionTareaUsuarios.setIdEvento(idEvento);
			liquidacionTareaUsuarios.setIdTarea(idTarea);
			liquidacionTareaUsuarios.setIdLiquidacionWorkflow(work.getId());
			liquidacionTareaUsuarios.setIdUsuario(usuarioService.getUserByAlias(work.getUsuario()).getId());
			liquidacionTareaUsuariosService.saveOrUpdate(liquidacionTareaUsuarios);
		}
		
	}
	
	public Evento clonarEvento(Evento evento) {
		Evento cloneEvent = new Evento();
		cloneEvent.setDescripcion(evento.getDescripcion());
		cloneEvent.setDiaCompleto(evento.getDiaCompleto());
		cloneEvent.setFechaHoraDesde(evento.getFechaHoraDesde());
		cloneEvent.setFechaHoraHasta(evento.getFechaHoraHasta());
		cloneEvent.setImportancia(evento.getImportancia());
		cloneEvent.setTitulo(evento.getTitulo());
		return cloneEvent;
	}
	
	public Tarea clonarTarea(Tarea tarea) {
		Tarea cloneTarea = new Tarea();
		cloneTarea.setCategoria(tarea.getCategoria());
		cloneTarea.setDescripcion(tarea.getDescripcion());
		cloneTarea.setEstado(tarea.getEstado());
		cloneTarea.setFecha(tarea.getFecha());
		cloneTarea.setImportancia(tarea.getImportancia());
		cloneTarea.setTitulo(tarea.getTitulo());
		return cloneTarea;
	}

	@Override
	public void updateEvento(LiquidacionWorkflow work, Date fecha) {
		liquidacionWorkflowDao.updateTarea(work);
		
		List<LiquidacionTareaUsuarios> liquidacionTareaUsuarios = liquidacionTareaUsuariosService.getByIdLiquidacionTarea(work.getId());
		for(LiquidacionTareaUsuarios liquidacionTarea : liquidacionTareaUsuarios) {
			Evento evento = eventoService.findById(liquidacionTarea.getIdEvento());
			evento.setFechaHoraDesde(fecha);
			evento.setFechaHoraHasta(fecha);
			eventoService.saveOrUpdate(evento);
			Tarea tarea = tareaService.findById(liquidacionTarea.getIdTarea());
			tarea.setFecha(fecha);
			tareaService.saveOrUpdate(tarea);
		}
	}

	@Override
	public LiquidacionWorkflow getByIdEvento(int idEvento) {
		return liquidacionWorkflowDao.getByIdEvento(idEvento);
	}
	
	public List<Usuario> getEquipo(String alias) {
		Usuario usuario =  usuarioService.getUserByAlias(alias);
		List<Usuario> usuariosEquipo = null;
		if(usuario.getEquipo() != null) {
			Integer idEquipo = usuario.getEquipo().getId();
			usuariosEquipo = usuarioService.getUsersByEquipo(idEquipo);
		}
		
		return usuariosEquipo;
	}


	@Override
	public Integer getLastId() {
		return liquidacionWorkflowDao.getLastId();
	}
}
