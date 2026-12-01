package com.newrol.manager;

import java.io.IOException;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.newrol.form.DocumentoNovedadForm;
import com.newrol.form.NovedadPatologiaForm;
import com.newrol.model.NovedadPatologia;

public interface NovedadPatologiaManager {

	NovedadPatologiaForm getById(int numero);
	
	NovedadPatologia saveOrUpdate (NovedadPatologiaForm novedadpatologia);

	public List<NovedadPatologiaForm> getAll();

	NovedadPatologiaForm getByNroNovedad(Integer id);
	
	NovedadPatologiaForm saveFile(MultipartFile file, int patologia, String descripcion) throws IOException;

    NovedadPatologia saveOrUpdateFromDocumentoPatologia(NovedadPatologiaForm novedadPatologia);

    public void deleteDocumentoPatologia (Integer idDocumento, Integer idNovedadPatologia);
}
