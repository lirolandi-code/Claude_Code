package com.newrol.manager;

import java.util.List;

import com.newrol.form.MemoForm;

public interface MemoManager {

	MemoForm getById(int numero);
	
	int saveOrUpdate (MemoForm memo);
	int save (MemoForm memo);
	int saveManual (MemoForm memo);


	List<MemoForm> getAll();

	MemoForm getByTexto(String texto);
		
}
