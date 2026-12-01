package com.newrol.form.mapper;

import com.newrol.form.LookupForm;
import com.newrol.model.Lookup;

public class LookupMapper extends MapperImpl<Lookup,LookupForm>{


	public Lookup getEntidad(LookupForm form) {
		Lookup ent = new Lookup();
		if (form != null){		
			if (form.getId()!=0){
				ent.setId(form.getId());
			}
			ent.setDescripcion(form.getDescripcion());	
			ent.setCodigo(form.getCodigo());
			ent.setCodigoLookup(form.getCodigoLookup());
			ent.setNumero(form.getNumero());
		}
		return ent;
	}

	public LookupForm getForm(Lookup ent) {
		LookupForm lookup=new LookupForm();
		if (ent != null){
			lookup.setId(ent.getId());
			lookup.setDescripcion(ent.getDescripcion());	
			lookup.setCodigo(ent.getCodigo());
			lookup.setCodigoLookup(ent.getCodigoLookup());
			lookup.setNumero(ent.getNumero());

		}
		return lookup;
	}


}