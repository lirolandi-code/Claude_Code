package com.newrol.form.mapper;

import com.newrol.form.DocumentoForm;
import com.newrol.model.Documento;

public class DocumentoMapper extends MapperImpl<Documento, DocumentoForm>{


	public Documento getEntidad(DocumentoForm form) {
		Documento ent = new Documento();
		if (form != null){		
			if (form.getId()!=0){
				ent.setId(form.getId());
			}
			
			ent.setNombre(form.getNombre());
			ent.setDescripcion(form.getDescripcion());
			ent.setUbicacion(form.getUbicacion());
		}
		return ent;
	}

	public DocumentoForm getForm(Documento ent) {
		DocumentoForm memo = new DocumentoForm();
		if (ent != null){
			memo.setId(ent.getId());
			memo.setNombre(ent.getNombre());
			memo.setUbicacion(ent.getUbicacion());
			memo.setDescripcion(ent.getDescripcion());
		}
		return memo;
	}


}