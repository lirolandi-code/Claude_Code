package com.newrol.manager;

import java.util.List;

import com.newrol.form.DocumentoForm;

public interface DocumentoManager {

	DocumentoForm getById(int numero);
	
	int saveOrUpdate (DocumentoForm memo);
	int saveManual (DocumentoForm doc);
	void delete (DocumentoForm doc);


	List<DocumentoForm> getAll();

	DocumentoForm getByNombre(String nombre);
		
}
