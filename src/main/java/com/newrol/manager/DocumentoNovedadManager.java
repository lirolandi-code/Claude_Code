package com.newrol.manager;

import java.io.IOException;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.newrol.form.DocumentoNovedadForm;

public interface DocumentoNovedadManager {

	DocumentoNovedadForm getById(int numero);
	
	int saveOrUpdate (DocumentoNovedadForm memo);
	int saveManual (DocumentoNovedadForm doc);
	void delete (DocumentoNovedadForm doc);


	List<DocumentoNovedadForm> getAll();

	public int saveFile(MultipartFile[] files, int documentoId,String[] descripciones) throws IOException;
	public List<DocumentoNovedadForm> getByNumeroNovedad(Integer numeroNovedad);
    public void deleteDocumentoNovedad (List<Integer> ids);

	public Boolean tieneDocumentos(int numNovedad);


}
