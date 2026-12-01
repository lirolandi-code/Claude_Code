package com.newrol.controller;


import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.newrol.form.DataView;
import com.newrol.form.RowSelected;
import com.newrol.form.VariableForm;
import com.newrol.form.VariablesEnum;
import com.newrol.manager.DocumentoNovedadManager;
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
public class DocumentoNovedadController extends GeneralOperationsController{
	

	
	@Autowired
	private DocumentoNovedadManager documentoNovedadManager;
	
	@Autowired
	private VariablesManager variablesManager;
	
	@RequestMapping(value="documentoNovedad/{sessionId}/{documentoId}", method = RequestMethod.POST)
    public @ResponseBody DataView UploadFile(@RequestParam("files") MultipartFile[] files,@RequestParam("descripciones") String[] descripciones,@PathVariable("documentoId") String documentoId) throws NumberFormatException, IOException {
		
		
		int id = documentoNovedadManager.saveFile(files,Integer.parseInt(documentoId),descripciones);
		
		DataView res= new DataView();
		JSONObject respuesta=new JSONObject();
		respuesta.put("listadoDocumentos", documentoNovedadManager.getByNumeroNovedad(Integer.parseInt(documentoId)));
		res.addResponse(respuesta);
		return res;
    }
	@RequestMapping(value="documentoNovedadEliminar/{sessionId}", method = RequestMethod.POST)	
	public @ResponseBody DataView eliminarDocumentos(@RequestBody List<Integer> ids,@PathVariable("sessionId") String sessionId) {
		DataView res= new DataView();
		documentoNovedadManager.deleteDocumentoNovedad(ids);
		return res;
	}

	@RequestMapping(value="documentoNovedad/file/download/{sessionId}", method = RequestMethod.GET)
    public void downloadFile(HttpServletRequest request, HttpServletResponse response, @PathVariable("sessionId") String sessionId, String fileName) throws IOException {
		final int BUFFER_SIZE = 4096;
		// get absolute path of the application
		ServletContext sc = request.getSession().getServletContext();
        String UPLOADED_FOLDER = sc.getRealPath("/WEB-INF/uploadedFiles");
        
        String filePath = UPLOADED_FOLDER + "/" + fileName;
		VariableForm variable=variablesManager.getByCodigo(VariablesEnum.DIR_GRABACION_DOCUMENTOS_ASISTENCIAS.getMessage());

        filePath =variable.getValor()+ "/" + fileName;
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
}
