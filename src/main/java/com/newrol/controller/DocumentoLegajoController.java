package com.newrol.controller;


import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Iterator;
import java.util.List;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import com.newrol.form.DataView;
import com.newrol.form.LegajoFotoForm;
import com.newrol.form.RowSelected;
import com.newrol.form.VariableForm;
import com.newrol.form.VariablesEnum;
import com.newrol.manager.DocumentoNovedadManager;
import com.newrol.manager.LegajoFotoManager;
import com.newrol.manager.VariablesManager;
import com.newrol.utils.Util;

/**
 * Menu Controller
 * 
 * Author:Belasoft
 * 
 * Esta clase manejara las operaciones de Documento Novedad.
 */
@Controller
public class DocumentoLegajoController extends GeneralOperationsController{
	

	
	@Autowired
	private LegajoFotoManager legajoFotoManager;
	
	@Autowired
	private VariablesManager variablesManager;
	
	@RequestMapping(value="documentoLegajo/{legajo}", method = RequestMethod.POST)
    public @ResponseBody LegajoFotoForm UploadFile(MultipartHttpServletRequest request,@PathVariable("legajo") String legajo) throws NumberFormatException, IOException {
		
		Iterator<String> itr = request.getFileNames();
		MultipartFile file = request.getFile(itr.next());
		LegajoFotoForm form=null;
		
		try{
			form=legajoFotoManager.saveFile(file,Integer.parseInt(legajo));

		}catch(IOException e) { 
			System.out.println("Error Path");

        } 

		return form;
    }

	@RequestMapping(value="documentoLegajo/{legajo}", method = RequestMethod.GET)
	//El parametro request lo meto aunque no lo use,para que no agarre a este metodo el interceptor
    public @ResponseBody LegajoFotoForm getDatosImagen(HttpServletRequest request,@PathVariable("legajo") String legajo) throws NumberFormatException, IOException {
		
		return legajoFotoManager.getByLegajo(Integer.parseInt(legajo));
    }
	@ResponseBody
	@RequestMapping(value = "documentoLegajo/file/download/{legajo}", 
	        method = RequestMethod.GET)
	public byte[] handler(HttpServletRequest request,@PathVariable("legajo") String legajo){
		// get absolute path of the application
		LegajoFotoForm legajoForm=legajoFotoManager.getByLegajo(Integer.parseInt(legajo));
		VariableForm variable=variablesManager.getByCodigo(VariablesEnum.DIR_GRABACION_FOTOS_LEGAJOS.getMessage());
        String filePath = variable.getValor()+ "/" + legajoForm.getIdFoto()+legajoForm.getNombreDocumento();
        File downloadFile = new File(filePath);
	    FileInputStream inputStream = null;
		try {
			inputStream = new FileInputStream(downloadFile);
		} catch (FileNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	    try {
		    
		    byte[] bytesDeImagen=IOUtils.toByteArray(inputStream);
		    inputStream.close();
			return bytesDeImagen;
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return null;
	}

}
