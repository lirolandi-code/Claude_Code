package com.newrol.dao.impl;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.newrol.model.*;
import org.hibernate.Criteria;
import org.hibernate.criterion.*;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.TareaDao;

@Transactional
@Repository("tareaDao")
public class TareaDaoImpl
		extends GenericDaoImpl<Tarea>
		implements TareaDao {

	@Override
	protected Class<Tarea> getEntityClass() {
		return Tarea.class;
	}

	@Override
	public Serializable saveManual(Tarea ent) {
		return null;
	}

	@Override
	public List<Categoria> getCategoriasConTareas(
			int idUser) {

		Usuario usuario =
				(Usuario) getSession().get(
						Usuario.class,
						idUser
				);

		int idEquipo = -1;

		if (usuario != null &&
				usuario.getEquipo() != null) {

			idEquipo =
					usuario.getEquipo().getId();
		}

		getSession()
				.enableFilter("filtroTareas")
				.setParameter(
						"filtroUsuario",
						idUser
				)
				.setParameter(
						"filtroEquipo",
						idEquipo
				);

		Criteria ct =
				getSession()
						.createCriteria(
								Categoria.class
						);

		return ct.list();
	}
	@Override
	public List<Tarea> getCategoriasOrdenadasPorFecha(
			int cantidad,
			int idUser) {

		Criteria ct =
				getSession().createCriteria(
						getEntityClass()
				);

		Usuario usuario =
				(Usuario) getSession().get(
						Usuario.class,
						idUser
				);


		// =====================================
		// TAREAS ASIGNADAS EN tarea_usuario
		// =====================================

		Criteria ctAsignaciones =
				getSession().createCriteria(
						TareaUsuario.class
				);

		ctAsignaciones.add(
				Restrictions.eq(
						"usuarioId",
						idUser
				)
		);

		List<TareaUsuario> asignaciones =
				ctAsignaciones.list();

		List<Integer> idsTareas =
				new ArrayList<Integer>();

		for (TareaUsuario asignacion : asignaciones) {

			idsTareas.add(
					asignacion.getTareaId()
			);
		}


		// =====================================
		// ARMAMOS EL FILTRO
		// =====================================

		Disjunction filtro =
				Restrictions.disjunction();


		// NUEVO MODELO
		if (!idsTareas.isEmpty()) {

			if (usuario != null &&
					usuario.getEquipo() != null) {

				filtro.add(
						Restrictions.and(
								Restrictions.in(
										"id",
										idsTareas
								),
								Restrictions.or(
										Restrictions.isNull(
												"equipo"
										),
										Restrictions.eq(
												"equipo",
												usuario.getEquipo()
										)
								)
						)
				);

			} else {

				filtro.add(
						Restrictions.and(
								Restrictions.in(
										"id",
										idsTareas
								),
								Restrictions.isNull(
										"equipo"
								)
						)
				);
			}
		}


		// MODELO VIEJO - lo mantenemos por ahora
		filtro.add(
				Restrictions.and(
						Restrictions.eq(
								"idUsuario",
								idUser
						),
						Restrictions.isNull(
								"equipo"
						)
				)
		);


		// TAREAS DEL EQUIPO
		if (usuario != null &&
				usuario.getEquipo() != null) {

			filtro.add(
					Restrictions.eq(
							"equipo",
							usuario.getEquipo()
					)
			);
		}


		ct.add(filtro);

		ct.addOrder(
				Order.asc("fecha")
		);

		return ct.list();
	}
	@Override
	public List<Tarea> getTareasPendientesNotificacion(
			Date fechaDesde,
			Date fechaHasta) {

		Criteria ct =
				getSession()
						.createCriteria(
								getEntityClass()
						);

		ct.add(
				Restrictions.isNull(
						"fechaNotificacionEmail"
				)
		);

		ct.add(
				Restrictions.eq(
						"estado",
						"A"
				)
		);

		ct.addOrder(
				Order.asc("fecha")
		);

		return ct.list();
	}
	@Override
	public List<Tarea> getTareasAbiertas() {

		Criteria ct =
				getSession().createCriteria(
						getEntityClass()
				);

		ct.add(
				Restrictions.eq(
						"estado",
						"A"
				)
		);

		ct.addOrder(
				Order.asc("fecha")
		);

		return ct.list();
	}
	@Override
	public List<Tarea> getTareasProximasAVencer(
			Date fechaDesde,
			Date fechaHasta) {

		Criteria ct =
				getSession().createCriteria(
						getEntityClass()
				);

		ct.add(
				Restrictions.eq(
						"estado",
						"A"
				)
		);

		ct.add(
				Restrictions.isNull(
						"fechaNotificacionEmailVencimiento"
				)
		);

		ct.add(
				Restrictions.ge(
						"fecha",
						fechaDesde
				)
		);

		ct.add(
				Restrictions.lt(
						"fecha",
						fechaHasta
				)
		);

		ct.addOrder(
				Order.asc("fecha")
		);

		return ct.list();
	}
	@Override
	public int getCantidadTareasHoy(
			int idUser,
			Date fechaDesde,
			Date fechaHasta) {

		Criteria ct =
				getSession().createCriteria(
						getEntityClass()
				);

		Usuario usuario =
				(Usuario) getSession().get(
						Usuario.class,
						idUser
				);

		Criterion tareasPersonales =
				Restrictions.and(
						Restrictions.eq(
								"idUsuario",
								idUser
						),
						Restrictions.isNull(
								"equipo"
						)
				);

		if (usuario != null &&
				usuario.getEquipo() != null) {

			ct.add(
					Restrictions.or(
							tareasPersonales,
							Restrictions.eq(
									"equipo",
									usuario.getEquipo()
							)
					)
			);

		} else {

			ct.add(
					tareasPersonales
			);
		}

		/*
		 * Solo tareas abiertas.
		 */
		ct.add(
				Restrictions.eq(
						"estado",
						"A"
				)
		);

		/*
		 * Solo tareas cuya fecha cae en el día indicado.
		 */
		ct.add(
				Restrictions.ge(
						"fecha",
						fechaDesde
				)
		);

		ct.add(
				Restrictions.lt(
						"fecha",
						fechaHasta
				)
		);

		/*
		 * Contamos registros en lugar de traer la lista.
		 */
		ct.setProjection(
				Projections.rowCount()
		);

		Number cantidad =
				(Number) ct.uniqueResult();

		return cantidad == null
				? 0
				: cantidad.intValue();
	}
	@Override
	public Avance guardarAvance(Avance avance) {

		getSession().save(avance);

		return avance;
	}
	@Override
	public List<Avance> getAvancesPorTarea(Long tareaId) {

		Criteria ct =
				getSession()
						.createCriteria(Avance.class);

		ct.add(
				Restrictions.eq(
						"tareaId",
						tareaId
				)
		);

		ct.addOrder(
				Order.desc("fecha")
		);

		return ct.list();
	}
	@Override
	public TareaAvanceArchivo guardarAvanceArchivo(
			TareaAvanceArchivo archivo) {

		getSession().save(archivo);

		return archivo;
	}
	@Override
	public List<TareaAvanceArchivo> getArchivosPorAvance(Long avanceId) {

		Criteria ct =
				getSession()
						.createCriteria(TareaAvanceArchivo.class);

		ct.add(
				Restrictions.eq(
						"avanceId",
						avanceId
				)
		);

		ct.addOrder(
				Order.asc("id")
		);

		return ct.list();
	}
	@Override
	public TareaAvanceArchivo getArchivoAvanceById(Long id) {

		return (TareaAvanceArchivo) getSession().get(
				TareaAvanceArchivo.class,
				id
		);
	}
	@Override
	public TareaUsuario guardarTareaUsuario(
			TareaUsuario tareaUsuario) {

		getSession().save(
				tareaUsuario
		);

		return tareaUsuario;
	}
	@Override
	public List<TareaUsuario> getUsuariosAsignadosTarea(
			Integer tareaId) {

		Criteria ct =
				getSession()
						.createCriteria(
								TareaUsuario.class
						);

		ct.add(
				Restrictions.eq(
						"tareaId",
						tareaId
				)
		);

		return ct.list();
	}
	@Override
	public void eliminarUsuariosAsignadosTarea(
			Integer tareaId) {

		getSession()
				.createQuery(
						"DELETE FROM TareaUsuario " +
								"WHERE tareaId = :tareaId"
				)
				.setParameter(
						"tareaId",
						tareaId
				)
				.executeUpdate();
	}
	@Override
	public void eliminarArchivosPorAvance(Long avanceId) {

		getSession()
				.createQuery(
						"DELETE FROM TareaAvanceArchivo " +
								"WHERE avanceId = :avanceId"
				)
				.setParameter(
						"avanceId",
						avanceId
				)
				.executeUpdate();
	}
	@Override
	public void eliminarAvancesPorTarea(Long tareaId) {

		getSession()
				.createQuery(
						"DELETE FROM Avance " +
								"WHERE tareaId = :tareaId"
				)
				.setParameter(
						"tareaId",
						tareaId
				)
				.executeUpdate();
	}

	@Override
	public List<Tarea> getTareasRecurrentes() {

		Criteria ct =
				getSession()
						.createCriteria(Tarea.class);

		ct.add(
				Restrictions.eq(
						"repiteMensual",
						"S"
				)
		);

		ct.add(
				Restrictions.isNull(
						"tareaOrigenId"
				)
		);

		return ct.list();
	}
	@Override
	public boolean existeTareaGeneradaEnPeriodo(
			Integer tareaOrigenId,
			Date fechaDesde,
			Date fechaHasta) {

		Criteria ct =
				getSession()
						.createCriteria(Tarea.class);

		ct.add(
				Restrictions.eq(
						"tareaOrigenId",
						tareaOrigenId
				)
		);

		ct.add(
				Restrictions.ge(
						"fecha",
						fechaDesde
				)
		);

		ct.add(
				Restrictions.le(
						"fecha",
						fechaHasta
				)
		);

		ct.setMaxResults(1);

		return ct.uniqueResult() != null;
	}
	@Override
	public TareaArchivo guardarTareaArchivo(
			TareaArchivo tareaArchivo) {

		getSession().save(tareaArchivo);

		return tareaArchivo;
	}
	@Override
	public List<TareaArchivo> getArchivosPorTarea(
			Integer tareaId) {

		Criteria ct =
				getSession().createCriteria(
						TareaArchivo.class
				);

		ct.add(
				Restrictions.eq(
						"tareaId",
						tareaId
				)
		);

		return ct.list();
	}
	@Override
	public void eliminarArchivosPorTarea(
			Integer tareaId) {

		getSession()
				.createQuery(
						"DELETE FROM TareaArchivo " +
								"WHERE tareaId = :tareaId"
				)
				.setParameter(
						"tareaId",
						tareaId
				)
				.executeUpdate();
	}
	@Override
	public TareaArchivo getTareaArchivoById(
			Integer archivoId) {

		return (TareaArchivo) getSession().get(
				TareaArchivo.class,
				archivoId
		);
	}
	@Override
	public void eliminarTareaArchivo(
			Integer archivoId) {

		TareaArchivo archivo =
				(TareaArchivo) getSession().get(
						TareaArchivo.class,
						archivoId
				);

		if (archivo != null) {
			getSession().delete(
					archivo
			);
		}
	}
	@Override
	public List<Tarea> getTareasPorPeriodo(
			Date fechaDesde,
			Date fechaHasta) {

		Criteria ct =
				getSession()
						.createCriteria(Tarea.class);

		ct.add(
				Restrictions.ge(
						"fecha",
						fechaDesde
				)
		);

		ct.add(
				Restrictions.lt(
						"fecha",
						fechaHasta
				)
		);

		return ct.list();
	}
	@Override
	public List<Long> getTareaIdsConAvances(
			List<Long> tareaIds) {

		if (tareaIds == null ||
				tareaIds.isEmpty()) {

			return new ArrayList<Long>();
		}

		Criteria ct =
				getSession()
						.createCriteria(Avance.class);

		ct.add(
				Restrictions.in(
						"tareaId",
						tareaIds
				)
		);

		ct.setProjection(
				Projections.distinct(
						Projections.property(
								"tareaId"
						)
				)
		);

		return ct.list();
	}
	@Override
	public int marcarTareasVencidas() {

		String sql =
				"UPDATE tareas " +
						"SET vencida = 1 " +
						"WHERE fecha < CURDATE() " +
						"AND estado = 'A' " +
						"AND vencida = 0";

		return getSession()
				.createSQLQuery(sql)
				.executeUpdate();
	}
}