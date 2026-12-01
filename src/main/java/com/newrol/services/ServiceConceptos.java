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
import com.newrol.interprete.ConceptosInterprete;
import com.newrol.manager.DocumentoManager;
import com.newrol.utils.Util;

@Service("serviceConceptos")

public class ServiceConceptos extends ServicesBase {
	@Autowired
	private ConceptosInterprete interprete;

	public DataView getListadoConceptos(String sessionId) {
		DataView respuesta = new DataView();
		String respuestaCall;
		try {

			respuestaCall = doRefresh(sessionId);

			while (interprete.getInterpreteView().isPantallaForCall(respuestaCall) == false) {

				if (!interprete.getInterpreteView().isKeyAllowed(respuestaCall)) {
					respuestaCall = doBackF12(sessionId);

				} else {
					respuestaCall = doExit(sessionId);
				}

				DataView hasError = interprete.getInterpreteView().hasSesionError(respuestaCall);

				if (hasError != null) {
					hasError.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
					return hasError;
				}

			}
			String jsonAEnviar = interprete.getInterpreteCom().getConceptos(sessionId);
			respuestaCall = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoConceptos(respuestaCall);
		return respuesta;
	}
	
	public DataView getListadoConceptosSalir(String sessionId) {
		DataView respuesta = new DataView();
		String respuestaCall;
		try {

			respuestaCall = doExit(sessionId);
			
			respuestaCall = doExit(sessionId); //Segundo F3
			
			//if(interprete.getInterpreteView().isPantallaForConfirm(respuestaCall) == true){
				respuestaCall = doF1(sessionId);
			//}
				
			DataView hasError = interprete.getInterpreteView().hasSesionError(respuestaCall);

			if (hasError != null) {
				hasError.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
				return hasError;
			}

			
			String jsonAEnviar = interprete.getInterpreteCom().getConceptos(sessionId);
			respuestaCall = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoConceptos(respuestaCall);
		return respuesta;
	}

	public DataView getError(String ex) {
		DataView modelView = new DataView();
		modelView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
		modelView.setError(ex);

		return modelView;
	}

	public DataView getConceptosPaginate(String sessionId, String paginateType) {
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

		respuesta = interprete.getInterpreteView().getListadoConceptos(screen);
		return respuesta;
	}

	public DataView getPrincipalConceptoSearch(String sessionId, List<Search> search) {
		// TODO Auto-generated method stub
		// Ejecuto un enter
		DataView modelView = null;
		String result = "";
		try {
			result = doSearch(sessionId, search);
		} catch (ConnectorException ex) {
			DataView error = getError(ex.getMessage());
			// error.setError(error);
			return error;
			// return getError(ex.getMessage());

		}
		// Siempre se manda 1
		Search busqueda = search.get(0);
		if (busqueda.getName().startsWith("Posicionar")) {
			modelView = interprete.getInterpreteView().getListadoConceptos(result);

		} else {
			modelView = interprete.getInterpreteView().getListadoConceptos(result);

		}
		if (modelView.getTypeResponse().equalsIgnoreCase(TipoRespuestaEnum.Error.getMessage())
				&& modelView.getError().equalsIgnoreCase("")) {
			modelView.setError("No se encontro el codigo");
		}
		return modelView;
	}

	public DataView getNewConcepto(String sessionId, List<Search> search) {
		// TODO Auto-generated method stub
		// Ejecuto un enter
		DataView modelView = null;
		String result = "";
		try {
			result = doSearch(sessionId, search);
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}

		modelView = interprete.getInterpreteView().getListadoNuevoConceptos(result);

		return modelView;
	}

	public DataView getCopyConcepto(String sessionId, RowSelected row) {
		DataView respuesta = new DataView();
		String respuestaCall;
		try {

			String jsonAEnviar = interprete.getInterpreteCom().getConceptoCopiar(sessionId, row);
			respuestaCall = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getFieldsCopiar(respuestaCall);
		return respuesta;
	}

	public DataView setCopyConcepto(String sessionId, List<LiquidacionFormField> fields) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String screen = "";
		try {
			String jsonAEnviar = interprete.getInterpreteCom().getSave(sessionId, fields);
			screen = doEnviar(jsonAEnviar);
			// screen = doF1(sessionId);
			// screen = doEnter(sessionId);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoConceptos(screen);

		return respuesta;
	}

	public DataView backToListConceptos(String sessionId, String tab) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String screen = "";
		String rescreen = "";
		try {

			screen = doBackF12(sessionId);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		switch (tab) {
		case "DEF":
			respuesta = interprete.getInterpreteView().getListadoNuevoConceptos(screen);
			break;
		case "CAL":
			respuesta = interprete.getInterpreteView().getListadoCalculoConceptos(screen);
			break;
		case "AUT":
			respuesta = interprete.getInterpreteView().getListadoEvaluacionAutomaticaConceptos(screen);
			break;
		case "LIST":
			respuesta = interprete.getInterpreteView().getListadoConceptos(screen);
			break;
		case "MODAL_OPC_CALCULO":
			// de nuevo f12 para volver al listado de calculo
			try {

				rescreen = doBackF12(sessionId);

			} catch (ConnectorException e) {
				// TODO Auto-generated catch block
				return getError(e.getMessage());
			}
			respuesta = interprete.getInterpreteView().getListadoCalculoConceptos(rescreen);
			break;
		case "MODAL_OPC_TRANSFERIR":
			respuesta = interprete.getInterpreteView().getListadoAtributos(screen);
			break;

		case "MODAL_ESTRUCTURAS":
			// de nuevo f12 para volver al listado de calculo
			try {

				rescreen = doBackF12(sessionId);

			} catch (ConnectorException e) {
				// TODO Auto-generated catch block
				return getError(e.getMessage());
			}
			respuesta = interprete.getInterpreteView().getListadoAtributos(rescreen);
			break;
			
		case "MODAL_OPC_TRANSFERIR_ERROR":
			respuesta = interprete.getInterpreteView().getFormOperadoresCalculo(screen);
			break;

		case "MODAL_OPC_TRANSFERIR_CREA_OPERADOR":
			respuesta = interprete.getInterpreteView().getFormOperadoresCalculo(screen);
			break;

		case "MODAL_ESTRUCTURAS_CREA_OPERADOR":
			// de nuevo f12 para volver al listado de calculo
			try {

				rescreen = doBackF12(sessionId);

			} catch (ConnectorException e) {
				// TODO Auto-generated catch block
				return getError(e.getMessage());
			}
			respuesta = interprete.getInterpreteView().getFormOperadoresCalculo(rescreen);
			break;
		}

		return respuesta;

	}

	public DataView getListadoCambiarTipo(String sessionId) {
		DataView respuesta = new DataView();
		String respuestaCall;
		try {
			respuestaCall = doF2(sessionId);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoConceptos(respuestaCall);
		return respuesta;
	}

	public DataView getEditConcepto(String sessionId, RowSelected row) {
		DataView respuesta = new DataView();
		String respuestaCall;
		try {

			String jsonAEnviar = interprete.getInterpreteCom().getConceptoEditar(sessionId, row);
			respuestaCall = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoNuevoConceptos(respuestaCall);
		return respuesta;
	}

	public DataView confirmToList(String sessionId) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String screen = "";
		try {

			screen = doEnter(sessionId);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoConceptos(screen);

		return respuesta;
	}

	public DataView suprimir(String sessionId, RowSelected row) {
		DataView respuesta = new DataView();
		String respuestaCall;
		try {

			String jsonAEnviar = interprete.getInterpreteCom().getConceptosSuprimir(sessionId, row);
			respuestaCall = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoConceptos(respuestaCall);
		return respuesta;
	}

	public DataView siguienteToList(String sessionId, String tab, List<LiquidacionFormField> fields) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String screen = "";
		try {
			String jsonAEnviar = interprete.getInterpreteCom().getSave(sessionId, fields);
			screen = doEnviar(jsonAEnviar);

			// screen = doEnter(sessionId);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		switch (tab) {
			case "DEF":
				respuesta = interprete.getInterpreteView().getListadoNuevoConceptos(screen);
				break;
			case "CAL":
				respuesta = interprete.getInterpreteView().getListadoCalculoConceptos(screen);
				break;
			case "AUT":
				respuesta = interprete.getInterpreteView().getListadoEvaluacionAutomaticaConceptos(screen);
				break;
			case "ATR":
				respuesta = interprete.getInterpreteView().getListadoAtributos(screen);
		}

		return respuesta;
	}

	public DataView actualizarToList(String sessionId, List<LiquidacionFormField> fields) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String screen = "";
		try {
			String jsonAEnviar = interprete.getInterpreteCom().getSaveF1(sessionId, fields);
			screen = doEnviar(jsonAEnviar);

			// screen = doF1(sessionId);
			// screen = doEnter(sessionId);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		if (interprete.getInterpreteView().sigueEnCalculo(screen)) {
			// llamar a parseListado Calculo
			respuesta = interprete.getInterpreteView().getListadoCalculoConceptos(screen);
		} else {
			respuesta = interprete.getInterpreteView().getListadoConceptos(screen);
		}

		return respuesta;
	}

	public DataView validar(String sessionId, List<LiquidacionFormField> fields) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String screen = "";
		try {
			String jsonAEnviar = interprete.getInterpreteCom().getValidar(sessionId, fields);
			screen = doEnviar(jsonAEnviar);

			// screen = doF1(sessionId);
			// screen = doEnter(sessionId);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}
		respuesta = interprete.getInterpreteView().getListadoCalculoConceptos(screen);
		return respuesta;
	}

	public DataView atributosToList(String sessionId, List<LiquidacionFormField> fields) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String screen = "";
		try {
			String jsonAEnviar = interprete.getInterpreteCom().getSaveF10(sessionId, fields);
			screen = doEnviar(jsonAEnviar);
			// screen = doF10(sessionId);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoAtributos(screen);

		return respuesta;
	}
	
	public DataView atributosAutomaticaToList(String sessionId, List<LiquidacionFormField> fields) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String screen = "";
		try {
			String jsonAEnviar = interprete.getInterpreteCom().getSaveF10(sessionId, fields);
			screen = doEnviar(jsonAEnviar);
			// screen = doF10(sessionId);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoEvaluacionAutomaticaConceptos(screen);

		return respuesta;
	}

	public DataView opcionesCalculoToList(String sessionId, List<LiquidacionFormField> selected,
			List<LiquidacionFormField> fields, String opcion) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String screen = "";
		try {
			String jsonAEnviar = interprete.getInterpreteCom().getSaveF4WithFields(sessionId, fields, selected);
			screen = doEnviar(jsonAEnviar);

			// envio la opcion seleccionada
			jsonAEnviar = interprete.getInterpreteCom().getSaveTipoOperador(sessionId, opcion);
			screen = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		if (opcion.equals("4")) {
			respuesta = interprete.getInterpreteView().getListadoOperadoresCalculoOp4(screen);
		} else {
			respuesta = interprete.getInterpreteView().getListadoOperadoresCalculo(screen);
		}

		return respuesta;
	}

	public DataView setOperadorCalculo(String sessionId, List<LiquidacionFormField> fields) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String screen = "";
		try {
			String jsonAEnviar = interprete.getInterpreteCom().getSave(sessionId, fields);
			screen = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoCalculoConceptos(screen);

		return respuesta;
	}

	public DataView getConceptosPaginateOpCalculo4(String sessionId, String paginateType) {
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

		respuesta = interprete.getInterpreteView().getListadoOperadoresCalculoOp4(screen);
		return respuesta;
	}

	public DataView seleccionarOpGrupoValores(String sessionId, String grupo) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String screen = "";
		try {
			String jsonAEnviar = interprete.getInterpreteCom().getSaveGrupoValores(sessionId, grupo);
			screen = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}
		
		respuesta = interprete.getInterpreteView().getListadoOpGrupoValores(screen, grupo);

		return respuesta;
	}
	
	public DataView seleccionarGrupoValoresOpValoresDelSistema(String sessionId, String grupo) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String screen = "";
		try {
			String jsonAEnviar = interprete.getInterpreteCom().getSaveGrupoValores(sessionId, grupo);
			screen = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}
		
		respuesta = interprete.getInterpreteView().getListadoGrupoValoresOpValoresDelSistema(screen);

		return respuesta;
	}

	public DataView setOpGrupoValores(String sessionId, String opcion) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String screen = "";
		try {
			String jsonAEnviar = interprete.getInterpreteCom().getSaveOperadorGrupoValores(sessionId, opcion);
			screen = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoCalculoConceptos(screen);

		return respuesta;
	}

	public DataView getConceptosPaginateGrupoValores(String sessionId, String paginateType, String grupo) {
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

		respuesta = interprete.getInterpreteView().getListadoOpGrupoValores(screen, grupo);
		return respuesta;
	}
	
	public DataView getConceptosPaginateGrupoValoresOpValoresDelSistema(String sessionId, String paginateType) {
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

		respuesta = interprete.getInterpreteView().getListadoGrupoValoresOpValoresDelSistema(screen);
		return respuesta;
	}

	public DataView getConceptosPaginateOpCalculo(String sessionId, String paginateType) {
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

		respuesta = interprete.getInterpreteView().getListadoOperadoresCalculoOp(screen);
		return respuesta;
	}

	public DataView getOpcionesTransferir(String sessionId, List<LiquidacionFormField> selected, List<LiquidacionFormField> fields) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String screen = "";
		try {
			//String jsonAEnviar = interprete.getInterpreteCom().getSaveF4WithFields(sessionId, fields, selected);
			String jsonAEnviar = interprete.getInterpreteCom().getSaveF4(sessionId, selected);
			
			screen = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoOpcionesTransferir(screen);

		return respuesta;
	}

	public DataView setOpTransferir(String sessionId, String tab, List<LiquidacionFormField> fields) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String screen = "";
		try {
			String jsonAEnviar = interprete.getInterpreteCom().getSaveOpcionTransferir(sessionId, fields);
			screen = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		Boolean evaluarScreen = interprete.getInterpreteView().evaluarEsLista(screen);

		if (evaluarScreen) {
			respuesta = interprete.getInterpreteView().getListadoOpcionesTransferir(screen);

			if (respuesta.getError() == "" || respuesta.getError() == null) {
				respuesta.setTypeResponse(TipoRespuestaEnum.Fields.getMessage());
			} else {
				respuesta.setError("NO UTILIZADO en Est. ó SOLAMENTE UTILIZADO en Est. de Clave Multipl");
				respuesta.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			}
		} else {
			switch (tab) {
			case "ATR":
				respuesta = interprete.getInterpreteView().getListadoAtributos(screen);
				break;
			case "AUT":
				respuesta = interprete.getInterpreteView().getListadoEvaluacionAutomaticaConceptos(screen);
				break;
			case "CAL":
				respuesta = interprete.getInterpreteView().getFormOperadoresCalculo(screen);
				break;
			}

		}

		return respuesta;
	}

	/*
	 * public DataView getPrincipalLookup(String sessionId, RowSelected row) {
	 * DataView respuesta = new DataView(); String screen = ""; String call =
	 * interprete.getInterpreteCom().getPrincipalLookUp(sessionId, row); try {
	 * screen = doEnviar(call); } catch (ConnectorException e) { // TODO
	 * Auto-generated catch block return getError(e.getMessage()); }
	 * 
	 * respuesta =
	 * interprete.getInterpreteView().getListadoPrincipalLookup(screen); return
	 * respuesta; }
	 */

	public DataView getPrincipalLookup(String sessionId, RowSelected row) {
		DataView respuesta = new DataView();
		String screen = "";
		JSONArray listTotalElements = new JSONArray();
		String pruebaBack = "";

		String call = interprete.getInterpreteCom().getPrincipalLookUp(sessionId, row);
		try {
			screen = doEnviar(call);
			respuesta = interprete.getInterpreteView().getListadoPrincipalLookup(screen);
			listTotalElements.addAll(respuesta.getList());

			while (interprete.getInterpreteView().isFinLookup(screen) == false) {

				call = interprete.getInterpreteCom().getPrincipalPaginateNext(sessionId);
				screen = doEnviar(call);
				if (interprete.getInterpreteView().isFinLookup(screen) == false) {
					respuesta = interprete.getInterpreteView().getListadoPrincipalLookup(screen);
					listTotalElements.addAll(respuesta.getList());
				}

			}
			// Se Parsea Lo Ultimo
			// respuesta =
			// interprete.getInterpreteView().getListadoValorizarLookup(screen);
			// listTotalElements.addAll(respuesta.getList());

			pruebaBack = doBackF12(sessionId);
		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}
		JSONObject dataFinal = new JSONObject();
		dataFinal.put("list", listTotalElements);
		respuesta.setResponse(new JSONObject());
		respuesta.addResponse(dataFinal);
		return respuesta;
	}

	public DataView cancelLookup(String sessionId) {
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

		return respuesta;
	}

	public DataView getPrincipalLookupSeleccion(String sessionId, RowSelected row) {
		DataView respuesta = new DataView();
		String screen = "";
		String call = interprete.getInterpreteCom().getPrincipalLookupSeleccion(sessionId, row);
		try {
			screen = doEnviar(call);
		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoLookup(screen);

		return respuesta;
	}

	public DataView getInfoOpCalculo(String sessionId, List<LiquidacionFormField> selected,
			List<LiquidacionFormField> fields) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String screen = "";
		try {
			String jsonAEnviar = interprete.getInterpreteCom().getSaveF21(sessionId, selected, fields);
			screen = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoInfoOpCalculo(screen);

		return respuesta;
	}

	public DataView getFormCreaOperador(String sessionId, String opcion) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String screen = "";
		try {
			/*
			 * String jsonAEnviar =
			 * interprete.getInterpreteCom().getSaveF4(sessionId, fields);
			 * screen = doEnviar(jsonAEnviar);
			 */

			// envio la opcion seleccionada
			String jsonAEnviar = interprete.getInterpreteCom().getSaveTipoOperador(sessionId, opcion);
			screen = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		if (opcion.equals("4")) {
			respuesta = interprete.getInterpreteView().getListadoOperadoresCalculoOp4(screen);
		} else {
			respuesta = interprete.getInterpreteView().getFormOperadoresCalculo(screen);
		}

		return respuesta;
	}

	public DataView guardarOperador(String sessionId, List<LiquidacionFormField> fields) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String screen = "";
		try {
			String jsonAEnviar = interprete.getInterpreteCom().getSave(sessionId, fields);
			screen = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		if (interprete.getInterpreteView().sigueEnFormCreaOperador(screen)) {
			respuesta = interprete.getInterpreteView().getFormOperadoresCalculo(screen);
			respuesta.setError("Debe seleccionar un código valido");
			respuesta.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
		} else {
			respuesta = interprete.getInterpreteView().getListadoCalculoConceptos(screen);
		}

		return respuesta;
	}

	public DataView showLookUpCodTabla(String sessionId, List<LiquidacionFormField> selected, List<LiquidacionFormField> fields) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String screen = "";
		try {
			String jsonAEnviar = interprete.getInterpreteCom().getSaveF4WithFields(sessionId, fields, selected);
			screen = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoCodTabla(screen);

		return respuesta;
	}

	public DataView getConceptosPaginateListCodTabla(String sessionId, String paginateType) {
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

		respuesta = interprete.getInterpreteView().getListadoCodTabla(screen);
		return respuesta;
	}

	public DataView setTabla(String sessionId, List<LiquidacionFormField> fields) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String screen = "";
		try {
			String jsonAEnviar = interprete.getInterpreteCom().getSave(sessionId, fields);
			screen = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getFormOperadoresCalculo(screen);

		return respuesta;
	}

	public DataView showLookUpConstantes(String sessionId, List<LiquidacionFormField> selected, List<LiquidacionFormField> fields) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String screen = "";
		try {
			String jsonAEnviar = interprete.getInterpreteCom().getSaveF4WithFields(sessionId, fields, selected);
			screen = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoConstantes(screen);

		return respuesta;
	}

	public DataView tablasToList(String sessionId, List<LiquidacionFormField> fields) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String screen = "";
		try {
			String jsonAEnviar = interprete.getInterpreteCom().getSaveF10(sessionId, fields);
			screen = doEnviar(jsonAEnviar);
			// screen = doF10(sessionId);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoAtributos(screen);

		return respuesta;
	}

}