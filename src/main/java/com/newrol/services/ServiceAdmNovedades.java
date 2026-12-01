package com.newrol.services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import javax.servlet.ServletContext;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import com.newrol.exceptions.ConnectorException;
import com.newrol.form.DataView;
import com.newrol.form.DocumentoForm;
import com.newrol.form.DocumentoNovedadForm;
import com.newrol.form.GapDinamico;
import com.newrol.form.GapFormField;
import com.newrol.form.PaginateType;
import com.newrol.form.RowSelected;
import com.newrol.form.RowSelectedWithFields;
import com.newrol.form.Search;
import com.newrol.form.TipoRespuestaEnum;
import com.newrol.interprete.AdmNovedadesInterprete;
import com.newrol.manager.DocumentoManager;
import com.newrol.manager.DocumentoNovedadManager;
import com.newrol.utils.Util;

@Service("serviceAdmNovedades")

public class ServiceAdmNovedades extends ServicesBase {
	@Autowired
	private AdmNovedadesInterprete interprete;

	@Autowired
	private DocumentoManager documentoManager;

	@Autowired
	private DocumentoNovedadManager documentoNovedadManager;

	public DataView getListado(String sessionId, GapDinamico field) {
		DataView respuesta = new DataView();
		String screen;

		try {
			screen = doRefresh(sessionId);

			while (interprete.getInterpreteView().isPantallaForCall(screen) == false) {
				if (!interprete.getInterpreteView().isKeyAllowed(screen)) {
					screen = doBackF12(sessionId);

				} else {
					screen = doExit(sessionId);
				}

				DataView hasError = interprete.getInterpreteView().hasSesionError(screen);

				if (hasError != null) {
					return hasError;
				}
			}

			String callTestForm = interprete.getInterpreteCom().getCallDinamico(sessionId, field.getCall());
			screen = doEnviar(callTestForm);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListado(screen, false);

		Integer cantidadNovedades = ((ArrayList) ((JSONObject) respuesta.getResponse().get("values")).get("list"))
				.size();

		for (int i = 0; i < cantidadNovedades; i++) {
			String nroNovedad = (String) ((JSONObject) ((JSONObject) ((JSONArray) ((JSONObject) respuesta.getResponse()
					.get("values")).get("list")).get(i)).get(7)).get("text");
			
			((JSONObject) ((JSONArray) ((JSONObject) respuesta.getResponse().get("values")).get("list")).get(i)).put("tieneDocumentos", documentoNovedadManager.tieneDocumentos(Integer.parseInt(nroNovedad.trim())));

		}

		return respuesta;
	}

	public DataView getError(String ex) {
		DataView modelView = new DataView();
		modelView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
		modelView.setError(ex);

		return modelView;
	}

	public DataView getConsultaNovedades(String sessionId, RowSelected row) {
		DataView respuesta = new DataView();

		String screen = "";
		List<DocumentoNovedadForm> documentoNovedad;
		try {
			String callTestForm = interprete.getInterpreteCom().getVisualizar(sessionId, row);
			screen = doEnviar(callTestForm);

		} catch (ConnectorException e) {
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getFormConsultaVisualizar(screen);
		// De esta manera tengo que obtener la NOVEDAD con la que se esta
		// trabajando.Deberia siempre venir en el mismo lugar
		String nroNovedad = (String) ((JSONObject) ((JSONObject) ((JSONArray) ((JSONObject) respuesta.getResponse()
				.get("values")).get("list")).get(1)).get(3)).get("text");
		
		documentoNovedad = documentoNovedadManager.getByNumeroNovedad(Integer.parseInt(nroNovedad.trim()));
		respuesta.getResponse().put("documentos", documentoNovedad);

		return respuesta;
	}

	public DataView getPrincipalPaginate(String sessionId, String paginateType) {
		DataView respuesta = new DataView();
		String screen = "";
		String call = "";
		
		try {
			if (paginateType.equals(PaginateType.Next.getMessage())) {
				call = interprete.getInterpreteCom().getPrincipalPaginateNext(sessionId);

			} else {
				call = interprete.getInterpreteCom().getPrincipalPaginatePrev(sessionId);
			}
			screen = doEnviar(call);
		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListado(screen, false);
		
		Integer cantidadNovedades = ((ArrayList) ((JSONObject) respuesta.getResponse().get("values")).get("list"))
				.size();

		for (int i = 0; i < cantidadNovedades; i++) {
			String nroNovedad = (String) ((JSONObject) ((JSONObject) ((JSONArray) ((JSONObject) respuesta.getResponse()
					.get("values")).get("list")).get(i)).get(7)).get("text");
			
			((JSONObject) ((JSONArray) ((JSONObject) respuesta.getResponse().get("values")).get("list")).get(i)).put("tieneDocumentos", documentoNovedadManager.tieneDocumentos(Integer.parseInt(nroNovedad.trim())));

		}

		return respuesta;
	}

	public DataView getLookupAdmNovedades(String sessionId, RowSelectedWithFields row) {
		DataView respuesta = new DataView();
		String screen = "";
		String call = interprete.getInterpreteCom().getAdmNovedadesLookUp(sessionId, row);
		try {
			screen = doEnviar(call);
		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoLookup(screen);
		return respuesta;
	}
	
	public DataView doReturnF12(String sessionId) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String screen = "";
		try {

			screen = doBackF12(sessionId);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}
		
		respuesta = interprete.getInterpreteView().getListado(screen, false);

		Integer cantidadNovedades = ((ArrayList) ((JSONObject) respuesta.getResponse().get("values")).get("list"))
				.size();

		for (int i = 0; i < cantidadNovedades; i++) {
			String nroNovedad = (String) ((JSONObject) ((JSONObject) ((JSONArray) ((JSONObject) respuesta.getResponse()
					.get("values")).get("list")).get(i)).get(7)).get("text");
			
			((JSONObject) ((JSONArray) ((JSONObject) respuesta.getResponse().get("values")).get("list")).get(i)).put("tieneDocumentos", documentoNovedadManager.tieneDocumentos(Integer.parseInt(nroNovedad.trim())));

		}

		return respuesta;
	}
	
	public DataView getSearchAdmNovedades(String sessionId, RowSelectedWithFields row) {
		// TODO Auto-generated method stub
		// Ejecuto un enter
		DataView modelView = null;
		String screen = "";
		
		String result = interprete.getInterpreteCom().doSearchWithFields(sessionId, row);
		try {
			screen = doEnviar(result);
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}
		modelView = interprete.getInterpreteView().getFieldsStructure(screen);
		
		//chequeo que lleguen resultados 
		JSONObject primerObject = (JSONObject) ((ArrayList) ((JSONObject) modelView.getResponse().get("values")).get("list")).get(0);
		Long primerCursorY = (Long) ((JSONObject) primerObject.get(0)).get("cursorY");		
		if(primerCursorY != 1){
			Integer cantidadNovedades = ((ArrayList) ((JSONObject) modelView.getResponse().get("values")).get("list"))
					.size();

			for (int i = 0; i < cantidadNovedades; i++) {
				String nroNovedad = (String) ((JSONObject) ((JSONObject) ((JSONArray) ((JSONObject) modelView.getResponse()
						.get("values")).get("list")).get(i)).get(7)).get("text");
				
				((JSONObject) ((JSONArray) ((JSONObject) modelView.getResponse().get("values")).get("list")).get(i)).put("tieneDocumentos", documentoNovedadManager.tieneDocumentos(Integer.parseInt(nroNovedad.trim())));

			}
		}else{
			modelView.setError("No hay resultados para los filtros seleccionados.");	
		}
		
		return modelView;
	}

	public DataView doActualizarAdmNovedades(String sessionId) {
		DataView modelView = null;
		DataView respuesta = new DataView();
		
		String screen = "";
		try {

			screen = doF5(sessionId);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		modelView = interprete.getInterpreteView().getFieldsStructure(screen);
		
		Integer cantidadNovedades = ((ArrayList) ((JSONObject) modelView.getResponse().get("values")).get("list"))
				.size();

		for (int i = 0; i < cantidadNovedades; i++) {
			String nroNovedad = (String) ((JSONObject) ((JSONObject) ((JSONArray) ((JSONObject) modelView.getResponse()
					.get("values")).get("list")).get(i)).get(7)).get("text");
			
			((JSONObject) ((JSONArray) ((JSONObject) modelView.getResponse().get("values")).get("list")).get(i)).put("tieneDocumentos", documentoNovedadManager.tieneDocumentos(Integer.parseInt(nroNovedad.trim())));

		}

		return modelView;
	}

	public DataView getPrincipalSearch(String sessionId, List<Search> search) {
		// TODO Auto-generated method stub
		// Ejecuto un enter
		DataView modelView = null;
		String result = "";
		
		try {
			result = doSearch(sessionId, search);
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}
		modelView = interprete.getInterpreteView().getFieldsStructure(result);

		Integer cantidadNovedades = ((ArrayList) ((JSONObject) modelView.getResponse().get("values")).get("list"))
				.size();

		for (int i = 0; i < cantidadNovedades; i++) {
			String nroNovedad = (String) ((JSONObject) ((JSONObject) ((JSONArray) ((JSONObject) modelView.getResponse()
					.get("values")).get("list")).get(i)).get(7)).get("text");
			
			((JSONObject) ((JSONArray) ((JSONObject) modelView.getResponse().get("values")).get("list")).get(i)).put("tieneDocumentos", documentoNovedadManager.tieneDocumentos(Integer.parseInt(nroNovedad.trim())));

		}
		
		return modelView;
	}

	public DataView getPrincipalLookupSeleccion(String sessionId, RowSelected row) {
		DataView respuesta = new DataView();
		String screen = "";
		String sendEnter = "";
		
		String call = interprete.getInterpreteCom().getPrincipalLookupSeleccion(sessionId, row);
		try {
			screen = doEnviar(call);
			sendEnter = doEnterSeleccionLookupPrincipal(sessionId);
		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getFieldsStructure(sendEnter);
		
		Integer cantidadNovedades = ((ArrayList) ((JSONObject) respuesta.getResponse().get("values")).get("list"))
				.size();

		for (int i = 0; i < cantidadNovedades; i++) {
			String nroNovedad = (String) ((JSONObject) ((JSONObject) ((JSONArray) ((JSONObject) respuesta.getResponse()
					.get("values")).get("list")).get(i)).get(7)).get("text");
			
			((JSONObject) ((JSONArray) ((JSONObject) respuesta.getResponse().get("values")).get("list")).get(i)).put("tieneDocumentos", documentoNovedadManager.tieneDocumentos(Integer.parseInt(nroNovedad.trim())));

		}

		return respuesta;
	}

	public String doEnterSeleccionLookupPrincipal(String sessionId) throws ConnectorException {
		String enter = interprete.getInterpreteCom().getEnterSeleccionLookupPrincipal(sessionId);
		return doEnviar(enter);
	}

	public DataView getAnularPrincipal(String sessionId, RowSelected row) {

		String delteNovedadSinFirmar = interprete.getInterpreteCom().getAnularPrincipal(sessionId, row);
		DataView modelView = null;

		try {
			String response = doEnviar(delteNovedadSinFirmar);

			modelView = getContinueWithF23(sessionId);
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}
		return modelView;
	}

	public DataView getContinueWithF23(String sessionId) {
		// TODO Auto-generated method stub
		// Ejecuto un enter

		DataView modelView = null;
		String enter = "";
		
		try {
			enter = doF23(sessionId);
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}
		
		modelView = interprete.getInterpreteView().getListado(enter, false);
		
		Integer cantidadNovedades = ((ArrayList) ((JSONObject) modelView.getResponse().get("values")).get("list"))
				.size();

		for (int i = 0; i < cantidadNovedades; i++) {
			String nroNovedad = (String) ((JSONObject) ((JSONObject) ((JSONArray) ((JSONObject) modelView.getResponse()
					.get("values")).get("list")).get(i)).get(7)).get("text");
			
			((JSONObject) ((JSONArray) ((JSONObject) modelView.getResponse().get("values")).get("list")).get(i)).put("tieneDocumentos", documentoNovedadManager.tieneDocumentos(Integer.parseInt(nroNovedad.trim())));

		}

		
		return modelView;
	}

	public DataView getJustificarPrincipal(String sessionId, RowSelected row) {

		String delteNovedadSinFirmar = interprete.getInterpreteCom().getJustificarPrincipal(sessionId, row);
		DataView modelView = null;
		
		String response;
		try {
			response = doEnviar(delteNovedadSinFirmar);

		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}
		modelView = interprete.getInterpreteView().getListado(response, false);
		
		Integer cantidadNovedades = ((ArrayList) ((JSONObject) modelView.getResponse().get("values")).get("list"))
				.size();

		for (int i = 0; i < cantidadNovedades; i++) {
			String nroNovedad = (String) ((JSONObject) ((JSONObject) ((JSONArray) ((JSONObject) modelView.getResponse()
					.get("values")).get("list")).get(i)).get(7)).get("text");
			
			((JSONObject) ((JSONArray) ((JSONObject) modelView.getResponse().get("values")).get("list")).get(i)).put("tieneDocumentos", documentoNovedadManager.tieneDocumentos(Integer.parseInt(nroNovedad.trim())));

		}

		return modelView;
	}

	public DataView getInjustificarPrincipal(String sessionId, RowSelected row) {

		String delteNovedadSinFirmar = interprete.getInterpreteCom().getInjustificarPrincipal(sessionId, row);
		DataView modelView = null;
		
		String response;
		try {
			response = doEnviar(delteNovedadSinFirmar);

		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}
		
		modelView = interprete.getInterpreteView().getListado(response, false);
		
		Integer cantidadNovedades = ((ArrayList) ((JSONObject) modelView.getResponse().get("values")).get("list"))
				.size();

		for (int i = 0; i < cantidadNovedades; i++) {
			String nroNovedad = (String) ((JSONObject) ((JSONObject) ((JSONArray) ((JSONObject) modelView.getResponse()
					.get("values")).get("list")).get(i)).get(7)).get("text");
			
			((JSONObject) ((JSONArray) ((JSONObject) modelView.getResponse().get("values")).get("list")).get(i)).put("tieneDocumentos", documentoNovedadManager.tieneDocumentos(Integer.parseInt(nroNovedad.trim())));

		}

		return modelView;
	}

	public DataView getPrincipalLookupSearch(String sessionId, List<Search> search) {
		DataView modelView = null;
		String result = "";
		try {
			result = doSearch(sessionId, search);
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}
		modelView = interprete.getInterpreteView().getListadoLookup(result);

		return modelView;
	}

}