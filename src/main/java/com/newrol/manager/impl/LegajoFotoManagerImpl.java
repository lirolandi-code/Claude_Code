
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
import com.newrol.form.FotoForm;
import com.newrol.form.LegajoFotoForm;
import com.newrol.form.VariableForm;
import com.newrol.form.VariablesEnum;
import com.newrol.form.mapper.DocumentoNovedadMapper;
import com.newrol.form.mapper.FotoMapper;
import com.newrol.form.mapper.LegajoFotoMapper;
import com.newrol.manager.DocumentoManager;
import com.newrol.manager.DocumentoNovedadManager;
import com.newrol.manager.LegajoFotoManager;
import com.newrol.manager.VariablesManager;
import com.newrol.model.Documento;
import com.newrol.model.DocumentoNovedad;
import com.newrol.model.Foto;
import com.newrol.model.LegajoFoto;
import com.newrol.services.ServiceDocumento;
import com.newrol.services.ServiceDocumentoNovedad;
import com.newrol.services.ServiceFotoLegajo;
import com.newrol.utils.Util;

@Service("legajoFotoManager")
public class LegajoFotoManagerImpl implements LegajoFotoManager {

	@Autowired
	ServiceFotoLegajo legajoFotoService;

	@Autowired
	DocumentoManager documentoManager;
	
	@Autowired
	VariablesManager variablesManager;

	public LegajoFotoManagerImpl() {

	}

	protected ServiceFotoLegajo getService() {
		return legajoFotoService;
	}

	protected LegajoFotoMapper getMapper() {
		return new LegajoFotoMapper();
	}

	public LegajoFotoForm saveFile(MultipartFile file, int legajo) throws IOException {
			int idFoto = 0;
			//Se recupera el directorio para trabajar con imagenes
			VariableForm variable=variablesManager.getByCodigo(VariablesEnum.DIR_GRABACION_FOTOS_LEGAJOS.getMessage());

			String fileName = file.getOriginalFilename();
			
			LegajoFotoForm legajoFotoForm = getByLegajo(legajo);;
			FotoForm fotoForm = new FotoForm();
			
			fotoForm.setNombre(fileName);
			//Una nueva entrada de una Foto
			if(legajoFotoForm.getId()==0){
				//Se guarda la foto
				idFoto = this.saveOrUpdateFoto(fotoForm);

				// Se guarda la relacion con la entidad Foto
				
				legajoFotoForm.setLegajo(legajo);
				legajoFotoForm.setIdFoto(idFoto);

				this.saveOrUpdate(legajoFotoForm);
			}else{
				//Borro la foto vieja
				try{
					deleteFile(legajoFotoForm.getIdFoto() + legajoFotoForm.getNombreDocumento(),variable.getValor());
					

				}
				catch (IOException e) {
					System.out.println("No se encontro la foto a borrar");
					//throw new IOException();
				}
				
				idFoto=legajoFotoForm.getIdFoto();
				//Se actualiza el nombre de la foto
				fotoForm.setId(legajoFotoForm.getIdFoto());
				fotoForm.setNombre(fileName);
				this.saveOrUpdateFoto(fotoForm);
			}

			
			//Se guarda el archivo en Disco

			try {
				byte[] bytes = file.getBytes();
				// Path path = Paths.get(UPLOADED_FOLDER + "/" + id + fileName);

				Path path = Paths.get(variable.getValor()+ "/" + idFoto + fileName);

				Files.write(path, bytes);
			} catch (IOException e) {
				e.printStackTrace();
				throw new IOException();
			}

		return legajoFotoForm;
	}

	@Override
	public LegajoFotoForm getById(int numero) {
		return getMapper().getForm(legajoFotoService.findById(numero));
	}

	@Override
	public int saveOrUpdate(LegajoFotoForm form) {
		LegajoFoto entidad = getMapper().getEntidad(form);
		legajoFotoService.saveOrUpdate(entidad);
		return entidad.getId();
	}


	public int saveOrUpdateFoto(FotoForm form) {
		FotoMapper mapperFoto=new FotoMapper();
		Foto entidad = mapperFoto.getEntidad(form);
		legajoFotoService.saveFoto(entidad);
		return entidad.getId();
	}

	@Override
	public List<LegajoFotoForm> getAll() {
		List<LegajoFoto> lista = legajoFotoService.getAll();
		return getMapper().getFormList(lista);
	}

	@Override
	public LegajoFotoForm getByLegajo(Integer legajo) {
		return getMapper().getForm(legajoFotoService.findByLegajo(legajo));
	}

	@Override
	public void delete(LegajoFotoForm form) {
		LegajoFoto entidad = getMapper().getEntidad(form);
		legajoFotoService.delete(entidad);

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
	/*
    public void deleteFotoLegajo (List<Integer> ids){

		for (Integer id: ids) {   
			LegajoFotoForm entidad = this.getById(id);
			delete(entidad);

			try {
				String nombreArchivoCompleto=entidad.getNombreDocumento()+ id;
				deleteFile(nombreArchivoCompleto);
				
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}        

    }*/


	public ServiceFotoLegajo getLegajoFotoService() {
		return legajoFotoService;
	}

	public void setLegajoFotoService(ServiceFotoLegajo legajoFotoService) {
		this.legajoFotoService = legajoFotoService;
	}

	public DocumentoManager getDocumentoManager() {
		return documentoManager;
	}

	public void setDocumentoManager(DocumentoManager documentoManager) {
		this.documentoManager = documentoManager;
	}

	public VariablesManager getVariablesManager() {
		return variablesManager;
	}

	public void setVariablesManager(VariablesManager variablesManager) {
		this.variablesManager = variablesManager;
	}




}