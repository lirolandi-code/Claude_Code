
package com.newrol.manager.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletContext;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import com.newrol.form.DocumentoForm;
import com.newrol.form.DocumentoNovedadForm;
import com.newrol.form.VariableForm;
import com.newrol.form.VariablesEnum;
import com.newrol.form.mapper.DocumentoNovedadMapper;
import com.newrol.manager.DocumentoManager;
import com.newrol.manager.DocumentoNovedadManager;
import com.newrol.manager.VariablesManager;
import com.newrol.model.Documento;
import com.newrol.model.DocumentoNovedad;
import com.newrol.services.ServiceDocumento;
import com.newrol.services.ServiceDocumentoNovedad;
import com.newrol.utils.Util;

@Service("documentoNovedadManager")
public class DocumentoNovedadManagerImpl implements DocumentoNovedadManager {

	@Autowired
	ServiceDocumentoNovedad documentoNovedadService;

	@Autowired
	DocumentoManager documentoManager;
	
	@Autowired
	private VariablesManager variablesManager;

	public DocumentoNovedadManagerImpl() {

	}

	protected ServiceDocumentoNovedad getService() {
		return documentoNovedadService;
	}

	protected DocumentoNovedadMapper getMapper() {
		return new DocumentoNovedadMapper();
	}
	private VariableForm getDirectorio (){
		VariableForm variable=variablesManager.getByCodigo(VariablesEnum.DIR_GRABACION_DOCUMENTOS_ASISTENCIAS.getMessage());
		return variable;
	}
	public int saveFile(MultipartFile[] files, int lejano,String[] descripciones) throws IOException {
		int id = 0;
		//Recupero directorio
		VariableForm variable=getDirectorio();
        int count =0;
		for (MultipartFile file: files) {           
	      
			
			String fileName = file.getOriginalFilename();
			
			DocumentoNovedadForm documentoNovedadForm = new DocumentoNovedadForm();
			DocumentoForm documentoForm = new DocumentoForm();
			//Recuperar la descripcion con
			if(descripciones != null && (descripciones.length > 0)) {
				documentoForm.setDescripcion(descripciones[count]);
			}
			
			documentoForm.setNombre(fileName);
			//Se guarda el Documento
			id = documentoManager.saveOrUpdate(documentoForm);

			// Se guarda la relacion con la novedad
			documentoNovedadForm.setIdDocumento(id);
			documentoNovedadForm.setNroNovedad(lejano);
			this.saveOrUpdate(documentoNovedadForm);
			
			//Se guarda el archivo en Disco

			try {
				byte[] bytes = file.getBytes();
				// Path path = Paths.get(UPLOADED_FOLDER + "/" + id + fileName);
				Path path = Paths.get(variable.getValor() + "/" + id + fileName);

				Files.write(path, bytes);
			} catch (IOException e) {
				e.printStackTrace();
			}
			count ++;
	    }
		

		return id;
	}

	@Override
	public DocumentoNovedadForm getById(int numero) {
		return getMapper().getForm(documentoNovedadService.findById(numero));
	}

	@Override
	public int saveOrUpdate(DocumentoNovedadForm documento) {
		DocumentoNovedad entidad = getMapper().getEntidad(documento);
		documentoNovedadService.saveOrUpdate(entidad);
		return entidad.getId();
	}

	@Override
	public int saveManual(DocumentoNovedadForm doc) {
		DocumentoNovedad entidad = getMapper().getEntidad(doc);
		documentoNovedadService.saveManual(entidad);
		return entidad.getId();
	}

	@Override
	public List<DocumentoNovedadForm> getAll() {
		List<DocumentoNovedad> lista = documentoNovedadService.getAll();
		return getMapper().getFormList(lista);
	}

	@Override
	public List<DocumentoNovedadForm> getByNumeroNovedad(Integer numeroNovedad) {
		return getMapper().getFormList(documentoNovedadService.findByNumeroNovedad(numeroNovedad));
	}

	@Override
	public void delete(DocumentoNovedadForm doc) {
		DocumentoNovedad entidad = getMapper().getEntidad(doc);
		documentoNovedadService.delete(entidad);

	}

	public void deleteFile(String fileName,String directorio) throws IOException {
		Path path = Paths.get(directorio + "/" + fileName);
		Files.delete(path);

	}
    public void deleteDocumentoNovedad (List<Integer> ids){
		VariableForm variable=getDirectorio();

		for (Integer id: ids) {   
			DocumentoNovedadForm entidad = getMapper().getForm(documentoNovedadService.findByNumeroDocumento(id));
			delete(entidad);

			try {
				String nombreArchivoCompleto=id+entidad.getNombreDocumento() ;
				deleteFile(nombreArchivoCompleto,variable.getValor());
				
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}        

    }
	public ServiceDocumentoNovedad getDocumentoNovedadService() {
		return documentoNovedadService;
	}

	public void setDocumentoNovedadService(ServiceDocumentoNovedad documentoNovedadService) {
		this.documentoNovedadService = documentoNovedadService;
	}

	public DocumentoManager getDocumentoManager() {
		return documentoManager;
	}

	public void setDocumentoManager(DocumentoManager documentoManager) {
		this.documentoManager = documentoManager;
	}

	@Override
	public Boolean tieneDocumentos(int numNovedad) {
		return documentoNovedadService.tieneDocumentos(numNovedad);
	}

}