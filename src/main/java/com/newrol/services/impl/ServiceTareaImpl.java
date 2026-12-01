package com.newrol.services.impl;

import java.util.Date;
import java.util.List;

import com.newrol.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.dao.GenericDao;
import com.newrol.dao.TareaDao;
import com.newrol.services.ServiceTarea;

@Service("serviceTarea")
public class ServiceTareaImpl extends GenericServiceImpl<Tarea>
		implements ServiceTarea {

	@Autowired
	private TareaDao tareaDao;

	@Override
	protected GenericDao getDao() {
		return tareaDao;
	}

	@Override
	public List<Categoria> getCategoriasConTareas(int idUser) {
		return tareaDao.getCategoriasConTareas(idUser);
	}

	@Override
	public List<Tarea> getCategoriasOrdenadasPorFecha(
			int cantidad,
			int idUser) {

		return tareaDao.getCategoriasOrdenadasPorFecha(
				cantidad,
				idUser
		);
	}

	@Override
	public List<Tarea> getTareasAbiertas() {
		return tareaDao.getTareasAbiertas();
	}

	@Override
	public List<Tarea> getTareasProximasAVencer(
			Date fechaDesde,
			Date fechaHasta) {

		return tareaDao.getTareasProximasAVencer(
				fechaDesde,
				fechaHasta
		);
	}
	@Override
	public int getCantidadTareasHoy(
			int idUser,
			Date fechaDesde,
			Date fechaHasta) {

		return tareaDao.getCantidadTareasHoy(
				idUser,
				fechaDesde,
				fechaHasta
		);
	}
	@Override
	public Avance guardarAvance(Avance avance) {
		return tareaDao.guardarAvance(avance);
	}
	@Override
	public List<Avance> getAvancesPorTarea(Long tareaId) {
		return tareaDao.getAvancesPorTarea(tareaId);
	}
	@Override
	public TareaAvanceArchivo guardarAvanceArchivo(
			TareaAvanceArchivo archivo) {

		return tareaDao.guardarAvanceArchivo(
				archivo
		);
	}
	@Override
	public List<TareaAvanceArchivo> getArchivosPorAvance(Long avanceId) {

		return tareaDao.getArchivosPorAvance(
				avanceId
		);
	}
	@Override
	public TareaAvanceArchivo getArchivoAvanceById(Long id) {

		return tareaDao.getArchivoAvanceById(id);
	}
	@Override
	public TareaUsuario guardarTareaUsuario(
			TareaUsuario tareaUsuario) {

		return tareaDao.guardarTareaUsuario(
				tareaUsuario
		);
	}

	@Override
	public List<TareaUsuario> getUsuariosAsignadosTarea(
			Integer tareaId) {

		return tareaDao.getUsuariosAsignadosTarea(
				tareaId
		);
	}

	@Override
	public void eliminarUsuariosAsignadosTarea(
			Integer tareaId) {

		tareaDao.eliminarUsuariosAsignadosTarea(
				tareaId
		);
	}
	@Override
	public void eliminarArchivosPorAvance(Long avanceId) {

		tareaDao.eliminarArchivosPorAvance(
				avanceId
		);
	}

	@Override
	public void eliminarAvancesPorTarea(Long tareaId) {

		tareaDao.eliminarAvancesPorTarea(
				tareaId
		);
	}
	@Override
	public List<Tarea> getTareasRecurrentes() {

		return tareaDao.getTareasRecurrentes();
	}
	@Override
	public boolean existeTareaGeneradaEnPeriodo(
			Integer tareaOrigenId,
			Date fechaDesde,
			Date fechaHasta) {

		return tareaDao.existeTareaGeneradaEnPeriodo(
				tareaOrigenId,
				fechaDesde,
				fechaHasta
		);
	}
	@Override
	public TareaArchivo guardarTareaArchivo(
			TareaArchivo tareaArchivo) {

		return tareaDao.guardarTareaArchivo(
				tareaArchivo
		);
	}
	@Override
	public List<TareaArchivo> getArchivosPorTarea(
			Integer tareaId) {

		return tareaDao.getArchivosPorTarea(
				tareaId
		);
	}
	@Override
	public void eliminarArchivosPorTarea(
			Integer tareaId) {

		tareaDao.eliminarArchivosPorTarea(
				tareaId
		);
	}
	@Override
	public TareaArchivo getTareaArchivoById(
			Integer archivoId) {

		return tareaDao.getTareaArchivoById(
				archivoId
		);
	}
	@Override
	public void eliminarTareaArchivo(
			Integer archivoId) {

		tareaDao.eliminarTareaArchivo(
				archivoId
		);
	}
	@Override
	public List<Tarea> getTareasPorPeriodo(
			Date fechaDesde,
			Date fechaHasta) {

		return tareaDao.getTareasPorPeriodo(
				fechaDesde,
				fechaHasta
		);
	}
	@Override
	public List<Long> getTareaIdsConAvances(
			List<Long> tareaIds) {

		return tareaDao.getTareaIdsConAvances(
				tareaIds
		);
	}
	@Override
	public int marcarTareasVencidas() {

		return tareaDao
				.marcarTareasVencidas();
	}
}