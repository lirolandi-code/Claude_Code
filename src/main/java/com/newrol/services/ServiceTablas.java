package com.newrol.services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.ParseException;
import java.util.Iterator;
import java.util.List;

import javax.servlet.ServletContext;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import com.newrol.exceptions.ConnectorException;
import com.newrol.form.DataView;
import com.newrol.form.DocumentoForm;
import com.newrol.form.GapDinamico;
import com.newrol.form.GapFormField;
import com.newrol.form.LiquidacionFormField;
import com.newrol.form.PaginateType;
import com.newrol.form.RowSelected;
import com.newrol.form.Search;
import com.newrol.form.TipoRespuestaEnum;
import com.newrol.form.TipoTabConceptoEnum;
import com.newrol.interprete.GapInterprete;
import com.newrol.interprete.TablasInterprete;
import com.newrol.interprete.ConceptosInterprete;
import com.newrol.manager.DocumentoManager;
import com.newrol.utils.Util;

@Service("serviceTablas")

public class ServiceTablas extends ServicesBase {
	@Autowired
	private TablasInterprete interprete;

	public DataView getListadoCrearTabla(String sessionId) {
		DataView respuesta = new DataView();

		String screen = "";
		try {
			String jsonAEnviar = interprete.getInterpreteCom().getSaveF10(sessionId);
			screen = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoTablas(screen);

		return respuesta;

	}

	public DataView getTablasPaginate(String sessionId, String paginateType) {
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
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoTablas(screen);
		return respuesta;
	}

	public DataView getError(String ex) {
		DataView modelView = new DataView();
		modelView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
		modelView.setError(ex);

		return modelView;
	}

	public DataView getNewTabla(String sessionId, List<Search> search) {
		DataView modelView = null;
		String result = "";

		try {
			result = doSearch(sessionId, search);
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());
		}

		modelView = interprete.getInterpreteView().getListadoNuevaTabla(result);

		return modelView;
	}

	public DataView getConfirmarNew(String sessionId, List<LiquidacionFormField> fields) {
		DataView respuesta = new DataView();

		String screen = "";
		try {
			String jsonAEnviar = interprete.getInterpreteCom().getSaveEnter(sessionId, fields);
			screen = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoTablas(screen);
		return respuesta;
	}

	public DataView suprimir(String sessionId, RowSelected row) {
		DataView respuesta = new DataView();
		String respuestaCall;
		
		try {
			String jsonAEnviar = interprete.getInterpreteCom().getTablaSuprimir(sessionId, row);
			respuestaCall = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoTablas(respuestaCall);
		return respuesta;
	}

	public DataView confirm(String sessionId, String nextGo, List<LiquidacionFormField> fields) {
		DataView respuesta = new DataView();
		String respuestaCall;

		try {
			String jsonAEnviar = interprete.getInterpreteCom().getSaveEnter(sessionId, fields);
			respuestaCall = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			return getError(e.getMessage());
		}
		
		switch(nextGo){
			case "newCampos": respuesta = interprete.getInterpreteView().getFormNewTablaCampos(respuestaCall);
				break;
			case "editarLista": respuesta = interprete.getInterpreteView().getListTablaEditar(respuestaCall);
				break;
			
		}
		//respuesta = interprete.getInterpreteView().getListadoTablas(screen);
		return respuesta;
	}

	public DataView getTablasSearch(String sessionId, List<Search> search) {
		DataView modelView = null;
		String result = "";
		try {
			result = doSearch(sessionId, search);
		} catch (ConnectorException ex) {
			DataView error = getError(ex.getMessage());
			return error;
		}
		
		modelView = interprete.getInterpreteView().getListadoTablas(result);
		
		if (modelView.getTypeResponse().equalsIgnoreCase(TipoRespuestaEnum.Error.getMessage())
				&& modelView.getError().equalsIgnoreCase("")) {
			modelView.setError("No se encontro el codigo");
		}
		return modelView;
	}

	public DataView backToList(String sessionId) {
		DataView respuesta = new DataView();

		String screen = "";
		try {

			screen = doBackF12(sessionId);

		} catch (ConnectorException e) {
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoTablas(screen);
		return respuesta;
	}

	public DataView backToFormNew(String sessionId) {
		DataView respuesta = new DataView();

		String screen = "";
		try {

			screen = doBackF12(sessionId);

		} catch (ConnectorException e) {
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoNuevaTabla(screen);
		return respuesta;
	}

	public DataView confirmEnter(String sessionId) {
		DataView respuesta = new DataView();

		String screen = "";
		try {

			screen = doEnter(sessionId);

		} catch (ConnectorException e) {
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoTablas(screen);
		return respuesta;
	}
	
	public DataView confirmDelete(String sessionId) {
		DataView respuesta = new DataView();

		String screen = "";
		try {

			screen = doEnter(sessionId);

		} catch (ConnectorException e) {
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListTablaEditar(screen);
		return respuesta;
	}

	public DataView getListVisualizar(String sessionId, RowSelected row) {
		DataView respuesta = new DataView();
		String respuestaCall;
		
		try {
			String jsonAEnviar = interprete.getInterpreteCom().getTablaVisualizar(sessionId, row);
			respuestaCall = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoVisualizar(respuestaCall);
		return respuesta;
	}

	public DataView getVisualizarPaginate(String sessionId, String paginateType) {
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
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoVisualizar(screen);
		return respuesta;
	}

	public DataView getFormEditar(String sessionId, RowSelected row) {
		DataView respuesta = new DataView();
		String respuestaCall;
		
		try {
			String jsonAEnviar = interprete.getInterpreteCom().getTablaEditar(sessionId, row);
			respuestaCall = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getFormEditar(respuestaCall);
		return respuesta;
	}

	public DataView getEditarPaginate(String sessionId, String paginateType) {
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
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListTablaEditar(screen);
		return respuesta;
	}

	public DataView getEditarSearch(String sessionId, List<Search> search) {
		DataView modelView = null;
		String result = "";
		try {
			result = doSearch(sessionId, search);
		} catch (ConnectorException ex) {
			DataView error = getError(ex.getMessage());
			return error;
		}
		
		modelView = interprete.getInterpreteView().getListTablaEditar(result);
		
		if (modelView.getTypeResponse().equalsIgnoreCase(TipoRespuestaEnum.Error.getMessage())
				&& modelView.getError().equalsIgnoreCase("")) {
			modelView.setError("No se encontro el argumento");
		}
		return modelView;
	}

	public DataView getCambiarArgumento(String sessionId, RowSelected row) {
		DataView respuesta = new DataView();
		String respuestaCall;
		
		try {
			String jsonAEnviar = interprete.getInterpreteCom().getFormCambiarArgumento(sessionId, row);
			respuestaCall = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getFormNewTablaCampos(respuestaCall);
		return respuesta;
	}

	public DataView getNewArgumento(String sessionId, List<Search> newArgumento) {
		DataView modelView = null;
		String result = "";
		
		try {
			String jsonAEnviar = interprete.getInterpreteCom().doNewArgumento(sessionId, newArgumento);
			result = doEnviar(jsonAEnviar);
			
		} catch (ConnectorException ex) {
			DataView error = getError(ex.getMessage());
			return error;
		}
		
		modelView = interprete.getInterpreteView().getFormNewTablaCampos(result);
		
		/*if (modelView.getTypeResponse().equalsIgnoreCase(TipoRespuestaEnum.Error.getMessage())
				&& modelView.getError().equalsIgnoreCase("")) {
			modelView.setError("No se encontro el argumento");
		}*/
		return modelView;
	}

	public DataView getSalir(String sessionId) {
		DataView respuesta = new DataView();

		String screen = "";
		try {

			screen = doExit(sessionId);

		} catch (ConnectorException e) {
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoCodTabla(screen);
		return respuesta;
	}
}