package com.newrol.dao;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import com.newrol.model.*;

public interface TareaDao extends GenericDao<Tarea> {

	public List<Categoria> getCategoriasConTareas(int idUser);

	public List<Tarea> getCategoriasOrdenadasPorFecha(int cantidad, int idUser);

	List<Tarea> getTareasPendientesNotificacion(
			Date fechaDesde,
			Date fechaHasta
	);

	List<Tarea> getTareasAbiertas();

	List<Tarea> getTareasProximasAVencer(
			Date fechaDesde,
			Date fechaHasta
	);

	int getCantidadTareasHoy(
			int idUser,
			Date fechaDesde,
			Date fechaHasta
	);

	Avance guardarAvance(Avance avance);

   List<Avance> getAvancesPorTarea(Long tareaId);

	TareaAvanceArchivo guardarAvanceArchivo(
			TareaAvanceArchivo archivo
	);

	List<TareaAvanceArchivo> getArchivosPorAvance(Long avanceId);
	TareaAvanceArchivo getArchivoAvanceById(Long id);
	TareaUsuario guardarTareaUsuario(
			TareaUsuario tareaUsuario
	);

	List<TareaUsuario> getUsuariosAsignadosTarea(
			Integer tareaId
	);

	void eliminarUsuariosAsignadosTarea(
			Integer tareaId
	);
	void eliminarArchivosPorAvance(Long avanceId);

	void eliminarAvancesPorTarea(Long tareaId);

	List<Tarea> getTareasRecurrentes();

	boolean existeTareaGeneradaEnPeriodo(
			Integer tareaOrigenId,
			Date fechaDesde,
			Date fechaHasta
	);

	TareaArchivo guardarTareaArchivo(
			TareaArchivo tareaArchivo
	);

	List<TareaArchivo> getArchivosPorTarea(
			Integer tareaId
	);

	void eliminarArchivosPorTarea(
			Integer tareaId
	);
	TareaArchivo getTareaArchivoById(
			Integer archivoId
	);

	void eliminarTareaArchivo(
			Integer archivoId
	);
	List<Tarea> getTareasPorPeriodo(
			Date fechaDesde,
			Date fechaHasta
	);

	List<Long> getTareaIdsConAvances(List<Long> tareaIds);
	int marcarTareasVencidas();
}