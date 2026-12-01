package com.newrol.interprete;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.stereotype.Service;

import com.newrol.form.DataView;
import com.newrol.form.TipoControlEnum;
import com.newrol.form.TipoData;

import com.newrol.form.TipoRespuestaEnum;

@Service("admNovedadesInterpreteForView")
public class AdmNovedadesInterpreteForView extends InterpreteForView {

	public DataView getListado(String screen, boolean isLookup) {
		DataView dataForView = new DataView();
		// if (!haveError(screen)){
		// TAREAS hasta que Rol it no diga,no se controlan los errores.Solo el
		// de Sesion

		// if (!haveErrorSesion(screen)){
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			deleteGarbage(fields);
			dataForView.addResponse(getListado(fields, isLookup));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			setErrorResponse(dataForView, screen);

			//setErrorResponseSesionInvalida(dataForView);
		}
		return dataForView;
	}
	
	public boolean isPantallaForCall(String screen) {
		// TODO Auto-generated method stub
		if (screen != null) {
			JSONArray fields = getFields(screen);
			deleteGarbage(fields);
			JSONObject field = (JSONObject) fields.get(fields.size() - 1);
			JSONObject firstField = (JSONObject) fields.get(0);
			String fieldValue = ((String) field.get("text")).trim();
			String firstFieldValue = ((String) firstField.get("text")).trim();

			if (fieldValue.equalsIgnoreCase("Type option number or command.")
					|| firstFieldValue.equalsIgnoreCase("Main") || firstFieldValue.equalsIgnoreCase("MN0000")) {
				return true;
			} else {
				return false;
			}
		} else {
			return false;
		}

	}
	
	public boolean isKeyAllowed(String screen) {
		// TODO Auto-generated method stub
		if (screen != null) {
			JSONArray fields = getFields(screen);
			deleteGarbage(fields);
			JSONObject field = (JSONObject) fields.get(fields.size() - 1);
			String fieldValue = ((String) field.get("text")).trim();

			if (fieldValue.equalsIgnoreCase("Function key not allowed.")) {
				return false;
			} else {
				return true;
			}
		} else {
			return false;
		}
	}

	public DataView getFormConsultaVisualizar(String screen) {
		DataView dataForView = new DataView();
		
		if (!haveErrorSesion(screen)) {
			JSONArray fields = getFields(screen);
			deleteGarbage(fields);
			dataForView.addResponse(parseConsultaVisualizar(fields));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());

		} else {
			setErrorResponse(dataForView, screen);
		}
		return dataForView;
	}
	
	public boolean haveErrorSesion(String dataToParse) {
		// Alguns errores vienen en un String Literal
		return false;
		/*
		 * if (dataToParse.startsWith("Error-sesion invalida")){ return true; }
		 * return false;
		 */

	}
	
	private JSONObject parseConsultaVisualizar(JSONArray fields) {
		JSONArray listadoFinal = new JSONArray();
		
		//System.out.println(fields);

		JSONObject data = new JSONObject();
		Long valueCursorY = null;
		Long valueCursorX = null;
		Long currentYPos = null;
		JSONObject newRow = null;
		String valueText = "";
		JSONObject filas = new JSONObject();
		
		for (int i = 0, size = fields.size(); i < size; i++) {
			
			String control = (String) ((JSONObject) fields.get(i)).get("controlType");
			Long iY = (Long) ((JSONObject) fields.get(i)).get("iY");
			Long iX = (Long) ((JSONObject) fields.get(i)).get("iX");
			valueText = (String) ((JSONObject) fields.get(i)).get("text");
			
			
			if (iY >= 3 && iY < 14 && iY != 5 && iY != 8) {
				
				Long fila = (Long) ((JSONObject) fields.get(i)).get("iY");
				int j = 0;
				int index = 0;
				for (j = 0; iY == fila; j++) {
					newRow = new JSONObject();
					currentYPos = (Long) ((JSONObject) fields.get(i + j)).get("iY");
					valueCursorY = currentYPos;
					valueText = (String) ((JSONObject) fields.get(i + j)).get("text");
					valueCursorX = (Long) ((JSONObject) fields.get(i + j)).get("iX");
					
					if(!valueText.equalsIgnoreCase("F4:Lista") && !valueText.equalsIgnoreCase("ddmmaaaa")) {
						filas.put(index, createNewItem(newRow, valueText, valueCursorY, valueCursorX));
						index++;
					}
					
					fila = (Long) ((JSONObject) fields.get(i + j + 1)).get("iY");
				}
				
				i = i + j - 1;

				listadoFinal.add(filas);
				filas = new JSONObject();
				
			} else if (iY >= 14) {
				break;
			}
		}
		
		data.put("list", listadoFinal);
		return data;
	}

	public DataView getListadoLookup(String screen) {
		DataView dataForView = new DataView();
		// if (!haveError(screen)){
		// TAREAS hasta que Rol it no diga,no se controlan los errores.Solo el
		// de Sesion

		if (!haveErrorSesion(screen)) {
			JSONArray fields = getFields(screen);
			deleteGarbage(fields);
			dataForView.addResponse(getListado(fields, true));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());

		} else {
			setErrorResponse(dataForView, screen);

			//setErrorResponseSesionInvalida(dataForView);
		}
		return dataForView;
	}

	public DataView getFieldsStructure(String screen) {
		DataView dataForView = new DataView();
		// if (!haveError(screen)){
		// if (!haveError(screen)){
		/*
		 * if (haveErrorSesion(screen)){
		 * setErrorResponseSesionInvalida(dataForView); return dataForView; }
		 */
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			deleteGarbage(fields);
			if (isScreenList(fields)) {
				dataForView.addResponse(getListado(fields, false));

				if (isPantallaPrincipal(dataForView, fields)) {
					dataForView.setTypeResponse(TipoRespuestaEnum.GapPrincipal.getMessage());
				} else {
					dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
				}
				dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

			} else {
				dataForView.setResponseArray(parseFieldsComplete(fields));
				dataForView.setTypeResponse(TipoRespuestaEnum.Fields.getMessage());
				JSONArray opciones = new JSONArray();
				JSONObject opcion = new JSONObject();

				boolean puedeOmitir = puedeOmitir(fields);
				opcion.put("puedeOmitir", puedeOmitir);

				boolean tieneHistoria = tieneHistoria(fields);
				opcion.put("tieneHistoria", tieneHistoria);

				opciones.add(opcion);
				dataForView.setOpcionesDisponibles(opciones);
			}
			dataForView.setDatosUser(setNombreYLegajo(fields));

		} else {
			setErrorResponse(dataForView, screen);

		}
		// }else{
		// setErrorResponse(dataForView,screen);
		// }
		return dataForView;
	}

	public boolean isPantallaPrincipal(DataView dataForView, JSONArray fields) {
		JSONArray camposBusqueda = (JSONArray) ((JSONObject) dataForView.getResponse().get("values"))
				.get("searchFields");
		for (int i = 0, size = camposBusqueda.size(); i < size; i++) {

			JSONObject campo = (JSONObject) camposBusqueda.get(i);
			String nameCampo = (String) campo.get("name");
			if (nameCampo.toUpperCase().startsWith("ACTUALIZAR") || nameCampo.toUpperCase().startsWith("LEGAJO")) {
				return true;
			}
		}
		if (fields != null && fields.size() >= 2) {
			JSONObject field = (JSONObject) fields.get(1);
			String fieldValue = ((String) field.get("text")).trim().toUpperCase();
			if (fieldValue.equalsIgnoreCase(TipoData.Indicador_Pantalla_Principal.getMessage())) {
				return true;
			}

		}
		return false;
	}

}
