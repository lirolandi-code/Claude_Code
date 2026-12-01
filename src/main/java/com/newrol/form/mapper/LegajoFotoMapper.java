package com.newrol.form.mapper;

import com.newrol.form.DocumentoNovedadForm;
import com.newrol.form.LegajoFotoForm;
import com.newrol.model.Documento;
import com.newrol.model.DocumentoNovedad;
import com.newrol.model.Foto;
import com.newrol.model.LegajoFoto;

public class LegajoFotoMapper extends MapperImpl<LegajoFoto, LegajoFotoForm>{


	public LegajoFoto getEntidad(LegajoFotoForm form) {
		LegajoFoto ent = new LegajoFoto();
		if (form != null){		
			if (form.getId()!=0){
				ent.setId(form.getId());
			}
			Foto foto = new Foto();
			foto.setId(form.getIdFoto());
			ent.setFoto(foto);
		
			ent.setLegajo(form.getLegajo());
		}
		return ent;
	}

	public LegajoFotoForm getForm(LegajoFoto ent) {
		LegajoFotoForm form = new LegajoFotoForm();
		if (ent != null){
			form.setId(ent.getId());
			form.setIdFoto(ent.getFoto().getId());
			form.setLegajo(ent.getLegajo());
			form.setNombreDocumento(ent.getFoto().getNombre());

		}
		return form;
	}


}