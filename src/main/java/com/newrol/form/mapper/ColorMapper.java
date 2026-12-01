package com.newrol.form.mapper;

import com.newrol.form.ColorForm;
import com.newrol.model.Color;

public class ColorMapper extends MapperImpl<Color,ColorForm>{


	public Color getEntidad(ColorForm form) {
		Color ent = new Color();
		if (form != null){		
			if (form.getId()!=0){
				ent.setId(form.getId());
			}	
			ent.setObjeto(form.getObjeto());
			ent.setValor(form.getValor());
		}
		return ent;
	}

	public ColorForm getForm(Color ent) {
		ColorForm color = new ColorForm();
		if (ent != null){
			color.setId(ent.getId());
			color.setObjeto(ent.getObjeto());
			color.setValor(ent.getValor());
		}
		return color;
	}
}