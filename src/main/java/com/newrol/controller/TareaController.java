package com.newrol.controller;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.newrol.dao.UsuarioDao;
import com.newrol.form.*;
import com.newrol.manager.VariablesManager;
import com.newrol.model.*;
import com.newrol.services.ArchivoService;
import com.newrol.services.ServiceDocumento;
import com.newrol.services.ServiceTarea;
import com.newrol.utils.ArchivoGuardado;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import com.newrol.manager.PortalManager;
import com.newrol.manager.TareaManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

/**
 * NovedadesController
 * 
 * Author:Belasoft
 * 
 * Esta clase manejara las operaciones Tareas.
 */
@Controller
public class TareaController extends GeneralOperationsController{
	
	@Autowired
	private TareaManager tareaManager;
	@Autowired
	private ServiceTarea tareaService;
	@Autowired
	private VariablesManager variablesManager;
	@Autowired
	private ServiceDocumento documentoService;

	@Autowired
	private UsuarioDao usuarioDao;

	@Autowired
	private ArchivoService archivoService;

	@RequestMapping(value = "tareas", method = RequestMethod.GET)
	public @ResponseBody List<TareaForm> getTareas(HttpServletRequest request) {

		List<TareaForm> tareas = tareaManager.getAll();
		return tareas;

	}
	@RequestMapping(value = "tareas/categorias/{idUser}", method = RequestMethod.GET)
	public @ResponseBody List<CategoriaForm> getTareasPorCategorias(HttpServletRequest request,@PathVariable("idUser") Integer idUser) {

		List<CategoriaForm> tareasPorCategoria = tareaManager.getCategoriasConTareas(idUser);
		return tareasPorCategoria;

	}
	@RequestMapping(value = "tareas/{id}", method = RequestMethod.GET)
	public @ResponseBody TareaForm getTarea(HttpServletRequest request, @PathVariable("id") String id) {

		TareaForm tarea = tareaManager.getById(Integer.parseInt(id));
		return tarea;

	}

	@RequestMapping(value = "tareas/paneles/{idUser}", method = RequestMethod.GET)
	public @ResponseBody List<TareaForm> getTareaParaPaneles(HttpServletRequest request, @PathVariable("idUser") Integer idUser) {

		List<TareaForm> tareas = tareaManager.getCategoriasOrdenadasPorFecha(5, idUser);
		return tareas;

	}
	@RequestMapping(value = "tareas", method = RequestMethod.POST)
	public @ResponseBody TareaForm save(
			@RequestBody TareaForm tarea,
			HttpServletRequest request) {

		tareaManager.saveOrUpdate(tarea);

		return tarea;
	}

	@RequestMapping(
			value = "tareas/estado",
			method = RequestMethod.PUT
	)
	@ResponseBody
	public String updateEstado(
			@RequestBody TareaForm tarea,
			HttpServletRequest request) {

		Tarea tareaEntidad =
				tareaService.findById(
						tarea.getId()
				);

		if (tareaEntidad == null) {
			throw new RuntimeException(
					"No existe la tarea con id: "
							+ tarea.getId()
			);
		}

		tareaEntidad.setEstado(
				tarea.getEstado()
		);

		tareaService.saveOrUpdate(
				tareaEntidad
		);

		return "";
	}

	@RequestMapping(value = "tareas", method = RequestMethod.PUT)
	public @ResponseBody String update(@RequestBody TareaForm tarea,HttpServletRequest  request) {
		tareaManager.saveOrUpdate(tarea);
		return "";

	}
	
	@RequestMapping(value = "tareas/delete/{id}", method = RequestMethod.GET)
	public @ResponseBody String  delete(HttpServletRequest  request, @PathVariable("id") String id) {
		return tareaManager.delete(Integer.parseInt(id));
	}
	@RequestMapping(
			value = "tareas/cantidadHoy/{idUser}",
			method = RequestMethod.GET
	)
	@ResponseBody
	public int getCantidadTareasHoy(
			@PathVariable("idUser") int idUser) {

		Calendar hoy = Calendar.getInstance();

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

		Date fechaDesde =
				hoy.getTime();

		hoy.add(
				Calendar.DAY_OF_MONTH,
				1
		);

		Date fechaHasta =
				hoy.getTime();

		return tareaService.getCantidadTareasHoy(
				idUser,
				fechaDesde,
				fechaHasta
		);
	}
	@RequestMapping(
			value = "tareas/avance",
			method = RequestMethod.POST
	)
	@ResponseBody
	public Avance guardarAvance(
			MultipartHttpServletRequest request)
			throws IOException {

		Long tareaId =
				Long.valueOf(
						request.getParameter("tareaId")
				);

		Long usuarioId =
				Long.valueOf(
						request.getParameter("usuarioId")
				);

		String textoAvance =
				request.getParameter("avance");


		/*
		 * 1. Guardamos primero el avance.
		 */
		Avance avance =
				new Avance();

		avance.setTareaId(
				tareaId
		);

		avance.setUsuarioId(
				usuarioId
		);

		avance.setAvance(
				textoAvance
		);

		avance.setFecha(
				new Date()
		);


		Avance avanceGuardado =
				tareaService.guardarAvance(
						avance
				);


		/*
		 * 2. Buscamos la carpeta configurada.
		 */
		VariableForm variable =
				variablesManager.getByCodigo(
						VariablesEnum
								.DIR_GRABACION_DOCUMENTOS_AVANCES
								.getMessage()
				);


		/*
		 * 3. Recorremos todos los archivos.
		 */
		Iterator<String> itr =
				request.getFileNames();

		while (itr.hasNext()) {

			String nombreParametro =
					itr.next();

			MultipartFile file =
					request.getFile(
							nombreParametro
					);

			if (file == null ||
					file.isEmpty()) {

				continue;
			}


			/*
			 * 4. Guardamos el Documento
			 * y el archivo físico mediante
			 * ArchivoService.
			 */
			ArchivoGuardado archivoGuardado =
					archivoService.guardarArchivo(
							file,
							variable.getValor(),
							"Adjunto avance tarea"
					);


			/*
			 * 5. Creamos la relación
			 * tarea_avance_archivo.
			 */
			TareaAvanceArchivo archivoAvance =
					new TareaAvanceArchivo();

			archivoAvance.setAvanceId(
					avanceGuardado.getId()
			);

			archivoAvance.setDocumentoId(
					archivoGuardado.getDocumentoId()
			);

			archivoAvance.setArchivoNombre(
					archivoGuardado.getNombre()
			);

			archivoAvance.setArchivoRuta(
					archivoGuardado.getRuta()
			);


			tareaService.guardarAvanceArchivo(
					archivoAvance
			);
		}


		return avanceGuardado;
	}
	@RequestMapping(
			value = "tareas/{tareaId}/avances",
			method = RequestMethod.GET
	)
	@ResponseBody
	public List<AvanceForm> getAvancesPorTarea(
			@PathVariable("tareaId") Long tareaId) {

		List<Avance> avances =
				tareaService.getAvancesPorTarea(
						tareaId
				);

		List<AvanceForm> resultado =
				new ArrayList<AvanceForm>();


		for (Avance avance : avances) {

			AvanceForm form =
					new AvanceForm();

			form.setId(
					avance.getId()
			);

			form.setTareaId(
					avance.getTareaId()
			);

			form.setAvance(
					avance.getAvance()
			);

			form.setFecha(
					avance.getFecha()
			);

			form.setUsuarioId(
					avance.getUsuarioId()
			);
			if (avance.getUsuarioId() != null) {

				Usuario usuario =
						usuarioDao.getUsuarioById(
								avance.getUsuarioId().intValue()
						);

				if (usuario != null) {

					form.setUsuarioNombre(
							usuario.getNombre()
					);
				}
			}


			/*
			 * Buscamos todos los archivos
			 * asociados a este avance.
			 */
			List<TareaAvanceArchivo> archivos =
					tareaService.getArchivosPorAvance(
							avance.getId()
					);


			form.setArchivos(
					archivos
			);


			resultado.add(
					form
			);
		}


		return resultado;
	}
	@RequestMapping(
			value = "tareas/avance/archivo/{id}",
			method = RequestMethod.GET
	)
	public void descargarArchivoAvance(
			@PathVariable("id") Long id,
			HttpServletResponse response)
			throws IOException {

		TareaAvanceArchivo archivo =
				tareaService.getArchivoAvanceById(id);

		if (archivo == null) {

			response.sendError(
					HttpServletResponse.SC_NOT_FOUND,
					"No existe el archivo solicitado."
			);

			return;
		}


		File file =
				new File(
						archivo.getArchivoRuta()
				);


		if (!file.exists() ||
				!file.isFile()) {

			response.sendError(
					HttpServletResponse.SC_NOT_FOUND,
					"No se encontró el archivo físico."
			);

			return;
		}


		/*
		 * Indicamos que el navegador debe descargar
		 * el archivo conservando el nombre original.
		 */
		response.setContentType(
				"application/octet-stream"
		);

		response.setHeader(
				"Content-Disposition",
				"attachment; filename=\""
						+ archivo.getArchivoNombre()
						+ "\""
		);

		response.setContentLength(
				(int) file.length()
		);


		InputStream inputStream =
				new FileInputStream(file);

		try {

			IOUtils.copy(
					inputStream,
					response.getOutputStream()
			);

			response.flushBuffer();

		} finally {

			inputStream.close();
		}
	}
	@RequestMapping(
			value = "tareas/usuariosEquipo/{usuarioId}",
			method = RequestMethod.GET
	)
	@ResponseBody
	public List<Map<String, Object>> getUsuariosEquipo(
			@PathVariable("usuarioId") Integer usuarioId) {

		List<Map<String, Object>> resultado =
				new ArrayList<Map<String, Object>>();

		Usuario coordinador =
				usuarioDao.getUsuarioById(usuarioId);

		if (coordinador == null ||
				coordinador.getEquipo() == null) {

			return resultado;
		}

		Integer idEquipo =
				coordinador.getEquipo().getId();

		List<Usuario> usuarios =
				usuarioDao.getUsersByEquipo(idEquipo);

		for (Usuario usuario : usuarios) {

			Map<String, Object> item =
					new HashMap<String, Object>();

			item.put(
					"id",
					usuario.getId()
			);

			item.put(
					"nombre",
					usuario.getNombre()
			);

			resultado.add(item);
		}

		return resultado;
	}
	@RequestMapping(
			value = "tareas/generarMesSiguiente",
			method = RequestMethod.GET
	)
	@ResponseBody
	public String generarMesSiguiente() {

		tareaManager.generarTareasMesSiguiente();

		return "OK";
	}
	@RequestMapping(
			value = "tareas/actualizarRepeticion/{tareaId}/{repiteMensual}",
			method = RequestMethod.PUT
	)
	@ResponseBody
	public String actualizarRepeticion(
			@PathVariable("tareaId") Integer tareaId,
			@PathVariable("repiteMensual") String repiteMensual) {

		tareaManager.actualizarRepeticion(
				tareaId,
				repiteMensual
		);

		return "";
	}
	@RequestMapping(
			value = "tareas/archivos",
			method = RequestMethod.POST
	)
	@ResponseBody
	public List<TareaArchivo> guardarArchivosTarea(
			MultipartHttpServletRequest request)
			throws IOException {

		Integer tareaId =
				Integer.valueOf(
						request.getParameter("tareaId")
				);


		/*
		 * 1. Obtenemos la carpeta configurada
		 * para archivos de tareas.
		 */
		VariableForm variable =
				variablesManager.getByCodigo(
						VariablesEnum
								.DIR_GRABACION_DOCUMENTOS_TAREAS
								.getMessage()
				);


		List<TareaArchivo> archivosGuardados =
				new ArrayList<TareaArchivo>();


		/*
		 * 2. Recorremos todos los archivos recibidos.
		 */
		Iterator<String> itr =
				request.getFileNames();

		while (itr.hasNext()) {

			String nombreParametro =
					itr.next();

			MultipartFile file =
					request.getFile(
							nombreParametro
					);

			if (file == null ||
					file.isEmpty()) {

				continue;
			}


			/*
			 * 3. Guardamos Documento +
			 * archivo físico mediante
			 * ArchivoService.
			 */
			ArchivoGuardado archivoGuardado =
					archivoService.guardarArchivo(
							file,
							variable.getValor(),
							"Adjunto tarea"
					);


			/*
			 * 4. Relacionamos el archivo
			 * con la tarea.
			 */
			TareaArchivo tareaArchivo =
					new TareaArchivo();

			tareaArchivo.setTareaId(
					tareaId
			);

			tareaArchivo.setDocumentoId(
					archivoGuardado.getDocumentoId()
			);

			tareaArchivo.setArchivoNombre(
					archivoGuardado.getNombre()
			);

			tareaArchivo.setArchivoRuta(
					archivoGuardado.getRuta()
			);


			TareaArchivo guardado =
					tareaService.guardarTareaArchivo(
							tareaArchivo
					);

			archivosGuardados.add(
					guardado
			);
		}


		return archivosGuardados;
	}
	@RequestMapping(
			value = "tareas/{tareaId}/archivos",
			method = RequestMethod.GET
	)
	@ResponseBody
	public List<TareaArchivo> getArchivosTarea(
			@PathVariable("tareaId") Integer tareaId) {

		return tareaService.getArchivosPorTarea(
				tareaId
		);
	}
	@RequestMapping(
			value = "tareas/archivos/{archivoId}",
			method = RequestMethod.DELETE
	)
	@ResponseBody
	public String eliminarArchivoTarea(
			@PathVariable("archivoId") Integer archivoId)
			throws IOException {

		TareaArchivo archivo =
				tareaService.getTareaArchivoById(
						archivoId
				);

		if (archivo == null) {
			return "";
		}


		/*
		 * 1. Eliminamos el archivo físico.
		 */
		if (archivo.getArchivoRuta() != null &&
				!archivo.getArchivoRuta().equals("")) {

			Files.deleteIfExists(
					Paths.get(
							archivo.getArchivoRuta()
					)
			);
		}


		/*
		 * 2. Eliminamos la relación tarea_archivo.
		 */
		tareaService.eliminarTareaArchivo(
				archivoId
		);


		/*
		 * 3. Eliminamos el Documento.
		 */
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


		return "";
	}
	@RequestMapping(
			value = "tareas/archivo/{id}",
			method = RequestMethod.GET
	)
	public void descargarArchivoTarea(
			@PathVariable("id") Integer id,
			HttpServletResponse response)
			throws IOException {

		TareaArchivo archivo =
				tareaService.getTareaArchivoById(
						id
				);

		if (archivo == null) {

			response.sendError(
					HttpServletResponse.SC_NOT_FOUND,
					"No existe el archivo solicitado."
			);

			return;
		}


		File file =
				new File(
						archivo.getArchivoRuta()
				);


		if (!file.exists() ||
				!file.isFile()) {

			response.sendError(
					HttpServletResponse.SC_NOT_FOUND,
					"No se encontró el archivo físico."
			);

			return;
		}


		response.setContentType(
				"application/octet-stream"
		);

		response.setHeader(
				"Content-Disposition",
				"attachment; filename=\""
						+ archivo.getArchivoNombre()
						+ "\""
		);

		response.setContentLength(
				(int) file.length()
		);


		InputStream inputStream =
				new FileInputStream(file);

		try {

			IOUtils.copy(
					inputStream,
					response.getOutputStream()
			);

			response.flushBuffer();

		} finally {

			inputStream.close();
		}
	}
	@RequestMapping(
			value = "tareas/tableroDirector",
			method = RequestMethod.GET
	)
	@ResponseBody
	public List<TableroEquipoForm> getTableroDirector(
			@RequestParam(value = "mes", required = false) Integer mes,
			@RequestParam(value = "anio", required = false) Integer anio) {

		return tareaManager.getTableroDirector(
				mes,
				anio
		);
	}
	@RequestMapping(
			value = "tareas/director/equipo",
			method = RequestMethod.GET
	)
	@ResponseBody
	public List<TareaForm> getTareasEquipoDirector(
			@RequestParam("equipoId") Integer equipoId,
			@RequestParam("mes") Integer mes,
			@RequestParam("anio") Integer anio) {

		return tareaManager.getTareasEquipoPorPeriodo(
				equipoId,
				mes,
				anio
		);
	}


}
