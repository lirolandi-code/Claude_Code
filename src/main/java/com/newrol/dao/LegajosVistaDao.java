package com.newrol.dao;

import java.util.List;

import com.newrol.form.LegajosVistaForm;
import com.newrol.model.LegajosVista;

public interface LegajosVistaDao extends GenericDao<LegajosVista> {
	
	List<LegajosVista> getAll();

	LegajosVista getDetalleByLegajo(Integer legajo);
}