package com.newrol.manager.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

import com.newrol.dao.UsuarioDao;
import com.newrol.form.TableroEquipoForm;
import com.newrol.model.*;
import com.newrol.services.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.form.CategoriaForm;
import com.newrol.form.TareaForm;
import com.newrol.form.mapper.CategoriaMapper;
import com.newrol.form.mapper.TareaMapper;
import com.newrol.manager.TareaManager;

@Service("tareaManager")
public class TareaManagerImpl implements TareaManager{

	@Autowired
	ServiceTarea tareaService;

	@Autowired
	UsuarioDao usuarioDao;
	@Autowired
	private ServiceDocumento documentoService;

	@Autowired
	private TareasEmailService tareasEmailService;

	@Autowired
	private TareasConfiguracionService tareasConfiguracionService;

	@Autowired
	private ServiceEquipo serviceEquipo;

	
	protected ServiceTarea getService(){
		return tareaService;
	}

	protected TareaMapper getMapper(){
		return new TareaMapper();
	}

	@Override
	public TareaForm getById(int numero) {

		TareaForm form =
				getMapper().getForm(
						tareaService.findById(numero)
				);


		/*
		 * Usuarios asignados a la tarea.
		 */
		List<TareaUsuario> relaciones =
				tareaService.getUsuariosAsignadosTarea(
						numero
				);

		List<Integer> usuariosAsignados =
				new ArrayList<Integer>();

		for (TareaUsuario relacion : relaciones) {

			usuariosAsignados.add(
					relacion.getUsuarioId()
			);
		}

		form.setUsuariosAsignados(
				usuariosAsignados
		);


		/*
		 * Saber si la repetición de la serie
		 * sigue activa.
		 */
		if (form.getTareaOrigenId() != null) {

			/*
			 * Es una tarea creada automáticamente.
			 * Buscamos la tarea original.
			 */
			Tarea tareaBase =
					tareaService.findById(
							form.getTareaOrigenId()
					);

			if (tareaBase != null) {

				form.setRepeticionActiva(
						tareaBase.getRepiteMensual()
				);

			} else {

				form.setRepeticionActiva("N");
			}

		} else {

			/*
			 * Es la tarea original.
			 */
			form.setRepeticionActiva(
					form.getRepiteMensual()
			);
		}


		return form;
	}

	@Override
	public List<TareaForm> getAll() {
		List<Tarea> lista = tareaService.getAll();
		return getMapper().getFormList(lista);
	}

	@Override
	public List<CategoriaForm> getCategoriasConTareas(int idUser) {

		/*
		 * Traemos las categorías.
		 */
		List<Categoria> categorias =
				tareaService.getCategoriasConTareas(
						idUser
				);


		/*
		 * Traemos las tareas usando la misma lógica
		 * que ya funciona en el dashboard:
		 *
		 * - tarea_usuario
		 * - modelo viejo
		 * - tareas del equipo
		 */
		List<Tarea> tareas =
				tareaService.getCategoriasOrdenadasPorFecha(
						0,
						idUser
				);


		List<CategoriaForm> resultado =
				new ArrayList<CategoriaForm>();

		TareaMapper tareaMapper =
				new TareaMapper();


		for (Categoria categoria : categorias) {

			CategoriaForm categoriaForm =
					new CategoriaForm();

			categoriaForm.setId(
					categoria.getId()
			);

			categoriaForm.setNombre(
					categoria.getNombre()
			);

			categoriaForm.setDescripcion(
					categoria.getDescripcion()
			);


			List<Tarea> tareasCategoria =
					new ArrayList<Tarea>();


			for (Tarea tarea : tareas) {

				if (tarea.getCategoria() != null &&
						tarea.getCategoria().getId()
								== categoria.getId()) {

					tareasCategoria.add(
							tarea
					);
				}
			}


			categoriaForm.setTareas(
					tareaMapper.getFormList(
							tareasCategoria
					)
			);


			resultado.add(
					categoriaForm
			);
		}


		return resultado;
	}
	@Override
	public void saveOrUpdate(TareaForm portal) {

		/*
		 * 1. Determinar si es una tarea nueva.
		 */
		boolean esNueva =
				portal.getId() == 0;


		/*
		 * 2. Guardar los usuarios que tenía ANTES,
		 * solamente si estamos editando.
		 */
		List<Integer> usuariosAnteriores =
				new ArrayList<Integer>();

		if (!esNueva) {

			List<TareaUsuario> asignacionesAnteriores =
					tareaService.getUsuariosAsignadosTarea(
							portal.getId()
					);

			for (TareaUsuario asignacion :
					asignacionesAnteriores) {

				usuariosAnteriores.add(
						asignacion.getUsuarioId()
				);
			}
		}


		/*
		 * 3. Equipo del coordinador.
		 */
		Usuario usuario =
				usuarioDao.getUsuarioById(
						portal.getUsuarioId()
				);

		if (usuario != null &&
				usuario.getEquipo() != null &&
				"S".equals(usuario.getEsCoordinador())) {

			portal.setEquipoId(
					usuario.getEquipo().getId()
			);
		}
		/*
		 * Si NO es coordinador,
		 * la tarea se asigna al mismo usuario.
		 */
		if (usuario != null &&
				!"S".equals(usuario.getEsCoordinador()) &&
				(portal.getUsuariosAsignados() == null ||
						portal.getUsuariosAsignados().isEmpty())) {

			List<Integer> usuariosAsignados =
					new ArrayList<Integer>();

			usuariosAsignados.add(
					usuario.getId()
			);

			portal.setUsuariosAsignados(
					usuariosAsignados
			);
		}


		/*
		 * 4. Guardar la tarea.
		 */
		Tarea tarea =
				getMapper().getEntidad(portal);

		/*
		 * IdUsuario ahora representa al usuario
		 * que CREÓ la tarea.
		 *
		 * Las asignaciones siguen estando
		 * exclusivamente en tarea_usuario.
		 */
		if (esNueva) {

			tarea.setIdUsuario(
					portal.getUsuarioId()
			);
		}
		tareaService.saveOrUpdate(tarea);

		portal.setId(
				tarea.getId()
		);
		/*
		 * 5. Usuarios nuevos a los que después
		 * vamos a mandar email.
		 */
		List<Integer> usuariosNuevos =
				new ArrayList<Integer>();


		/*
		 * 6. Actualizar asignaciones.
		 */
		if (portal.getUsuariosAsignados() != null) {

			tareaService.eliminarUsuariosAsignadosTarea(
					tarea.getId()
			);

			for (Integer usuarioId :
					portal.getUsuariosAsignados()) {

				if (usuarioId == null) {
					continue;
				}


				TareaUsuario tareaUsuario =
						new TareaUsuario();

				tareaUsuario.setTareaId(
						tarea.getId()
				);

				tareaUsuario.setUsuarioId(
						usuarioId
				);

				tareaService.guardarTareaUsuario(
						tareaUsuario
				);


				/*
				 * Si antes no estaba asignado,
				 * entonces es un usuario nuevo.
				 */
				if (!usuariosAnteriores.contains(usuarioId)) {

					usuariosNuevos.add(
							usuarioId
					);
				}
			}
		}


		enviarEmailUsuariosNuevos(
				tarea,
				usuariosNuevos
		);
	}
	private void enviarEmailUsuariosNuevos(
			Tarea tarea,
			List<Integer> usuariosNuevos) {

		if (usuariosNuevos == null ||
				usuariosNuevos.isEmpty()) {

			return;
		}

		if (!tareasConfiguracionService
				.obtenerEmailHabilitado()) {

			return;
		}

		String asunto =
				tareasConfiguracionService
						.obtenerAsignacionSubject();


		for (Integer usuarioId : usuariosNuevos) {

			Usuario usuario =
					usuarioDao.getUsuarioById(
							usuarioId
					);

			if (usuario == null ||
					usuario.getEmail() == null ||
					usuario.getEmail().trim().equals("")) {

				continue;
			}


			String cuerpo =
					"Se te ha asignado una nueva tarea."
							+ "<br><br>"
							+ "<strong>Título:</strong> "
							+ tarea.getTitulo()
							+ "<br>"
							+ "<strong>Descripción:</strong> "
							+ (tarea.getDescripcion() != null
							? tarea.getDescripcion()
							: "")
							+ "<br>"
							+ "<strong>Fecha:</strong> "
							+ tarea.getFecha();


			tareasEmailService.enviarNotificacionAsync(

					usuario.getEmail(),
					asunto,
					cuerpo
			);
		}
	}
	@Override
	public String delete(int id) {

		// 1. Buscar avances de la tarea
		List<Avance> avances =
				tareaService.getAvancesPorTarea(
						Long.valueOf(id)
				);


		// 2. Procesar archivos de cada avance
		for (Avance avance : avances) {

			List<TareaAvanceArchivo> archivos =
					tareaService.getArchivosPorAvance(
							avance.getId()
					);


			// 2.1 Eliminar archivos físicos
			for (TareaAvanceArchivo archivo : archivos) {

				if (archivo.getArchivoRuta() != null &&
						!archivo.getArchivoRuta().equals("")) {

					try {

						Files.deleteIfExists(
								Paths.get(
										archivo.getArchivoRuta()
								)
						);

					} catch (IOException e) {

						e.printStackTrace();
					}
				}
			}


			// 2.2 Eliminar registros de tarea_avance_archivo
			tareaService.eliminarArchivosPorAvance(
					avance.getId()
			);


			// 2.3 Eliminar registros de documentos
			for (TareaAvanceArchivo archivo : archivos) {

				if (archivo.getDocumentoId() != null) {

					Documento documento =
							documentoService.findById(
									archivo.getDocumentoId()
							);

					if (documento != null) {

						documentoService.delete(
								documento
						);
					}
				}
			}
		}


		// 3. Eliminar avances
		tareaService.eliminarAvancesPorTarea(
				Long.valueOf(id)
		);


		// 4. Eliminar asignaciones
		tareaService.eliminarUsuariosAsignadosTarea(
				id
		);


		// 5. Eliminar tarea
		Tarea tarea = new Tarea();
		tarea.setId(id);

		return tareaService.delete(
				tarea
		);
	}
	@Override
	public List<TareaForm> getCategoriasOrdenadasPorFecha(
			int cantidad,
			int idUser) {

		List<Tarea> lista =
				tareaService.getCategoriasOrdenadasPorFecha(
						cantidad,
						idUser
				);

		List<TareaForm> forms =
				getMapper().getFormList(lista);


		for (TareaForm tarea : forms) {

			List<TareaUsuario> asignaciones =
					tareaService.getUsuariosAsignadosTarea(
							tarea.getId()
					);

			String nombresAsignados = "";

			for (TareaUsuario asignacion : asignaciones) {

				/*
				 * Si está asignada al mismo usuario
				 * que está viendo sus tareas,
				 * no mostramos "Asignada a: ..."
				 */
				if (asignacion.getUsuarioId() == idUser) {
					continue;
				}


				Usuario usuarioAsignado =
						usuarioDao.getUsuarioById(
								asignacion.getUsuarioId()
						);

				if (usuarioAsignado != null) {

					if (!nombresAsignados.equals("")) {
						nombresAsignados += ", ";
					}

					nombresAsignados +=
							usuarioAsignado.getNombre();
				}
			}
			tarea.setUsuariosAsignadosNombres(
					nombresAsignados
			);
			List<Avance> avances =
					tareaService.getAvancesPorTarea(
							Long.valueOf(tarea.getId())
					);

			tarea.setTieneAvances(
					avances != null &&
							!avances.isEmpty()
			);
			List<TareaArchivo> archivosTarea =
					tareaService.getArchivosPorTarea(
							tarea.getId()
					);

			tarea.setTieneArchivos(
					archivosTarea != null &&
							!archivosTarea.isEmpty()
			);
		}


		return forms;
	}

	@Override
	public void generarTareasMesSiguiente() {

		/*
		 * 1. Calculamos cuál es el próximo mes.
		 */
		Calendar proximoMes = Calendar.getInstance();

		proximoMes.add(
				Calendar.MONTH,
				1);

		int anioProximoMes =
				proximoMes.get(Calendar.YEAR);

		int mesProximo =
				proximoMes.get(Calendar.MONTH);


		/*
		 * 2. Primer día del próximo mes.
		 */
		Calendar fechaDesde =
				Calendar.getInstance();

		fechaDesde.clear();

		fechaDesde.set(
				anioProximoMes,
				mesProximo,
				1,
				0,
				0,
				0
		);


		/*
		 * 3. Último instante del próximo mes.
		 */
		Calendar fechaHasta =
				Calendar.getInstance();

		fechaHasta.clear();

		fechaHasta.set(
				anioProximoMes,
				mesProximo,
				1,
				0,
				0,
				0
		);

		fechaHasta.add(
				Calendar.MONTH,
				1
		);

		fechaHasta.add(
				Calendar.MILLISECOND,
				-1
		);


		/*
		 * 4. Buscar las tareas base recurrentes.
		 */
		List<Tarea> tareasRecurrentes =
				tareaService.getTareasRecurrentes();


		for (Tarea tareaBase : tareasRecurrentes) {

			if (tareaBase.getFecha() == null) {
				continue;
			}


			/*
			 * Si la tarea base empieza recién el próximo
			 * mes o más adelante, todavía no hay que
			 * generar una copia.
			 */
			if (!tareaBase.getFecha().before(
					fechaDesde.getTime()
			)) {
				continue;
			}


			/*
			 * 5. Verificamos que esta tarea no haya
			 * generado ya la ocurrencia del próximo mes.
			 */
			boolean yaExiste =
					tareaService.existeTareaGeneradaEnPeriodo(
							tareaBase.getId(),
							fechaDesde.getTime(),
							fechaHasta.getTime()
					);

			if (yaExiste) {
				continue;
			}


			/*
			 * 6. Tomamos el día original.
			 */
			Calendar fechaOriginal =
					Calendar.getInstance();

			fechaOriginal.setTime(
					tareaBase.getFecha()
			);

			int diaOriginal =
					fechaOriginal.get(
							Calendar.DAY_OF_MONTH
					);


			/*
			 * 7. Armamos la fecha del próximo mes.
			 */
			Calendar fechaNueva =
					Calendar.getInstance();

			fechaNueva.clear();

			fechaNueva.set(
					anioProximoMes,
					mesProximo,
					1,
					0,
					0,
					0
			);


			/*
			 * Por ejemplo:
			 *
			 * 31/01 -> 28/02
			 * 31/03 -> 30/04
			 */
			int ultimoDiaMes =
					fechaNueva.getActualMaximum(
							Calendar.DAY_OF_MONTH
					);

			int diaNuevaTarea =
					Math.min(
							diaOriginal,
							ultimoDiaMes
					);

			fechaNueva.set(
					Calendar.DAY_OF_MONTH,
					diaNuevaTarea
			);


			/*
			 * 8. Crear la nueva tarea.
			 */
			Tarea nuevaTarea =
					new Tarea();

			nuevaTarea.setTitulo(
					tareaBase.getTitulo()
			);

			nuevaTarea.setDescripcion(
					tareaBase.getDescripcion()
			);

			nuevaTarea.setCategoria(
					tareaBase.getCategoria()
			);

			nuevaTarea.setImportancia(
					tareaBase.getImportancia()
			);

			nuevaTarea.setEquipo(
					tareaBase.getEquipo()
			);

			nuevaTarea.setFecha(
					fechaNueva.getTime()
			);

			/*
			 * Toda nueva ocurrencia empieza abierta.
			 */
			nuevaTarea.setEstado("A");

			nuevaTarea.setObservacion(tareaBase.getObservacion());
			nuevaTarea.setIdUsuario(tareaBase.getIdUsuario());


			/*
			 * La copia NO genera otras tareas.
			 * La generadora siempre es la tarea base.
			 */
			nuevaTarea.setRepiteMensual("N");

			nuevaTarea.setTareaOrigenId(
					tareaBase.getId()
			);


			/*
			 * IMPORTANTE:
			 * No usamos más idUsuario para asignaciones.
			 */
			tareaService.save(
					nuevaTarea
			);


			/*
			 * 9. Copiar los usuarios asignados.
			 */
			List<TareaUsuario> usuariosAsignados =
					tareaService.getUsuariosAsignadosTarea(
							tareaBase.getId()
					);


			for (TareaUsuario asignacion :
					usuariosAsignados) {

				TareaUsuario nuevaAsignacion =
						new TareaUsuario();

				nuevaAsignacion.setTareaId(
						nuevaTarea.getId()
				);

				nuevaAsignacion.setUsuarioId(
						asignacion.getUsuarioId()
				);

				tareaService.guardarTareaUsuario(
						nuevaAsignacion
				);
			}
		}
	}
	@Override
	public void actualizarRepeticion(
			Integer tareaId,
			String repiteMensual) {

		Tarea tarea =
				tareaService.findById(
						tareaId
				);

		if (tarea == null) {
			return;
		}


		Integer idTareaBase;

		if (tarea.getTareaOrigenId() != null) {

			idTareaBase =
					tarea.getTareaOrigenId();

		} else {

			idTareaBase =
					tarea.getId();
		}


		Tarea tareaBase =
				tareaService.findById(
						idTareaBase
				);

		if (tareaBase == null) {
			return;
		}


		tareaBase.setRepiteMensual(
				repiteMensual
		);

		tareaService.saveOrUpdate(
				tareaBase
		);
	}
	@Override
	public List<TableroEquipoForm> getTableroDirector(
			Integer mes,
			Integer anio) {

		/*
		 * Si no viene mes/año,
		 * usamos el actual.
		 */
		Calendar hoy =
				Calendar.getInstance();

		int mesConsulta =
				mes != null
						? mes
						: hoy.get(Calendar.MONTH) + 1;

		int anioConsulta =
				anio != null
						? anio
						: hoy.get(Calendar.YEAR);


		/*
		 * Período seleccionado.
		 */
		Calendar inicioMes =
				getInicioMes(
						mesConsulta,
						anioConsulta
				);

		Calendar inicioMesSiguiente =
				getInicioMesSiguiente(
						inicioMes
				);


		/*
		 * Todos los equipos.
		 */
		List<Equipo> equipos =
				serviceEquipo.getAll();


		/*
		 * Solamente las tareas del
		 * mes/año seleccionado.
		 */
		List<Tarea> tareas =
				tareaService.getTareasPorPeriodo(
						inicioMes.getTime(),
						inicioMesSiguiente.getTime()
				);


		/*
		 * IDs de las tareas del período.
		 */
		List<Long> tareaIds =
				new ArrayList<Long>();

		for (Tarea tarea : tareas) {

			tareaIds.add(
					Long.valueOf(
							tarea.getId()
					)
			);
		}


		/*
		 * Una sola consulta para saber
		 * qué tareas tienen avances.
		 */
		List<Long> listaTareasConAvances =
				tareaService.getTareaIdsConAvances(
						tareaIds
				);


		Set<Long> tareasConAvances =
				new HashSet<Long>(
						listaTareasConAvances
				);


		/*
		 * Armamos el resultado
		 * equipo por equipo.
		 */
		List<TableroEquipoForm> resultado =
				new ArrayList<TableroEquipoForm>();


		for (Equipo equipo : equipos) {

			TableroEquipoForm form =
					armarTableroEquipo(
							equipo,
							tareas,
							tareasConAvances
					);
			form.setEstrellas(
					calcularEstrellas(
							form.getTotalTareas(),
							form.getTareasCompletadas(),
							form.getVencidasHistoricas(),
							form.getPersonas()
					)
			);

			resultado.add(
					form
			);
		}


		return resultado;
	}
	private Calendar getInicioMes(
			int mes,
			int anio) {

		Calendar inicioMes =
				Calendar.getInstance();

		inicioMes.clear();

		inicioMes.set(
				anio,
				mes - 1,
				1,
				0,
				0,
				0
		);

		inicioMes.set(
				Calendar.MILLISECOND,
				0
		);


		return inicioMes;
	}
	private Calendar getInicioMesActual() {

		Calendar inicioMes =
				Calendar.getInstance();

		inicioMes.set(Calendar.DAY_OF_MONTH,
				1
		);

		inicioMes.set(Calendar.HOUR_OF_DAY, 0);

		inicioMes.set(Calendar.MINUTE,0);

		inicioMes.set(
				Calendar.SECOND,
				0
		);

		inicioMes.set(
				Calendar.MILLISECOND,
				0
		);


		return inicioMes;
	}
	private Calendar getInicioMesSiguiente(
			Calendar inicioMes) {

		Calendar inicioMesSiguiente =
				(Calendar) inicioMes.clone();

		inicioMesSiguiente.add(
				Calendar.MONTH,
				1
		);


		return inicioMesSiguiente;
	}
	private TableroEquipoForm armarTableroEquipo(
			Equipo equipo,
			List<Tarea> tareas,
			Set<Long> tareasConAvances) {

		TableroEquipoForm form =
				new TableroEquipoForm();

		form.setEquipoId(
				equipo.getId()
		);

		form.setNombre(
				equipo.getNombre()
		);


		/*
		 * Personas del equipo.
		 */
		List<Usuario> usuarios =
				usuarioDao.getUsersByEquipo(
						equipo.getId()
				);

		form.setPersonas(
				usuarios != null
						? usuarios.size()
						: 0
		);


		cargarEstadisticasTareas(
				form,
				equipo,
				tareas,
				tareasConAvances
		);


		return form;
	}
	private void cargarEstadisticasTareas(
			TableroEquipoForm form,
			Equipo equipo,
			List<Tarea> tareas,
			Set<Long> tareasConAvances) {

		int totalTareas = 0;
		int tareasCompletadas = 0;
		int abiertas = 0;
		int vencidas = 0;
		int porVencer = 0;
		int sinAvance = 0;
		int vencidasHistoricas = 0;


		/*
		 * Hoy a las 00:00.
		 */
		Calendar hoy =
				Calendar.getInstance();

		hoy.set(
				Calendar.HOUR_OF_DAY,
				0
		);

		hoy.set(
				Calendar.MINUTE,
				0
		);

		hoy.set(
				Calendar.SECOND,
				0
		);

		hoy.set(
				Calendar.MILLISECOND,
				0
		);


		/*
		 * Días configurados para
		 * próximo vencimiento.
		 */
		int diasAntes =
				tareasConfiguracionService
						.obtenerVencimientoDiasAntes();


		/*
		 * Fecha exacta considerada
		 * "por vencer".
		 */
		Calendar fechaPorVencer =
				(Calendar) hoy.clone();

		fechaPorVencer.add(
				Calendar.DAY_OF_MONTH,
				diasAntes
		);


		Calendar fechaPorVencerHasta =
				(Calendar) fechaPorVencer.clone();

		fechaPorVencerHasta.add(
				Calendar.DAY_OF_MONTH,
				1
		);


		for (Tarea tarea : tareas) {

			/*
			 * Solamente tareas
			 * del equipo actual.
			 */
			if (tarea.getEquipo() == null ||
					tarea.getEquipo().getId() != equipo.getId()) {

				continue;
			}


			/*
			 * Total.
			 */
			if ("A".equals(tarea.getEstado()) ||
					"C".equals(tarea.getEstado())) {

				totalTareas++;
			}


			/*
			 * Completadas.
			 */
			if ("C".equals(tarea.getEstado())) {

				tareasCompletadas++;
			}


			/*
			 * Abiertas.
			 */
			if ("A".equals(tarea.getEstado())) {

				abiertas++;
			}


			/*
			 * Vencidas.
			 */
			if ("A".equals(tarea.getEstado()) &&
					tarea.getFecha() != null &&
					tarea.getFecha().before(
							hoy.getTime()
					)) {

				vencidas++;
			}

			if (("A".equals(tarea.getEstado()) ||
					"C".equals(tarea.getEstado()))
					&& tarea.isVencida() == 1) {

				vencidasHistoricas++;
			}
			/*
			 * Por vencer.
			 */
			if ("A".equals(tarea.getEstado()) &&
					tarea.getFecha() != null &&
					!tarea.getFecha().before(
							fechaPorVencer.getTime()
					) &&
					tarea.getFecha().before(
							fechaPorVencerHasta.getTime()
					)) {

				porVencer++;
			}


			/*
			 * Sin avance:
			 *
			 * está abierta
			 * y no existe ningún avance
			 * asociado a esa tarea.
			 */
			if ("A".equals(tarea.getEstado()) &&
					!tareasConAvances.contains(
							Long.valueOf(
									tarea.getId()
							)
					)) {

				sinAvance++;
			}
		}


		form.setTotalTareas(
				totalTareas
		);

		form.setTareasCompletadas(
				tareasCompletadas
		);

		form.setAbiertas(
				abiertas
		);

		form.setVencidas(
				vencidas
		);

		form.setPorVencer(
				porVencer
		);

		form.setSinAvance(
				sinAvance
		);
		form.setVencidasHistoricas(
				vencidasHistoricas
		);

		form.setPorcentaje(
				calcularPorcentaje(
						tareasCompletadas,
						totalTareas
				)
		);
	}
	private int calcularPorcentaje(
			int tareasCompletadas,
			int totalTareas) {

		if (totalTareas == 0) {
			return 0;
		}


		return Math.round(
				(tareasCompletadas * 100f)
						/ totalTareas
		);
	}
	@Override
	public List<TareaForm> getTareasEquipoPorPeriodo(
			Integer equipoId,
			Integer mes,
			Integer anio) {

		/*
		 * Primer día del mes seleccionado.
		 */
		Calendar inicioMes =
				Calendar.getInstance();

		inicioMes.clear();

		inicioMes.set(
				anio,
				mes - 1,
				1,
				0,
				0,
				0
		);


		/*
		 * Primer día del mes siguiente.
		 */
		Calendar inicioMesSiguiente =
				(Calendar) inicioMes.clone();

		inicioMesSiguiente.add(
				Calendar.MONTH,
				1
		);


		/*
		 * Buscamos las tareas del período.
		 */
		List<Tarea> tareasPeriodo =
				tareaService.getTareasPorPeriodo(
						inicioMes.getTime(),
						inicioMesSiguiente.getTime()
				);


		/*
		 * Dejamos solamente las tareas
		 * pertenecientes al equipo seleccionado.
		 */
		List<Tarea> tareasEquipo =
				new ArrayList<Tarea>();


		for (Tarea tarea : tareasPeriodo) {

			if (tarea.getEquipo() == null) {
				continue;
			}

			if (tarea.getEquipo().getId()
					!= equipoId.intValue()) {

				continue;
			}


			/*
			 * Mismos estados utilizados para
			 * Total de tareas del tablero.
			 */
			if ("A".equals(tarea.getEstado()) ||
					"C".equals(tarea.getEstado())) {

				tareasEquipo.add(
						tarea
				);
			}
		}


		/*
		 * Convertimos entidades a TareaForm.
		 */
		return getMapper().getFormList(
				tareasEquipo
		);
	}
	private int calcularEstrellas(
			int totalTareas,
			int completadas,
			int vencidasHistoricas,
			int personas) {

		/*
		 * Si no hay tareas,
		 * no evaluamos al equipo.
		 */
		if (totalTareas <= 0) {
			return 0;
		}


		/*
		 * =====================================
		 * 1. CUMPLIMIENTO
		 * =====================================
		 *
		 * Qué porcentaje de tareas
		 * fueron completadas.
		 *
		 * Ejemplo:
		 * 2 completadas de 4
		 *
		 * 2 / 4 = 0.50
		 *
		 * 50%
		 */
		double cumplimiento =
				(double) completadas /
						(double) totalTareas;

		if (cumplimiento > 1.0) {
			cumplimiento = 1.0;
		}


		/*
		 * =====================================
		 * 2. VENCIMIENTOS HISTORICOS
		 * =====================================
		 *
		 * Si ninguna tarea estuvo vencida:
		 * 100%
		 *
		 * Si todas estuvieron vencidas:
		 * 0%
		 */
		double cumplimientoVencimientos =
				1.0 -
						(
								(double) vencidasHistoricas /
										(double) totalTareas
						);

		if (cumplimientoVencimientos < 0.0) {
			cumplimientoVencimientos = 0.0;
		}


		/*
		 * =====================================
		 * 3. CAPACIDAD DEL EQUIPO
		 * =====================================
		 *
		 * Consideramos que una persona
		 * puede manejar 5 tareas.
		 *
		 * Primero vemos si el equipo
		 * tiene capacidad suficiente.
		 */
		int tareasPorPersona = 5;

		double capacidadSuficiente = 0.0;

		if (personas > 0) {

			int capacidadDisponible =
					personas * tareasPorPersona;

			capacidadSuficiente =
					(double) capacidadDisponible /
							(double) totalTareas;

			/*
			 * Si sobra capacidad,
			 * lo dejamos como máximo en 100%.
			 */
			if (capacidadSuficiente > 1.0) {
				capacidadSuficiente = 1.0;
			}
		}


		/*
		 * =====================================
		 * APROVECHAMIENTO DE LA CAPACIDAD
		 * =====================================
		 *
		 * No alcanza con tener gente suficiente.
		 *
		 * También miramos cuánto lograron
		 * completar.
		 *
		 * Ejemplo:
		 *
		 * capacidad suficiente = 100%
		 * completadas = 50%
		 *
		 * capacidad final = 50%
		 */
		double capacidad =
				capacidadSuficiente * cumplimiento;


		/*
		 * =====================================
		 * 4. PUNTAJE FINAL
		 * =====================================
		 *
		 * Tareas completadas: 70%
		 * Vencimientos:       20%
		 * Capacidad:          10%
		 *
		 * TOTAL:             100%
		 */
		double puntaje =
				(cumplimiento * 0.70)
						+
						(cumplimientoVencimientos * 0.20)
						+
						(capacidad * 0.10);


		/*
		 * =====================================
		 * 5. ESTRELLAS
		 * =====================================
		 */
		if (puntaje >= 0.90) {
			return 5;
		}

		if (puntaje >= 0.75) {
			return 4;
		}

		if (puntaje >= 0.60) {
			return 3;
		}

		if (puntaje >= 0.40) {
			return 2;
		}

		return 1;
	}
}