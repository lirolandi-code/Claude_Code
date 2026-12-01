package com.newrol.services;


import java.util.List;

import com.newrol.form.LegajosVistaForm;
import com.newrol.model.LegajosVista;


public interface ServiceLegajosVista extends GenericService<LegajosVista> {
	
	List<LegajosVista> getAll();

	LegajosVista getDetalleByLegajo(Integer legajo);
	
}
