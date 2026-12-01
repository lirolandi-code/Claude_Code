package com.newrol.manager;

import java.util.List;

import com.newrol.form.CategoriaForm;
import com.newrol.form.TableroEquipoForm;
import com.newrol.form.TareaForm;

public interface TareaManager {

	TareaForm getById(int numero);
	
	void saveOrUpdate (TareaForm tarea);

	public List<TareaForm> getAll();

	String delete(int id);
	public List<CategoriaForm> getCategoriasConTareas(int idUser);
	public List<TareaForm> getCategoriasOrdenadasPorFecha(int cantidad, int idUser);
	void generarTareasMesSiguiente();
	void actualizarRepeticion(
			Integer tareaId,
			String repiteMensual
	);
	List<TableroEquipoForm> getTableroDirector(
			Integer mes,
			Integer anio
	);

	List<TareaForm> getTareasEquipoPorPeriodo(
			Integer equipoId,
			Integer mes,
			Integer anio
	);


}
