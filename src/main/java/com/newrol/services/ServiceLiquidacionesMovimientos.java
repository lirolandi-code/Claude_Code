package com.newrol.services;

import java.util.List;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.exceptions.ConnectorException;
import com.newrol.form.DataView;
import com.newrol.form.GapFormField;
import com.newrol.form.LiquidacionFormField;
import com.newrol.form.PaginateType;
import com.newrol.form.RowSelected;
import com.newrol.form.RowSelectedWithFields;
import com.newrol.form.Search;
import com.newrol.form.TipoRespuestaEnum;
import com.newrol.interprete.LiquidacionesMovInterprete;

@Service("serviceLiquidacionesMovimientos")

public class ServiceLiquidacionesMovimientos extends ServicesBase {
	@Autowired
	private LiquidacionesMovInterprete interprete;

	public DataView getListadoLegajos(String sessionId, RowSelected row) {
		DataView respuesta = new DataView();
		String respuestaCall;
		try {

			String jsonAEnviar = interprete.getInterpreteCom().getLiquidacionSeleccionar(sessionId, row);
			respuestaCall = doEnviar(jsonAEnviar);
			respuestaCall = doEnter(sessionId);
			respuestaCall = doEnvioDataMenu(sessionId, "01");
			respuestaCall = doEnvioDataMenu(sessionId, "01");

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListado(respuestaCall);
		return respuesta;
	}

	public DataView getConceptos(String sessionId, RowSelected row) {
		DataView respuesta = new DataView();
		String respuestaCall;
		try {

			String jsonAEnviar = interprete.getInterpreteCom().getConceptos(sessionId, row);
			respuestaCall = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListado(respuestaCall);
		return respuesta;
	}

	public DataView getEdicionConcepto(String sessionId, RowSelected row) {
		DataView respuesta = new DataView();
		String respuestaCall;
		try {

			String jsonAEnviar = interprete.getInterpreteCom().getEdicionConcepto(sessionId, row);
			respuestaCall = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getParseConceptoEdit(respuestaCall);
		return respuesta;
	}

	public DataView backToLegajo(String sessionId) {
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

		respuesta = interprete.getInterpreteView().getListado(screen);

		return respuesta;
	}

	public DataView getError(String ex) {
		DataView modelView = new DataView();
		modelView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
		modelView.setError(ex);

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

		respuesta = interprete.getInterpreteView().getListadoFromSeleccionLookup(sendEnter);

		return respuesta;
	}

	public String doEnterSeleccionLookupPrincipal(String sessionId) throws ConnectorException {
		String enter = interprete.getInterpreteCom().getEnterSeleccionLookupPrincipal(sessionId);
		return doEnviar(enter);
	}

	public DataView getLookup(String sessionId, RowSelected row) {
		DataView respuesta = new DataView();
		String screen = "";
		String call = interprete.getInterpreteCom().getPrincipalLookUp(sessionId, row);
		try {
			screen = doEnviar(call);
		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoLookup(screen);
		return respuesta;
	}

	public DataView getLookupPaginate(String sessionId, String paginateType) {
		DataView respuesta = new DataView();
		String screen = "";
		String call = "";
		try {
			if (paginateType.equals(PaginateType.Next.getMessage())) {
				call = interprete.getInterpreteCom().getPrincipalLookUpNext(sessionId);

			} else {
				call = interprete.getInterpreteCom().getPrincipalLookUpPrev(sessionId);
			}
			screen = doEnviar(call);
		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoLookup(screen);
		return respuesta;
	}

	public DataView getLiquidacionesMovimientoPaginate(String sessionId, String paginateType) {
		DataView respuesta = new DataView();
		String screen = "";
		String call = "";
		try {
			if (paginateType.equals(PaginateType.Next.getMessage())) {
				call = interprete.getInterpreteCom().getPrincipalLookUpNext(sessionId);

			} else {
				call = interprete.getInterpreteCom().getPrincipalLookUpPrev(sessionId);
			}
			screen = doEnviar(call);
		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListado(screen);
		return respuesta;
	}

	public DataView doVolverLegajos(String sessionId) {
		// TODO Auto-generated method stub

		DataView respuesta = new DataView();

		String screen = "";
		try {

			screen = doBackF12(sessionId);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoLookup(screen);
		return respuesta;
	}

	public DataView saveEditConcepto(String sessionId, List<GapFormField> fields) {
		DataView respuesta = new DataView();

		String respuestaCall;
		try {

			String jsonAEnviar = interprete.getInterpreteCom().getEditConceptoSave(sessionId, fields);
			respuestaCall = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListado(respuestaCall);
		return respuesta;
	}

	public DataView saveAltaConcepto(String sessionId, List<GapFormField> fields) {
		DataView respuesta = new DataView();

		String respuestaCall;
		try {

			String jsonAEnviar = interprete.getInterpreteCom().getEditConceptoSave(sessionId, fields);
			respuestaCall = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getParseConceptoAdd(respuestaCall);
		return respuesta;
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
		// Siempre se manda 1
		Search busqueda = search.get(0);
		if (busqueda.getName().startsWith("Situar")) {
			modelView = interprete.getInterpreteView().getListado(result);

		} else {
			modelView = interprete.getInterpreteView().getListado(result);

		}

		return modelView;
	}

	public DataView getConceptoAlta(String sessionId) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String screen = "";
		try {

			screen = doF10(sessionId);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getParseConceptoAdd(screen);

		return respuesta;
	}

	public DataView getPrincipalLookupSearch(String sessionId, List<Search> search) {
		// TODO Auto-generated method stub
		// Ejecuto un enter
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

	public DataView suprimirConcepto(String sessionId, RowSelected row) {
		DataView respuesta = new DataView();
		String respuestaCall;
		try {

			String jsonAEnviar = interprete.getInterpreteCom().getConceptoSuprimir(sessionId, row);
			respuestaCall = doEnviar(jsonAEnviar);
			respuestaCall = doEnter(sessionId);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListado(respuestaCall);
		return respuesta;
	}

	public DataView getLookupAlta(String sessionId, RowSelectedWithFields row) {
		DataView respuesta = new DataView();
		String screen = "";
		JSONArray listTotalElements = new JSONArray();

		String call = interprete.getInterpreteCom().getAltaLookup(sessionId, row);
		try {
			screen = doEnviar(call);
			respuesta = interprete.getInterpreteView().getListadoLookup(screen);
			listTotalElements.addAll(respuesta.getList());

			while (interprete.getInterpreteView().isFinLookup(screen) == false) {

				call = interprete.getInterpreteCom().getPaginateNext(sessionId);
				screen = doEnviar(call);
				if (interprete.getInterpreteView().isFinLookup(screen) == false) {
					respuesta = interprete.getInterpreteView().getListadoLookup(screen);
					listTotalElements.addAll(respuesta.getList());
				}

			}

			doBackF12(sessionId);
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
}
