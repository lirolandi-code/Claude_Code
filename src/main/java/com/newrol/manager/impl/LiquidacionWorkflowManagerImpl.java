package com.newrol.manager.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.form.DataView;
import com.newrol.form.EventoForm;
import com.newrol.form.LiquidacionTareaDatosUsuarioForm;
import com.newrol.form.LiquidacionTipoForm;
import com.newrol.form.LiquidacionWorkflowForm;
import com.newrol.form.TareaForm;
import com.newrol.form.mapper.EventoMapper;
import com.newrol.form.mapper.LiquidacionTipoMapper;
import com.newrol.form.mapper.LiquidacionWorkflowMapper;
import com.newrol.form.mapper.TareaMapper;
import com.newrol.manager.LiquidacionWorkflowManager;
import com.newrol.model.Categoria;
import com.newrol.model.Evento;
import com.newrol.model.LiquidacionEstados;
import com.newrol.model.LiquidacionTareaUsuarios;
import com.newrol.model.LiquidacionTareas;
import com.newrol.model.LiquidacionTipos;
import com.newrol.model.LiquidacionWorkflow;
import com.newrol.model.Tarea;
import com.newrol.model.Usuario;
import com.newrol.services.ServiceEvento;
import com.newrol.services.ServiceLiquidacionEstados;
import com.newrol.services.ServiceLiquidacionTareaUsuarios;
import com.newrol.services.ServiceLiquidacionWorkflow;
import com.newrol.services.ServiceTarea;
import com.newrol.services.ServiceUsuario;


@Service("liquidacionWorkflowManager")
public class LiquidacionWorkflowManagerImpl implements LiquidacionWorkflowManager {

	@Autowired
	ServiceLiquidacionWorkflow liquidacionWorkflowService;
	
	@Autowired
	ServiceEvento eventoService;
	
	@Autowired
	ServiceTarea tareaService;
	
	@Autowired
	ServiceUsuario usuarioService;
	
	@Autowired
	ServiceLiquidacionEstados liquidacionEstadoService;
	
	@Autowired
	ServiceLiquidacionTareaUsuarios liquidacionTareaUsuariosService;


	protected LiquidacionWorkflowMapper getMapper() {
		return new LiquidacionWorkflowMapper();
	}
	
	protected LiquidacionTipoMapper getMapperTipo() {
		return new LiquidacionTipoMapper();
	}
	
	protected EventoMapper getMapperEvento() {
		return new EventoMapper();
	}
	
	protected TareaMapper getMapperTarea() {
		return new TareaMapper();
	}
	
	@Override
	public LiquidacionWorkflow getById(Integer id) {
		return liquidacionWorkflowService.getById(id);
	}

	@Override
	public DataView getAll(String codLiquidacion) {
		List<LiquidacionWorkflow> workflow = liquidacionWorkflowService.getAll(codLiquidacion);
		List<LiquidacionWorkflowForm> workflowForm = getMapper().getFormList(workflow);
		for(LiquidacionWorkflowForm work : workflowForm) {
			List<LiquidacionTareaUsuarios> liquidacionTareaUsuarios = liquidacionTareaUsuariosService.getByIdLiquidacionTarea(work.getId());
			if(liquidacionTareaUsuarios != null) {
				for(LiquidacionTareaUsuarios liquidacionTarea : liquidacionTareaUsuarios) {
					Usuario user = usuarioService.findById(liquidacionTarea.getIdUsuario());
					if(user.getAlias().equalsIgnoreCase(work.getUsuario())) {
						Integer idEvento = liquidacionTarea.getIdEvento();
						Date fechaEvento = eventoService.getFechaById(idEvento);
						work.setFechaEvento(fechaEvento);
					}
				}
			}
		}
		DataView respuesta = new DataView();
		respuesta.getResponse().put("workflow", workflowForm);
		
		return respuesta;
	}


	@Override
	public List<LiquidacionTipoForm> getTipos(String tipo) {
		List<LiquidacionTipos> tipos = liquidacionWorkflowService.getTipos(tipo);
		return getMapperTipo().getFormList(tipos);
	}

	@Override
	public void insert(String codLiquidacion, Integer tipo, String usuario) {
		List<LiquidacionTareas> tareas = liquidacionWorkflowService.getTareasPorTipo(tipo);
		for(LiquidacionTareas tarea : tareas) {
			LiquidacionWorkflow workNew = getMapper().getEntidadNew(tarea, codLiquidacion, usuario);
			liquidacionWorkflowService.insert(workNew);
		}
		LiquidacionEstados liquidacionEstado = liquidacionEstadoService.getByCodigo(codLiquidacion);
		if(liquidacionEstado != null) {
			liquidacionEstado.setPorcAvance(0);
			liquidacionEstadoService.saveOrUpdate(liquidacionEstado);
		} else {
			LiquidacionEstados liquidacionEstadoNew = new LiquidacionEstados();
			liquidacionEstadoNew.setCodigo(codLiquidacion);
			liquidacionEstadoNew.setPorcAvance(0);
			liquidacionEstadoService.saveOrUpdate(liquidacionEstadoNew);
		}
	}

	@Override
	public void updateTarea(LiquidacionWorkflowForm work) {
		liquidacionWorkflowService.updateTarea(getMapper().getEntidad(work));
		LiquidacionEstados liquidacionEstado = liquidacionEstadoService.getByCodigo(work.getCodigo());
		if(work.getEstado() == null) {
			liquidacionEstado.setPorcAvance(liquidacionEstado.getPorcAvance() - work.getLiquidacionTarea().getPorcIncidencia());
		} else {
			liquidacionEstado.setPorcAvance(liquidacionEstado.getPorcAvance() + work.getLiquidacionTarea().getPorcIncidencia());
		}
		liquidacionEstadoService.saveOrUpdate(liquidacionEstado);
	}

	@Override
	public void delete(String codLiquidacion) {
		liquidacionWorkflowService.delete(codLiquidacion);
		LiquidacionEstados liquidacionEstado = liquidacionEstadoService.getByCodigo(codLiquidacion);
		liquidacionEstado.setPorcAvance(0);
		liquidacionEstadoService.saveOrUpdate(liquidacionEstado);
	}

	@Override
	public void insertEvento(LiquidacionWorkflowForm work, EventoForm evento, TareaForm tarea) {
		liquidacionWorkflowService.insertEvento(getMapper().getEntidad(work), getMapperEvento().getEntidad(evento), getMapperTarea().getEntidad(tarea));
	}

	@Override
	public void updateEvento(LiquidacionWorkflowForm work, Date fecha) {
		liquidacionWorkflowService.updateEvento(getMapper().getEntidad(work), fecha);
	}
	
	@Override
	public DataView getEquipo(LiquidacionWorkflowForm work) {
		List<LiquidacionTareaUsuarios> liquidacionTareaUsuarios = liquidacionTareaUsuariosService.getByIdLiquidacionTarea(work.getId());
		Usuario user = usuarioService.findById(liquidacionTareaUsuarios.get(0).getIdUsuario());
		List<Usuario> equipoCompleto = usuarioService.getUsersByEquipo(user.getEquipo().getId());
		
		List<LiquidacionTareaDatosUsuarioForm> liquidacionTareaUsuariosCompleto = new ArrayList();
		for(Usuario usuario : equipoCompleto) {
			Boolean existeEnEquipo = false;
			for(LiquidacionTareaUsuarios liquidacionTareaUsuario : liquidacionTareaUsuarios) {
				LiquidacionTareaDatosUsuarioForm tareaUsuario = new LiquidacionTareaDatosUsuarioForm();
				
				if(usuario.getId() == liquidacionTareaUsuario.getIdUsuario()) {	
					tareaUsuario.setId(liquidacionTareaUsuario.getId());
					tareaUsuario.setAliasUsuario(usuario.getAlias());
					tareaUsuario.setNombreUsuario(usuario.getNombre());
					tareaUsuario.setIdUsuario(usuario.getId());
					tareaUsuario.setIdEquipoUsuario(usuario.getEquipo().getId());
					EventoForm evento = getMapperEvento().getForm(eventoService.findById(liquidacionTareaUsuario.getIdEvento()));
					tareaUsuario.setEvento(evento);
					TareaForm tarea = getMapperTarea().getForm(tareaService.findById(liquidacionTareaUsuario.getIdTarea()));
					tareaUsuario.setTarea(tarea);
					tareaUsuario.setIdLiquidacionWorkflow(liquidacionTareaUsuario.getIdLiquidacionWorkflow());
					tareaUsuario.setChecked("T");
					
					liquidacionTareaUsuariosCompleto.add(tareaUsuario);
					existeEnEquipo = true;
				}
			}
			if(!existeEnEquipo) {
				LiquidacionTareaDatosUsuarioForm tareaUsuario = new LiquidacionTareaDatosUsuarioForm();
				tareaUsuario.setIdLiquidacionWorkflow(work.getId());
				tareaUsuario.setAliasUsuario(usuario.getAlias());
				tareaUsuario.setNombreUsuario(usuario.getNombre());
				tareaUsuario.setIdUsuario(usuario.getId());
				tareaUsuario.setIdEquipoUsuario(usuario.getEquipo().getId());
				tareaUsuario.setChecked("F");
				liquidacionTareaUsuariosCompleto.add(tareaUsuario);
			}
		}
		
		DataView respuesta = new DataView();
		respuesta.getResponse().put("equipo", liquidacionTareaUsuariosCompleto);
		
		return respuesta; 
		
	}

	@Override
	public void confirmarEquipo(List<LiquidacionTareaDatosUsuarioForm> usuarios) {
		Integer idLiquidacionWorkflow = usuarios.get(0).getIdLiquidacionWorkflow();
		List<LiquidacionTareaUsuarios> liquidacionTareaUsuariosExistentes = liquidacionTareaUsuariosService.getByIdLiquidacionTarea(idLiquidacionWorkflow);
		
		for(LiquidacionTareaDatosUsuarioForm usuario : usuarios) {
			Boolean existeEnEquipo = false;
			for(LiquidacionTareaUsuarios liquidacionTareaUsuario : liquidacionTareaUsuariosExistentes) {
				if(usuario.getId() == liquidacionTareaUsuario.getId()) {
					existeEnEquipo = true;
					break;
				}
			}
			
			if(existeEnEquipo) {
				if(usuario.getChecked().equals("F")) {
					liquidacionTareaUsuariosService.delete(convertLiquidacionTareaDatosUsuarioFormEnLiquidacionTareaUsuarios(usuario));
					Evento evento = eventoService.findById(usuario.getEvento().getId());
					eventoService.delete(evento);
					Tarea tarea = tareaService.findById(usuario.getTarea().getId());
					tareaService.delete(tarea);
				}
			} else {
				if(usuario.getChecked().equals("T")) {
					Evento evento = clonarEvento(usuario.getEvento());
					evento.setUsuario(usuarioService.findById(usuario.getIdUsuario()));
					eventoService.saveOrUpdate(evento);
					Evento eventoNew = eventoService.findById(liquidacionWorkflowService.getLastId());
					
					Tarea tarea = clonarTarea(usuario.getTarea());
					tareaService.saveOrUpdate(tarea);
					Tarea tareaNew = tareaService.findById(liquidacionWorkflowService.getLastId());
					
					usuario.setEvento(getMapperEvento().getForm(eventoNew));
					usuario.setTarea(getMapperTarea().getForm(tareaNew));
					
					liquidacionTareaUsuariosService.save(convertLiquidacionTareaDatosUsuarioFormEnLiquidacionTareaUsuarios(usuario));
				}
			}
		}
	}
	
	private LiquidacionTareaUsuarios convertLiquidacionTareaDatosUsuarioFormEnLiquidacionTareaUsuarios(LiquidacionTareaDatosUsuarioForm usuario) {
		LiquidacionTareaUsuarios liquidacionTareaUsuario = new LiquidacionTareaUsuarios();
		liquidacionTareaUsuario.setId(usuario.getId());
		liquidacionTareaUsuario.setIdEvento(usuario.getEvento().getId());
		liquidacionTareaUsuario.setIdLiquidacionWorkflow(usuario.getIdLiquidacionWorkflow());
		liquidacionTareaUsuario.setIdTarea(usuario.getTarea().getId());
		liquidacionTareaUsuario.setIdUsuario(usuario.getIdUsuario());
		return liquidacionTareaUsuario;
	}
	
	private Evento clonarEvento(EventoForm evento) {
		Evento cloneEvent = new Evento();
		cloneEvent.setDescripcion(evento.getDescripcion());
		cloneEvent.setDiaCompleto(evento.getDiaCompleto());
		cloneEvent.setFechaHoraDesde(evento.getFechaHoraDesde());
		cloneEvent.setFechaHoraHasta(evento.getFechaHoraHasta());
		cloneEvent.setImportancia(evento.getImportancia());
		cloneEvent.setTitulo(evento.getTitulo());
		return cloneEvent;
	}
	
	private Tarea clonarTarea(TareaForm tarea) {
		Tarea cloneTarea = new Tarea();
		Categoria categoria= new Categoria();
		categoria.setId(tarea.getCategoriaId());
		cloneTarea.setCategoria(categoria);
		cloneTarea.setDescripcion(tarea.getDescripcion());
		cloneTarea.setEstado(tarea.getEstado());
		cloneTarea.setFecha(tarea.getFecha());
		cloneTarea.setImportancia(tarea.getImportancia());
		cloneTarea.setTitulo(tarea.getTitulo());
		cloneTarea.setIdUsuario(tarea.getUsuarioId());
		return cloneTarea;
	}

	@Override
	public Integer getCantidadUsuariosEquipo(LiquidacionWorkflowForm work) {
		List<LiquidacionTareaUsuarios> liquidacionTareaUsuarios = liquidacionTareaUsuariosService.getByIdLiquidacionTarea(work.getId());
		return liquidacionTareaUsuarios.size();
	}
}