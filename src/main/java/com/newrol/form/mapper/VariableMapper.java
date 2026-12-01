package com.newrol.form.mapper;

import com.newrol.form.VariableForm;
import com.newrol.model.Variable;

public class VariableMapper extends MapperImpl<Variable,VariableForm>{


	public Variable getEntidad(VariableForm form) {
		Variable ent = new Variable();
		if (form != null){		
			if (form.getId()!=0){
				ent.setId(form.getId());
			}	
			ent.setNombre(form.getNombre());
			ent.setDescripcion(form.getDescripcion());
			ent.setValor(form.getValor());
		}
		return ent;
	}

	public VariableForm getForm(Variable ent) {
		VariableForm variable=new VariableForm();
		if (ent != null){
			variable.setId(ent.getId());
			variable.setNombre(ent.getNombre());
			variable.setDescripcion(ent.getDescripcion());
			variable.setValor(ent.getValor());
		}
		return variable;
	}
}