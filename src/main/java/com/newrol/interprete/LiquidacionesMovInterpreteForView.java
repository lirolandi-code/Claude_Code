package com.newrol.interprete;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.stereotype.Service;

import com.newrol.form.DataView;
import com.newrol.form.ErrorEnum;
import com.newrol.form.TipoControlEnum;
import com.newrol.form.TipoErrores;
import com.newrol.form.TipoField;
import com.newrol.form.TipoRespuestaEnum;

@Service("liquidacionesMovInterpreteForView")
public class LiquidacionesMovInterpreteForView extends InterpreteForView {

	private final String errorPrincipioLista = "se encuentra en el principio de la lista";
	
	public DataView getListado(String screen) {
		DataView dataForView = new DataView();
		
		if (haveErrorPrincipioLista(screen)) {
			JSONArray fields = getFields(screen);
			dataForView.addResponse(getListadoVacio(fields, false));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));
			return dataForView;
		}
	
		if (haveErrorListadoMov(screen)) {
			dataForView.addResponse(new JSONObject());
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			return dataForView;
		}
		
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			dataForView.addResponse(getListado(fields, false));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));
			dataForView.setDatosUser(setNombreYLegajo(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}
	
	public boolean haveErrorListadoMov(String dataToParse) {
		// Alguns errores vienen en un String Literal
		if (dataToParse.startsWith("Error")) {
			return true;
		}
		if (finSesion(dataToParse)) {
			return true;
		}
		JSONArray fields = getFields(dataToParse);
		if (esRegistroBloqueado(fields)) {
			return true;
		}
		

		return false;
	}
	
	public boolean haveErrorPrincipioLista(String dataToParse) {
		JSONArray fields = getFields(dataToParse);
		//si no hay datos no quiere decir que hay error
		deleteGarbage(fields);
		Long valueY = (Long) ((JSONObject) fields.get(fields.size() - 1)).get("iY");
		String valueText = (String) ((JSONObject) fields.get(fields.size() - 1)).get("text");
		if (valueY == 23) {
			return (tieneErrorEspcial(valueText));
		} else {
			return false;
		}
	}
	
	/*
	 * Hay erroes que vienen en la linea 23 ,que no hay que darles bolilla
	 */
	public boolean tieneErrorEspcial(String value) {
		if (value == null) {
			return false;
		}
		
		if (value.toLowerCase().startsWith(errorPrincipioLista)) {
			return true;
		}
		return false;

	}
	
	public DataView getListadoFromSeleccionLookup(String screen) {
		DataView dataForView = new DataView();
		
		if(noTieneMovimientos(screen)) {
			JSONArray fields = getFields(screen);
			dataForView.addResponse(getListadoVacio(fields, false));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));
			return dataForView;
		}
		
		if (haveError(screen)) {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		} else {
			JSONArray fields = getFields(screen);
			dataForView.addResponse(getListado(fields, false));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		}
		return dataForView;
	}
	
	public boolean noTieneMovimientos(String screen) {
		JSONArray fields = getFields(screen);
		boolean noTieneMoviminetos = false;
		
		for (int i = 0, size = fields.size(); i < size; i++) {
			String value = (String) ((JSONObject) fields.get(i)).get("text");
			String tipoDato = (String) ((JSONObject) fields.get(i)).get("tipoDato");
			Long valueY = (Long) ((JSONObject) fields.get(i)).get("iY");
			Long valueX = (Long) ((JSONObject) fields.get(i)).get("iX");
			
			if(valueY == 23 && value.trim().equals("No existen Movimientos para este Legajo")) {
				noTieneMoviminetos = true;
				break;
			}
		}
		return noTieneMoviminetos;
	}

	public boolean screenConceptos(String screen) {
		JSONArray fields = getFields(screen);
		boolean isScreenConceptos = false;
		
		for (int i = 0, size = fields.size(); i < size; i++) {
			String value = (String) ((JSONObject) fields.get(i)).get("text");
			String tipoDato = (String) ((JSONObject) fields.get(i)).get("tipoDato");
			Long valueY = (Long) ((JSONObject) fields.get(i)).get("iY");
			Long valueX = (Long) ((JSONObject) fields.get(i)).get("iX");
			
			if(valueY == 22 && value.trim().equals("F10=Adicionar")) {
				isScreenConceptos = true;
				break;
			}
		}
		return isScreenConceptos;
	}
	
	public DataView getParseConceptoEdit(String screen) {
		DataView dataForView = new DataView();

		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			dataForView.addResponse(parseFieldsConcepto(fields));
			dataForView.setTypeResponse(TipoRespuestaEnum.Fields.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}

	public DataView getParseConceptoAdd(String screen) {
		DataView dataForView = new DataView();

		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			dataForView.setResponse(parseFieldsConcepto(fields));
			dataForView.setTypeResponse(TipoRespuestaEnum.Fields.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}

	/*public JSONArray parseFieldsAltaConcepto(JSONArray fields) {

		fields = deletionParseByType("UnlockKeyboard", fields);

		JSONArray parsedFields = new JSONArray();
		int start = 0;
		int i, size, j;
		for (j = 0, size = fields.size(); j < size; j++) {

			String control = (String) ((JSONObject) fields.get(j)).get("controlType");

			if (control.equalsIgnoreCase(TipoControlEnum.Input.getMessage())) {
				start = j - 1;
				break;
			}

		}

		for (i = start, size = fields.size(); i < size; i++) {
			if (fields.get(i) != null && (i + 1 < size)) {
				JSONObject field = (JSONObject) fields.get(i);
				Long cursorY = (Long) field.get("iY");
				JSONObject nextField = (JSONObject) fields.get(i + 1);
				String control = (String) field.get("controlType");
				if (!isEndList(cursorY)) {
					if (!control.equalsIgnoreCase(TipoControlEnum.Input.getMessage())) {
						if (interpreteFields.isFieldPorcentajeTest(fields, i)) {

							interpreteFields.doPorcentajeTest(parsedFields, fields, i);
							i = i + 5;
						} else if (interpreteFields.isFieldFecha(fields, i)) {

							interpreteFields.doFecha(parsedFields, fields, i);
							i = i + 5;
						} else {

							String labelValue = (String) field.get("text");
							Long cursorXInput = (Long) nextField.get("iX");
							// A continuacion le sumo 1 ,porque me di cuenta en
							// los GAP que el error que me tomaba mal las cosas
							// era este
							Long cursorYInput = (Long) nextField.get("iY") + 1;
							String value = (String) nextField.get("text");
							String lenght = (String) nextField.get("length");
							String tipoDato = (String) nextField.get("tipoDato");
							// Generalmente es Input,salvo en los casos
							// especiales de Fecha,campo extra,porcentaje y
							// tambien cuando el campo
							// a la derecha es un Label,esto quiere decir,que es
							// un campo informativo
							String typeNextField = (String) nextField.get("controlType");
							// Convierto el String InputTex a Input,porque asi
							// lo espera la vista
							if (typeNextField.equalsIgnoreCase(TipoControlEnum.Input.getMessage())) {
								typeNextField = TipoField.Input.getMessage();
							}

							parsedFields.add(interpreteFields.createNewField(labelValue, value, lenght, cursorYInput,
									cursorXInput, typeNextField, tipoDato));

							// Salteo una posicion mas
							i++;
							// Como este es un lookup,salto 1 posicion mas
							if (labelValue.startsWith("Código de Concepto")) {
								i++;

							}
						}

					} else {

					}
				} else {
					break;
				}

			} else {
				break;
			}

		}

		return parsedFields;
	}*/

	public JSONObject parseFieldsConcepto(JSONArray fields) {
		JSONArray listadoFinal = new JSONArray();

		JSONObject data = new JSONObject();
		Long valueCursorY = null;
		Long valueCursorX = null;
		Long currentYPos = null;
		JSONObject newRow = null;
		String valueText = "";
		String labelValue = "";
		String lenght = "";
		String typeNextField = "";

		fields = deletionParseByType("UnlockKeyboard", fields);

		for (int i = 0, size = fields.size(); i < size; i++) {

			String control = (String) ((JSONObject) fields.get(i)).get("controlType");
			Long iX = (Long) ((JSONObject) fields.get(i)).get("iX");
			
			if ((control.equalsIgnoreCase(TipoControlEnum.Label.getMessage()) && iX == 31) || control.equalsIgnoreCase(TipoControlEnum.Input.getMessage())) {
				newRow = new JSONObject();
				currentYPos = (Long) ((JSONObject) fields.get(i)).get("iY") + 1;
				valueCursorY = currentYPos;
				valueText = (String) ((JSONObject) fields.get(i)).get("text");
				labelValue = (String) ((JSONObject) fields.get(i-1)).get("text");
				valueCursorX = (Long) ((JSONObject) fields.get(i)).get("iX");
				lenght = (String) ((JSONObject) fields.get(i)).get("length");
				//si es importe o unidad agrego typenext Porcentaje para la logica en el getAltaConceptoSave
				if(currentYPos-1 == 13 || currentYPos-1 == 14) {
					typeNextField = TipoField.Porcentaje.getMessage();
					listadoFinal.add(interpreteFields.createNewFieldSinTrim(labelValue, valueText, lenght, valueCursorY,
							valueCursorX, typeNextField, control));
				} else {
					typeNextField = (String) ((JSONObject) fields.get(i+1)).get("controlType");
					listadoFinal.add(interpreteFields.createNewField(labelValue, valueText, lenght, valueCursorY,
							valueCursorX, typeNextField, control));
				}
				
			}
		}

		data.put("list", listadoFinal);
		return data;

	}
	
	public JSONObject getListadoVacio(JSONArray fields, boolean isLookup) {
		JSONObject data = new JSONObject();
		
		data.put("columnas", getOnlyColumnas(fields));

		data.put("list", new JSONArray());
		
		data.put("searchFields", getBusquedaFields(fields));
		
		return data;
	}
	
	public boolean isFieldPorcentajeConcepto(JSONArray fields, int i) {
		// String searchText =(String) fieldSearch.get("text");

		if ((i + 5) < fields.size()) {
			String nextFieldPorcentaje = (String) ((JSONObject) fields.get(i + 5)).get("text");

			if (nextFieldPorcentaje.equalsIgnoreCase(TipoControlEnum.SignoPorcentaje.getMessage())) {
				return true;
			}
			return false;
		} else {
			return false;
		}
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
			setErrorResponseSesionInvalida(dataForView);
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

	public boolean isFinLookup(String screen) {
		// TODO Auto-generated method stub

		if (screen != null && screen != "") {
			JSONArray fields = getFields(screen);
			deleteGarbage(fields);
			JSONObject field = (JSONObject) fields.get(fields.size() - 1);
			String fieldValue = ((String) field.get("text")).trim();

			if (fieldValue.startsWith(ErrorEnum.Fin_Lista.getMessage())) {
				return true;
			} else {
				return false;
			}
		} else {
			return false;
		}

	}
}
