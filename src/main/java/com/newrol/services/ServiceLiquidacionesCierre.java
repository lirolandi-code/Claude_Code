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
import com.newrol.interprete.GapInterprete;
import com.newrol.interprete.LiquidacionesCierreInterprete;
import com.newrol.manager.DocumentoManager;
import com.newrol.utils.Util;

@Service("serviceLiquidacionesCierre")

public class ServiceLiquidacionesCierre extends ServicesBase {
	@Autowired
	private LiquidacionesCierreInterprete interprete;

	/*
	 * public DataView getListadoLiquidacionesCierre(String sessionId) {
	 * DataView respuesta = new DataView(); String respuestaCall; try {
	 * 
	 * String jsonAEnviar =
	 * interprete.getInterpreteCom().getLiquidacionesCierreListado(sessionId);
	 * respuestaCall = doEnviar(jsonAEnviar);
	 * 
	 * } catch (ConnectorException e) { // TODO Auto-generated catch block
	 * return getError(e.getMessage()); }
	 * 
	 * respuesta = interprete.getInterpreteView().getListado(respuestaCall);
	 * return respuesta; }
	 */

	public DataView getListadoLiquidacionesCierreDefinir(String sessionId, RowSelected row) {
		DataView respuesta = new DataView();
		String respuestaCall;
		try {

			String jsonAEnviar = interprete.getInterpreteCom().getLiquidacionesCierreDefinirListado(sessionId, row);
			respuestaCall = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getFieldsParsed(respuestaCall);
		return respuesta;
	}

	public DataView backToList(String sessionId) {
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

		respuesta = interprete.getInterpreteView().getListado(screen);

		return respuesta;
	}

	public DataView suprimir(String sessionId, RowSelected row) {
		DataView respuesta = new DataView();
		String respuestaCall;
		try {

			String jsonAEnviar = interprete.getInterpreteCom().getLiquidacionesCierreSuprimirListado(sessionId, row);
			respuestaCall = doEnviar(jsonAEnviar);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListado(respuestaCall);
		return respuesta;
	}

	public DataView getError(String ex) {
		DataView modelView = new DataView();
		modelView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
		modelView.setError(ex);

		return modelView;
	}

	public DataView saveCierreDefinir(String sessionId) {
		// TODO Auto-generated method stub
		;
		DataView respuesta = new DataView();

		String screen = "";
		try {

			screen = doF1(sessionId);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListado(screen);

		return respuesta;
	}
}