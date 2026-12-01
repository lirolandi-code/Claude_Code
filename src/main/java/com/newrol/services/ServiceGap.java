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
import com.newrol.form.VariableForm;
import com.newrol.form.VariablesEnum;
import com.newrol.interprete.GapInterprete;
import com.newrol.manager.DocumentoManager;
import com.newrol.manager.DocumentoNovedadManager;
import com.newrol.manager.VariablesManager;
import com.newrol.utils.Util;

@Service("serviceGap")

public class ServiceGap extends ServicesBase {
	@Autowired
	private GapInterprete interprete;

	@Autowired
	private DocumentoManager documentoManager;

	@Autowired
	private DocumentoNovedadManager documentoNovedadManager;
	
	
	@Autowired
	private VariablesManager variablesManager;

	public DataView getFirstScreen(String sessionId) {
		DataView respuesta = new DataView();
		String screen = "";
		String call = interprete.getInterpreteCom().getCallPantallaPrincipal(sessionId);
		try {
			screen = doEnviar(call);
		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListado(screen, false);
		return respuesta;
	}

	public DataView getError(String ex) {
		DataView modelView = new DataView();
		modelView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
		modelView.setError(ex);

		return modelView;
	}

	public DataView getSituar(String sessionId, String searchValue) {
		DataView respuesta = new DataView();
		String screen = "";
		String call = interprete.getInterpreteCom().getSituar(sessionId, searchValue);
		try {
			screen = doEnviar(call);
		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getFieldsStructure(screen);
		return respuesta;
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

	public DataView getLookupFields(String sessionId, RowSelected row) {
		// TODO Auto-generated method stub
		// Ejecuto un enter
		DataView modelView = null;
		JSONArray listTotalElements = new JSONArray();
		try {
			String result = doLookup(sessionId, row);
			modelView = interprete.getInterpreteView().getListadoLookup(result);

			// String resultExit=doBackF12(sessionId);
			int countMoreData = 1;
			while (modelView.isListHasMore()) {
				listTotalElements.addAll(modelView.getList());
				result = doMoreData(sessionId);
				modelView = interprete.getInterpreteView().getListadoLookup(result);
				// screen=doExit(sessionId);
				countMoreData++;
			}
			// for (int i = 0, size = countMoreData; i < size; i++){
			doBackF12(sessionId);
			// }
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}
		listTotalElements.addAll(modelView.getList());
		modelView.setListValue(listTotalElements);
		return modelView;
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
		return respuesta;
	}

	public DataView getLookupPrev(String sessionId) {
		DataView respuesta = new DataView();
		String screen = "";
		String call = interprete.getInterpreteCom().getPrincipalLookUpPrev(sessionId);
		try {
			screen = doEnviar(call);
		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoLookup(screen);
		return respuesta;
	}

	public DataView getPrincipalLoockupSituar(String sessionId, String searchValue) {
		DataView respuesta = new DataView();
		String screen = "";
		String call = interprete.getInterpreteCom().getPrincipalLookup(sessionId, searchValue);
		try {
			screen = doEnviar(call);
		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoLookup(screen);
		return respuesta;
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

		return respuesta;
	}

	public String doEnterSeleccionLookupPrincipal(String sessionId) throws ConnectorException {
		String enter = interprete.getInterpreteCom().getEnterSeleccionLookupPrincipal(sessionId);
		return doEnviar(enter);
	}

	public DataView getPrincipalSeleccion(String sessionId, RowSelected row) {
		DataView respuesta = new DataView();

		String screen = "";
		String screenTest = "";
		String call = interprete.getInterpreteCom().getPrincipalSeleccion(sessionId, row);
		try {
			screen = doEnviar(call);
			// String
			// callTestForm=interprete.getInterpreteCom().getTestForm(sessionId);
			/*
			 * screenTest= doEnviar(callTestForm); String
			 * enter=doEnter(sessionId); String enter1=doEnter(sessionId);
			 * String enter2=doEnter(sessionId); String
			 * enter3=doEnter(sessionId); String enter4=doEnter(sessionId);
			 * String enter5=doEnter(sessionId); String
			 * finalScreen=doEnter(sessionId);
			 */

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}
		respuesta = interprete.getInterpreteView().getFieldsStructure(screen);

		return respuesta;
	}

	public DataView getNextGapForm(String sessionId) {
		DataView respuesta = new DataView();

		String screen = "";
		try {

			screen = doEnter(sessionId);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getFieldsStructure(screen);
		return respuesta;
	}

	public DataView getNextSaveGapForm(String sessionId, List<GapFormField> fields) {
		DataView respuesta = new DataView();

		String screen = "";
		try {

			String callTestForm = interprete.getInterpreteCom().getTestSaveForm(sessionId, fields);
			screen = doEnviar(callTestForm);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getFieldsStructure(screen);

		//si hay un error fuerzo a limpiar la pantalla ejecutando un F4, resulta que queda la pantalla con basura cuando
		// hay un error y provoca problemas para guardar adjuntos eliminando caracteres CALL ESTUDIOS GAP.
		if(respuesta.getError()!=null){
			try {
				doF4(sessionId);
			} catch (ConnectorException e) {
				return getError(e.getMessage());
			}
		}

		return respuesta;
	}
	public DataView gotToGapFirstScreen(String sessionId) {
		DataView respuesta = new DataView();
		respuesta.setTypeResponse("");
		String screen;
		try {

			while (respuesta.getTypeResponse()!=TipoRespuestaEnum.GapPrincipal.getMessage()) {

			    screen = doBackF12(sessionId);
			    respuesta=interprete.getInterpreteView().getFieldsStructure(screen);

			}


		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		return respuesta;
	}

	public DataView getCallDinamicoBusqueda(String sessionId, GapDinamico field) {
		DataView respuesta = new DataView();
		String screen;
		try {
			screen = doRefresh(sessionId);
			;

			// if
			// (!interprete.getInterpreteView().haveErrorFromConnector(screen)){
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

			// }
			String callTestForm = interprete.getInterpreteCom().getCallDinamico(sessionId, field.getCall());
			screen = doEnviar(callTestForm);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getFieldsStructure(screen);
		return respuesta;
	}

	public DataView getCallDinamico(String sessionId, GapDinamico field) {
		DataView respuesta = new DataView();
		String screen;
		try {
			screen = doRefresh(sessionId);
			;

			// if
			// (!interprete.getInterpreteView().haveErrorFromConnector(screen)){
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

			// }
			String callTestForm = interprete.getInterpreteCom().getCallDinamico(sessionId, field.getCall());
			screen = doEnviar(callTestForm);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListado(screen, false);
		
		return respuesta;
	}

	public DataView getCallDinamicoIframe(String sessionId, GapDinamico field) {
		DataView respuesta = new DataView();
		String screen;
		try {
			screen = doRefresh(sessionId);
			;

			// if
			// (!interprete.getInterpreteView().haveErrorFromConnector(screen)){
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

			// }
			String callTestForm = interprete.getInterpreteCom().getCallDinamico(sessionId, field.getCall());
			screen = doEnviar(callTestForm);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getFieldsStructure(screen);
		return respuesta;
	}

	public DataView getCallDinamicoReporte(String sessionId, GapDinamico field) {
		DataView respuesta = new DataView();
		String screen;
		try {
			screen = doRefresh(sessionId);
			;

			if (!interprete.getInterpreteView().haveErrorFromConnector(screen)) {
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

			}
			String callTestForm = interprete.getInterpreteCom().getCallDinamico(sessionId, field.getCall());
			screen = doEnviar(callTestForm);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}
		respuesta = interprete.getInterpreteView().getDataReporte(screen);
		return respuesta;
	}

	public DataView saveForm(String sessionId) {
		DataView respuesta = new DataView();

		String screen = "";
		try {

			screen = doEnter(sessionId);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListado(screen, false);
		return respuesta;
	}

	public DataView getBackForm(String sessionId) {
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

		respuesta = interprete.getInterpreteView().getFieldsStructure(screen);
		return respuesta;
	}

	public DataView getOmitir(String sessionId, List<GapFormField> fields) {
		DataView respuesta = new DataView();

		String screen = "";
		try {

			String callTestForm = interprete.getInterpreteCom().getTestSaveFormOmitir(sessionId, fields);
			screen = doEnviar(callTestForm);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getFieldsStructure(screen);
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

		return respuesta;
	}

	public DataView getDeleteMultiple(String sessionId, List<RowSelected> list) {

		String responseEnter = "";
		String delete = interprete.getInterpreteCom().getDeleteMultiple(sessionId, list);
		try {
			String response = doEnviar(delete);

			// Mando Enters por cada element que quiere borrar.Porque en el
			// sistema original,muestra cada elemento a borrar y pide
			// confirmacion
			// Ahora lo simulamos por aca
			for (int i = 0, size = list.size(); i < size; i++) {
				responseEnter = doEnter(sessionId);
			}
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}
		DataView modelView = interprete.getInterpreteView().getListado(responseEnter, false);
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

		return modelView;
	}

	public DataView getAlta(String sessionId) {
		DataView modelView = null;
		String result = "";
		try {
			result = doF10(sessionId);
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}
		modelView = interprete.getInterpreteView().getFieldsStructure(result);

		return modelView;
	}

	public DataView getFormListSeleccion(String sessionId, RowSelected row) {
		DataView respuesta = new DataView();

		String screen = "";
		String call = interprete.getInterpreteCom().getFormListSeleccion(sessionId, row);
		try {
			screen = doEnviar(call);
		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}
		respuesta = interprete.getInterpreteView().getFieldsStructure(screen);
		return respuesta;
	}

	public int saveFile(MultipartHttpServletRequest request, int documentoId) throws IOException {

		DocumentoForm documentoForm = new DocumentoForm();
		VariableForm variable =getDirectorioDocumentos();
		int id = 0;
		// DocumentoForm documentoFormExistente=new DocumentoForm();

		Iterator<String> itr = request.getFileNames();
		MultipartFile file = request.getFile(itr.next());
		String fileName = file.getOriginalFilename();

		if (documentoId != 0) {
			// documentoForm.setId(documentoId);
			documentoForm = documentoManager.getById(documentoId);
			if (documentoForm.getId() != 0) {
				deleteFile(documentoForm.getId() + documentoForm.getNombre(),variable.getValor());
				documentoForm.setId(documentoId);
				documentoForm.setNombre(fileName);
				id = documentoManager.saveOrUpdate(documentoForm);

			} else {
				documentoForm.setId(documentoId);
				documentoForm.setNombre(fileName);
				// Esto era por un caso raro,que nos puede venir el ID en el
				// AS400 ,pero que no este en la base,si lo hacemos por
				// hibernate va a ingresar un Id autonumerico
				id = documentoManager.saveManual(documentoForm);

			}
		} else {
			documentoForm.setNombre(fileName);

			id = documentoManager.saveOrUpdate(documentoForm);

		}

		ServletContext sc = request.getSession().getServletContext();

		try {
			byte[] bytes = file.getBytes();
			// Path path = Paths.get(UPLOADED_FOLDER + "/" + id + fileName);
			Path path = Paths.get(variable.getValor() + "/" + id + fileName);

			Files.write(path, bytes);
		} catch (IOException e) {
			e.printStackTrace();

			throw new IOException();
		}
		return id;
	}

	public void deleteFile(String fileName,String directorio) throws IOException {
		Path path = Paths.get(directorio + "/" + fileName);
		try {
			Files.delete(path);

		} catch (IOException e) {
			e.printStackTrace();

			throw new IOException();
		}
		
	}

	public DataView getDeletePrincipal(String sessionId, RowSelected row) {

		String delteNovedadSinFirmar = interprete.getInterpreteCom().getDeletePrincipal(sessionId, row);
		DataView modelView = null;

		try {
			String response = doEnviar(delteNovedadSinFirmar);

			modelView = getContinueWithEnter(sessionId);
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}
		return modelView;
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

		return modelView;
	}

	public DataView getContinueWithEnter(String sessionId) {
		// TODO Auto-generated method stub
		// Ejecuto un enter

		DataView modelView = null;
		String enter = "";
		try {
			enter = doEnter(sessionId);
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}
		modelView = interprete.getInterpreteView().getListado(enter, false);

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

		return modelView;
	}

	public String doRefresh(String sessionId) throws ConnectorException {
		RestTemplate restTemplate = new RestTemplate();
		String resultRefresh = restTemplate.getForObject("http://localhost:8080/sv/refrescar?sessionId=" + sessionId,
				String.class);
		if (resultRefresh.toUpperCase().startsWith("Error")) {
			throw new ConnectorException("Error");
		}

		return resultRefresh;
	}

	public DataView exit(String sessionId) {
		DataView respuesta = new DataView();
		String screen;
		try {
			screen = doRefresh(sessionId);
			;

			if (!interprete.getInterpreteView().haveErrorFromConnector(screen)) {
				while (interprete.getInterpreteView().isPantallaForCall(screen) == false) {
					if (!interprete.getInterpreteView().isKeyAllowed(screen)) {
						screen = doBackF12(sessionId);

					} else {
						screen = doExit(sessionId);
					}

				}

			}
			String callTestForm = interprete.getInterpreteCom().getExit(sessionId);
			screen = doEnviar(callTestForm);
			doLogout(sessionId);
		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListado(screen, false);
		return respuesta;
	}

	public void deleteFile(int idDocumento,String directorio) throws IOException {
		DocumentoForm documentoForm = new DocumentoForm();
		documentoForm = documentoManager.getById(idDocumento);
		
		try {
			deleteFile(documentoForm.getId() + documentoForm.getNombre(),directorio);

		} catch (IOException e) {
			e.printStackTrace();

			throw new IOException();
		}
		// Le dejamos el nombre en vacio
		documentoForm.setNombre("");
		documentoManager.delete(documentoForm);
	}

	public DataView getHistoria(String sessionId, List<GapFormField> fields) {
		DataView respuesta = new DataView();

		String screen = "";
		try {

			String callTestForm = interprete.getInterpreteCom().getTestSaveFormHistoria(sessionId, fields);
			screen = doEnviar(callTestForm);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListado(screen, false);
		return respuesta;
	}

	public DataView getHistoriaVisualizar(String sessionId, RowSelected row) {
		DataView respuesta = new DataView();

		String screen = "";
		try {

			String callTestForm = interprete.getInterpreteCom().getVisualizar(sessionId, row);
			screen = doEnviar(callTestForm);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoVisualizar(screen);
		return respuesta;
	}

	public DataView getVisualizarNext(String sessionId) {
		DataView respuesta = new DataView();

		String screen = "";
		try {

			String callEnter = interprete.getInterpreteCom().getEnter(sessionId);
			screen = doEnviar(callEnter);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoVisualizar(screen);
		return respuesta;
	}

	public DataView getVisualizarBack(String sessionId) {
		DataView respuesta = new DataView();

		String screen = "";
		try {

			screen = doBackF12(sessionId);

		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}

		respuesta = interprete.getInterpreteView().getListadoVisualizar(screen);
		return respuesta;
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
	
	private VariableForm getDirectorioDocumentos (){
		VariableForm variable=variablesManager.getByCodigo(VariablesEnum.DIR_GRABACION_DOCUMENTOS.getMessage());
		return variable;
	}
	public DocumentoNovedadManager getDocumentoNovedadManager() {
		return documentoNovedadManager;
	}

	public void setDocumentoNovedadManager(DocumentoNovedadManager documentoNovedadManager) {
		this.documentoNovedadManager = documentoNovedadManager;
	}

}
