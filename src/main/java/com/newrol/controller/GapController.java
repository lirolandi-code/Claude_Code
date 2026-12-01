package com.newrol.controller;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.List;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import com.newrol.form.DataView;
import com.newrol.form.GapDinamico;
import com.newrol.form.GapFormField;
import com.newrol.form.Login;
import com.newrol.form.NovedadPatologiaForm;
import com.newrol.form.RowSelected;
import com.newrol.form.RowSelectedWithFields;
import com.newrol.form.Search;
import com.newrol.form.VariableForm;
import com.newrol.form.VariablesEnum;
import com.newrol.manager.LegajoFotoManager;
import com.newrol.manager.VariablesManager;
import com.newrol.services.ServiceGap;
import com.newrol.services.ServiceNovedades;
import com.newrol.utils.Util;

@Controller
public class GapController extends GeneralOperationsController{
	
	@Autowired
	private ServiceGap service;
	
	@Autowired
	private VariablesManager variablesManager;

	@RequestMapping(value = "/gap/principal/deleteMultiple/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getDeleteAll(@RequestBody List<RowSelected> list,@PathVariable("sessionId") String sessionId) {
		
		DataView responseNovedadesSinFirmar=service.getDeleteMultiple(sessionId,list);
		return responseNovedadesSinFirmar;
	}
	@RequestMapping(value = "/gap/principal/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getPantallaPrincipal(@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getFirstScreen(sessionId);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/gap/principal/delete/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getFirmaNovedadesForDelete(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		
		DataView data=service.getDeletePrincipal(sessionId,row);
		return data;
	}
	@RequestMapping(value = "/gap/principal/anular/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getAnular(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		
		DataView data=service.getAnularPrincipal(sessionId,row);
		return data;
	}
	@RequestMapping(value = "/gap/principal/justificar/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getJustificar(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		
		DataView data=service.getJustificarPrincipal(sessionId,row);
		return data;
	}
	@RequestMapping(value = "/gap/principal/injustificar/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getInjustificar(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		
		DataView data=service.getInjustificarPrincipal(sessionId,row);
		return data;
	}
	@RequestMapping(value = "/gap/principal/situar/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getSituar(@RequestBody Search search,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getSituar(sessionId,search.getValue());
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/gap/principal/seleccion/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getPrincipalSeleccion(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getPrincipalSeleccion(sessionId,row);

		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	
	@RequestMapping(value="gap/principal/file/borrar/{sessionId}/{documentoId}", method = RequestMethod.POST)
    public @ResponseBody DataView deleteFile(@PathVariable("sessionId") String sessionId,@PathVariable("documentoId") String documentoId) throws NumberFormatException, IOException {
		VariableForm variable=variablesManager.getByCodigo(VariablesEnum.DIR_GRABACION_DOCUMENTOS.getMessage());
		DataView res= new DataView();
		try{
			service.deleteFile(Integer.parseInt(documentoId),variable.getValor());

		}catch(IOException e) { 
           res.setError("Hubo un problema guardando el archivo");
           res.setTypeResponse("error");
        } 

		return res;
    }
	@RequestMapping(value="gap/principal/file/{sessionId}/{documentoId}", method = RequestMethod.POST)
    public @ResponseBody DataView UploadFile(MultipartHttpServletRequest request,HttpServletResponse response,@PathVariable("documentoId") String documentoId) throws NumberFormatException, IOException {
		//HashMap mapa = (HashMap) request.getParameterMap();
		int id;
		DataView res= new DataView();
		try{
		   id = service.saveFile(request,Integer.parseInt(documentoId));
			res.setResponseString(Integer.toString(id));

		}catch(IOException e) { 
           res.setError("Hubo un problema guardando el archivo");
           res.setTypeResponse("error");
        } 

		return res;
    }
	
	@RequestMapping(value="gap/principal/file/{sessionId}", method = RequestMethod.GET)
    public void downloadFile(HttpServletRequest request, HttpServletResponse response, @PathVariable("sessionId") String sessionId, String fileName) throws IOException {
		final int BUFFER_SIZE = 4096;
		VariableForm variable=variablesManager.getByCodigo(VariablesEnum.DIR_GRABACION_DOCUMENTOS.getMessage());

		// get absolute path of the application
		ServletContext sc = request.getSession().getServletContext();
        
        String filePath = variable.getValor()+ "/" + fileName;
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
	
	@RequestMapping(value = "/gap/formulario/siguiente/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getGapNext(@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getNextGapForm(sessionId);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/gap/formulario/siguiente/save/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getGapSaveNext(@RequestBody List<GapFormField> fields,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getNextSaveGapForm(sessionId,fields);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/gap/dinamico/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getCallDinamico(@RequestBody GapDinamico field,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getCallDinamico(sessionId,field);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		
		return response;
	}
	@RequestMapping(value = "/gap/historia/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getHistoria(@RequestBody List<GapFormField> fields,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getHistoria(sessionId,fields);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/gap/historiaVisualizar/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getHistoriaVisualizar(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getHistoriaVisualizar(sessionId, row);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/gap/visualizarNext/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getVisualizarNext(@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getVisualizarNext(sessionId);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/gap/visualizarBack/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getVisualizarBack(@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getVisualizarBack(sessionId);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/gap/dinamicoBusqueda/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getCallDinamicoBusqueda(@RequestBody GapDinamico field,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getCallDinamicoBusqueda(sessionId,field);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/gap/dinamicoReporte/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getCallDinamicoReporte(@RequestBody GapDinamico field,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getCallDinamicoReporte(sessionId,field);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/gap/formulario/save/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView saveForm(@RequestBody List<GapFormField> fields,@PathVariable("sessionId") String sessionId) {
		
		//DataView response=service.saveForm(sessionId);
		DataView response=service.getNextSaveGapForm(sessionId,fields);

		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/gap/principal/lookup/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getPrincipalLookup(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getLookup(sessionId,row);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	
	@RequestMapping(value = "/gap/form/list/seleccion/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getFormListSeleccion(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getFormListSeleccion(sessionId,row);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/gap/principal/lookup/paginate/{paginateType}/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getLookupPaginate(@PathVariable("sessionId") String sessionId,@PathVariable("paginateType") String paginateType) {
		
		DataView response=service.getLookupPaginate(sessionId,paginateType);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/gap/principal/lookup/search/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getPrincipalLookupSearch(@RequestBody List<Search> search,@PathVariable("sessionId") String sessionId) {
		
		DataView searchResponse=service.getPrincipalLookupSearch(sessionId,search);
		return searchResponse;
	}
	@RequestMapping(value = "/gap/principal/paginate/{paginateType}/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getPrincipalPaginate(@PathVariable("sessionId") String sessionId,@PathVariable("paginateType") String paginateType) {
		
		DataView response=service.getPrincipalPaginate(sessionId,paginateType);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/gap/principal/lookup/prev/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getLookupPrev(@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getLookupPrev(sessionId);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/gap/principal/lookup/situar/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getPrincipalLoockupSituar(@RequestBody Search search,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getPrincipalLoockupSituar(sessionId,search.getValue());
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/gap/principal/lookup/seleccion/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getPrincipalLookupSeleccion(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getPrincipalLookupSeleccion(sessionId,row);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/gap/form/lookup/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getFormFieldLookup(@RequestBody RowSelected row,@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getLookupFields(sessionId,row);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/gap/form/back/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getBackForm(@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getBackForm(sessionId);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/gap/form/omitir/{sessionId}", method = RequestMethod.POST)
		public @ResponseBody DataView getOmitir(@RequestBody List<GapFormField> fields,@PathVariable("sessionId") String sessionId) {

		DataView response=service.getOmitir(sessionId,fields);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/gap/alta/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView alta(@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.getAlta(sessionId);
		//Si no hubo ningun error,seteo la pantalla donde me encuentro
		return response;
	}
	@RequestMapping(value = "/gap/return/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView returnWithF12(@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.doReturnF12(sessionId);
		return response;
	}
	@RequestMapping(value = "/gap/principal/search/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView getPrincipalSearch(@RequestBody List<Search> search,@PathVariable("sessionId") String sessionId) {
		
		DataView searchResponse=service.getPrincipalSearch(sessionId,search);
		return searchResponse;
	}
	@RequestMapping(value = "/gap/iframeConnect/{call}/{sessionId}", method = RequestMethod.GET)
	public @ResponseBody DataView getIframeConnect(@PathVariable("call") String call,@PathVariable("sessionId") String sessionId) {
		GapDinamico callDinamico=new GapDinamico();
		callDinamico.setCall(call);
		DataView response=service.getCallDinamicoIframe(sessionId,callDinamico);
		response.setSessionId(sessionId);

		return response;
	}
	@RequestMapping(value = "/gap/volverPrincipal/{sessionId}", method = RequestMethod.POST)
	public @ResponseBody DataView volverPrincipal(@PathVariable("sessionId") String sessionId) {
		
		DataView response=service.gotToGapFirstScreen(sessionId);
		return response;
	}
}
