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
import com.newrol.form.NovedadPatologiaForm;
import com.newrol.form.RowSelected;
import com.newrol.form.VariableForm;
import com.newrol.form.VariablesEnum;
import com.newrol.manager.DocumentoManager;
import com.newrol.manager.DocumentoNovedadManager;
import com.newrol.manager.NovedadPatologiaManager;
import com.newrol.manager.VariablesManager;
import com.newrol.utils.Util;

/**
 * Menu Controller
 * 
 * Author:Belasoft
 * 
 * Esta clase manejara las operaciones de Documento Patologia.
 */
@Controller
public class DocumentoPatologiaController extends GeneralOperationsController {

	@Autowired
	private NovedadPatologiaManager novedadPatologiaManager;

	@Autowired
	private VariablesManager variablesManager;

	
	@RequestMapping(value="documentoPatologia/{patologia}", method = RequestMethod.POST)
    public @ResponseBody NovedadPatologiaForm UploadFile(@RequestParam("file") MultipartFile file,@RequestParam("descripcion") String descripcion, @PathVariable("patologia") String patologia) throws NumberFormatException, IOException {
		
		//Iterator<String> itr = request.getFileNames();
		//MultipartFile file = request.getFile(itr.next());

		return novedadPatologiaManager.saveFile(file, Integer.parseInt(patologia), descripcion);
    }
	@RequestMapping(value="documentoPatologia/file/download/{sessionId}", method = RequestMethod.GET)
    public void downloadFile(HttpServletRequest request, HttpServletResponse response, @PathVariable("sessionId") String sessionId, String fileName) throws IOException {
		final int BUFFER_SIZE = 4096;
		// get absolute path of the application
		ServletContext sc = request.getSession().getServletContext();
		VariableForm variable=variablesManager.getByCodigo(VariablesEnum.DIR_GRABACION_DOCUMENTOS_PATOLOGIAS.getMessage());

        String filePath =  variable.getValor()+ "/" + fileName;
	    // construct the complete absolute path of the file

	    File downloadFile = new File(filePath);
	    FileInputStream inputStream = new FileInputStream(downloadFile);

	    // get MIME type of the file
	    String mimeType = sc.getMimeType(filePath);
	    if (mimeType == null) {
	        // set to binary type if MIME mapping not found
	        mimeType = "application/octet-stream";
	    }
	    System.out.println("MIME type: " + mimeType);

	    // set content attributes for the response
	    response.setContentType(mimeType);
	    response.setContentLength((int) downloadFile.length());

	    // set headers for the response
	    String headerKey = "Content-Disposition";
	    String headerValue = String.format("attachment; filename=\"%s\"",
	            downloadFile.getName());
	    response.setHeader(headerKey, headerValue);

	    // get output stream of the response
	    OutputStream outStream = response.getOutputStream();

	    byte[] buffer = new byte[BUFFER_SIZE];
	    int bytesRead = -1;

	    // write bytes read from the input stream into the output stream
	    while ((bytesRead = inputStream.read(buffer)) != -1) {
	        outStream.write(buffer, 0, bytesRead);
	    }

	    inputStream.close();
	    outStream.close();
    }
	
	@RequestMapping(value="documentoPatologiaEliminar/{sessionId}/{idDocumento}/{idNovedadPatologia}", method = RequestMethod.POST)	
	public @ResponseBody DataView eliminarDocumento(@PathVariable("sessionId") String sessionId, @PathVariable("idDocumento") String idDocumento, @PathVariable("idNovedadPatologia") String idNovedadPatologia) {
		DataView res= new DataView();
		novedadPatologiaManager.deleteDocumentoPatologia(Integer.parseInt(idDocumento), Integer.parseInt(idNovedadPatologia));
		return res;
	}
}
