package com.newrol.services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.ParseException;
import java.util.ArrayList;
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
import com.newrol.form.DocumentoNovedadForm;
import com.newrol.form.GapDinamico;
import com.newrol.form.GapFormField;
import com.newrol.form.LiquidacionFormField;
import com.newrol.form.PaginateType;
import com.newrol.form.RowSelected;
import com.newrol.form.Search;
import com.newrol.form.TipoRespuestaEnum;
import com.newrol.form.TipoTabConceptoEnum;
import com.newrol.interprete.GapInterprete;
import com.newrol.interprete.ConsultaNovedadesInterprete;
import com.newrol.manager.DocumentoManager;
import com.newrol.manager.DocumentoNovedadManager;
import com.newrol.utils.Util;

@Service("serviceConsultaNovedades")

public class ServiceConsultaNovedades extends ServicesBase {
	@Autowired
	private ConsultaNovedadesInterprete interprete;
	
	@Autowired
	private DocumentoNovedadManager documentoNovedadManager;

	public DataView getError(String ex) {
		DataView modelView = new DataView();
		modelView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
		modelView.setError(ex);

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

		respuesta = interprete.getInterpreteView().getListado(screen);
		
		Integer cantidadNovedades = ((ArrayList) ((JSONObject) respuesta.getResponse().get("values")).get("list"))
				.size();

		for (int i = 0; i < cantidadNovedades; i++) {
			String nroNovedad = (String) ((JSONObject) ((JSONObject) ((JSONArray) ((JSONObject) respuesta.getResponse()
					.get("values")).get("list")).get(i)).get(7)).get("text");
			
			((JSONObject) ((JSONArray) ((JSONObject) respuesta.getResponse().get("values")).get("list")).get(i)).put("tieneDocumentos", documentoNovedadManager.tieneDocumentos(Integer.parseInt(nroNovedad.trim())));

		}
		
		return respuesta;
	}

}