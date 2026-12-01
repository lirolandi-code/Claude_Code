package com.newrol.manager.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.newrol.form.DocumentoForm;
import com.newrol.form.DocumentoNovedadForm;
import com.newrol.form.FotoForm;
import com.newrol.form.LegajoFotoForm;
import com.newrol.form.NovedadPatologiaForm;
import com.newrol.form.VariableForm;
import com.newrol.form.VariablesEnum;
import com.newrol.form.mapper.NovedadPatologiaMapper;
import com.newrol.manager.DocumentoManager;
import com.newrol.manager.NovedadPatologiaManager;
import com.newrol.manager.VariablesManager;
import com.newrol.model.NovedadPatologia;
import com.newrol.services.ServiceNovedadPatologia;
import com.newrol.utils.Util;

@Service("novedadPatologiaManager")
public class NovedadPatologiaManagerImpl implements NovedadPatologiaManager {

	@Autowired
	ServiceNovedadPatologia novedadPatologiaService;

	@Autowired
	DocumentoManager documentoManager;
	
	@Autowired
	private VariablesManager variablesManager;

	
	private VariableForm getDirectorio (){
		VariableForm variable=variablesManager.getByCodigo(VariablesEnum.DIR_GRABACION_DOCUMENTOS_PATOLOGIAS.getMessage());
		return variable;
	}
	protected ServiceNovedadPatologia getService() {
		return novedadPatologiaService;
	}

	protected NovedadPatologiaMapper getMapper() {
		return new NovedadPatologiaMapper();
	}

	@Override
	public NovedadPatologiaForm getById(int numero) {
		return getMapper().getForm(novedadPatologiaService.findById(numero));
	}

	@Override
	public NovedadPatologiaForm getByNroNovedad(Integer nronovedad) {
		return getMapper().getForm(novedadPatologiaService.findByNroNovedad(nronovedad));
	}

	@Override
	public List<NovedadPatologiaForm> getAll() {
		List<NovedadPatologia> lista = novedadPatologiaService.getAll();
		return getMapper().getFormList(lista);
	}

	@Override
	/*  Lo que hago aca es lo siguiente,si el id que me llega es 0,significa que es un registro nuevo entonces se guarda
	 *  Si no es cero,se pregunta si el id de Documento que viene es nulo,esto es cuando no subio ningun documento o cuando el documento se cambio.
	 *  Si no es nulo,osea la persona edito cualquier otro campo inclusive podria ser la descripcion del documento.
	 *  En este ultimo caso por si edito la descripcion,se edita la descripcion del documento.
	 *  Tambien,si el id no es 0,o sea se esta editando,se recupera la entidad verdadera y se setean todos los campos ,menos el Documento por si viene nulo
	 *  Ya que si lo seteamos en nulo,luego el metodo que se encarga de subir el documento,al querer borrar el documento viejo,se encuentra que esta
	 *  NovedadPatologia tienen un documento nulo
	 * (non-Javadoc)
	 * @see com.newrol.manager.NovedadPatologiaManager#saveOrUpdate(com.newrol.form.NovedadPatologiaForm)
	 */
	public NovedadPatologia saveOrUpdate(NovedadPatologiaForm novedadPatologia) {
		
		NovedadPatologia novedadPatologiaEntidad;
		if (novedadPatologia.getId()==0){
			 novedadPatologiaEntidad=getMapper().getEntidad(novedadPatologia);
			novedadPatologiaService.saveOrUpdate(novedadPatologiaEntidad);

		}else{
			novedadPatologiaEntidad=novedadPatologiaService.findByNroNovedad(novedadPatologia.getNronovedad());

			//Se actualiza la descripcion del documento
			if(novedadPatologia.getIdDocumento() != null){
				DocumentoForm documento=documentoManager.getById(novedadPatologiaEntidad.getDocumento().getId());
				documento.setDescripcion(novedadPatologia.getDescripcionDocumento());
				documentoManager.saveOrUpdate(documento);
			}
			novedadPatologiaEntidad.setObservacion(novedadPatologia.getObservacion());
			novedadPatologiaEntidad.getPatologia().setId(novedadPatologia.getIdPatologia());
			novedadPatologiaService.saveOrUpdate(novedadPatologiaEntidad);

		}

		return novedadPatologiaEntidad;

	}
	@Override
	//Se debe hacer este metodo,porque cuando se actualiza la info de la NovedadPatologia,si usamos el metodo normal saveOrUpdate,
	//Va a querer actualizar datos del documento,como la descripcion.Esto solo es necesario en el momento que se edita una patologia,y se edita la
	//descripcion.
	public NovedadPatologia saveOrUpdateFromDocumentoPatologia(NovedadPatologiaForm novedadPatologia) {
		NovedadPatologia novedadPatologiaEntidad=getMapper().getEntidad(novedadPatologia);
		novedadPatologiaService.saveOrUpdate(novedadPatologiaEntidad);
		return novedadPatologiaEntidad;

	}

	public NovedadPatologiaForm saveFile(MultipartFile file, int id, String descripcion) throws IOException {
		int idDocumento = 0;
		String fileName = file.getOriginalFilename();
		VariableForm variable =getDirectorio();
		NovedadPatologiaForm novedadPatologiaForm = getById(id);


		// Una nueva entrada de documento
		if (novedadPatologiaForm.getIdDocumento() == null) {
			DocumentoForm documentoForm = new DocumentoForm();

			documentoForm.setNombre(fileName);
			documentoForm.setDescripcion(descripcion);
			idDocumento = documentoManager.saveOrUpdate(documentoForm);

			novedadPatologiaForm.setIdDocumento(idDocumento);

			this.saveOrUpdateFromDocumentoPatologia(novedadPatologiaForm);

		} else {
			// Borro el documento viejo
			try {
				deleteFile(novedadPatologiaForm.getIdDocumento() + novedadPatologiaForm.getNombreDocumento(),variable.getValor());
			} catch (IOException e) {
				System.out.println("No se encontro el documento a borrar");
			}

			// Se actualiza el nombre del documento
			DocumentoForm documentoForm = new DocumentoForm();
			
			documentoForm.setId(novedadPatologiaForm.getIdDocumento());
			documentoForm.setNombre(fileName);
			idDocumento = documentoManager.saveOrUpdate(documentoForm);
			
		}
		//Actualizamos el nombre del documento o tambien,podriamos ir a buscar la entidad nuevamente.Tambien la descripcion
		novedadPatologiaForm.setNombreDocumento(fileName);
		novedadPatologiaForm.setDescripcionDocumento(descripcion);
		// Se guarda el archivo en Disco
		try {
			byte[] bytes = file.getBytes();
			// Path path = Paths.get(UPLOADED_FOLDER + "/" + id + fileName);
			Path path = Paths.get(variable.getValor() + "/" + idDocumento + fileName);

			Files.write(path, bytes);
		} catch (IOException e) {
			e.printStackTrace();
		}
           
		return novedadPatologiaForm;
	}
	
	public void deleteFile(String fileName,String directorio) throws IOException {
		Path path = Paths.get(directorio + "/" + fileName);
		try {
			Files.delete(path);

		} catch (IOException e) {
			e.printStackTrace();

			throw new IOException();
		}
		
	}

	public void deleteFile(int idDocumento,String directorio) throws IOException {
		DocumentoForm documentoForm = new DocumentoForm();
		documentoForm = documentoManager.getById(idDocumento);
		
		try {
			deleteFile(documentoForm.getId() + documentoForm.getNombre(),directorio);

		} catch (IOException e) {
			e.printStackTrace();

			throw new IOException();
		}
		// Le dejamos el nombre en vacio
		documentoForm.setNombre("");
		documentoManager.delete(documentoForm);
	}
	
	@Override
	public void deleteDocumentoPatologia (Integer idDocumento, Integer idNovedadPatologia){
		VariableForm variable=getDirectorio();

		try {
			NovedadPatologiaForm novedadPatologiaForm = getById(idNovedadPatologia);
			novedadPatologiaForm.setIdDocumento(null);
			novedadPatologiaForm.setDescripcionDocumento(null);
			NovedadPatologia novedadPatologiaEntidad=getMapper().getEntidad(novedadPatologiaForm);
			novedadPatologiaService.saveOrUpdate(novedadPatologiaEntidad);
			deleteFile(idDocumento, variable.getValor());
			
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		       

    }
	
	
	
	
}