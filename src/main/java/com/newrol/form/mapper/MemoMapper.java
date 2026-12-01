package com.newrol.form.mapper;

import com.newrol.form.MemoForm;
import com.newrol.model.Memo;

public class MemoMapper extends MapperImpl<Memo, MemoForm>{


	public Memo getEntidad(MemoForm form) {
		Memo ent = new Memo();
		if (form != null){		
			if (form.getId()!=0){
				ent.setId(form.getId());
			}
		
			ent.setTexto(form.getTexto());	
		}
		return ent;
	}

	public MemoForm getForm(Memo ent) {
		MemoForm memo = new MemoForm();
		if (ent != null){
			memo.setId(ent.getId());
			memo.setTexto(ent.getTexto());	
		}
		return memo;
	}


}