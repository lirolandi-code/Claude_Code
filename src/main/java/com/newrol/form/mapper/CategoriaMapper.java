package com.newrol.form.mapper;


import java.util.ArrayList;

import com.newrol.form.CategoriaForm;
import com.newrol.model.Categoria;
import com.newrol.model.Tarea;

public class CategoriaMapper extends MapperImpl<Categoria,CategoriaForm>{
	private TareaMapper tareaMapper = new TareaMapper();

	@Override
	public Categoria getEntidad(CategoriaForm form) {
		return null;
	}

	public CategoriaForm getForm(Categoria ent) {
		CategoriaForm form=new CategoriaForm();
		if (ent != null){
			form.setId(ent.getId());
			form.setDescripcion(ent.getDescripcion());	
			form.setNombre(ent.getNombre());
			form.setTareas(tareaMapper.getFormList(new ArrayList<Tarea>(ent.getTareas())));

		}
		return form;
	}


}
