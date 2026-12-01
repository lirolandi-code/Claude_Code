package com.newrol.interprete;

import java.util.ArrayList;
import java.util.List;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.stereotype.Service;

import com.newrol.form.DataView;
import com.newrol.form.GeneralEnum;
import com.newrol.form.TipoControlEnum;
import com.newrol.form.TipoData;
import com.newrol.form.TipoField;
import com.newrol.form.TipoRespuestaEnum;

@Service("liquidacionesCierreInterpreteForView")
public class LiquidacionesCierreInterpreteForView extends InterpreteForView {

	public JSONObject parseListado(JSONArray fields) {
		// Test
		JSONArray listadoFinal = new JSONArray();

		JSONObject data = new JSONObject();
		JSONObject newListElements = new JSONObject();
		int start = 0;
		Long valueCursorY = null;
		Long valueCursorX = null;
		Long currentYPos = null;
		int column = 0;
		JSONObject newRow = null;
		String valueText = "";
		String tipoDatoColumna;
		String controlType, type;

		boolean listStartFound = false;
		for (int i = 0, size = fields.size(); i < size; i++) {
			String value = (String) ((JSONObject) fields.get(i)).get("text");

			if (listStartFound == true) {
				String control = (String) ((JSONObject) fields.get(i)).get("controlType");

				if (control.equalsIgnoreCase(TipoControlEnum.Input.getMessage())) {
					start = i;
					break;
				}
			} else {
				if (value.trim().toUpperCase().startsWith("OP")) {
					listStartFound = true;

				}
			}

		}

		for (int i = start, size = fields.size(); i < size; i++) {
			controlType = (String) ((JSONObject) fields.get(i)).get("controlType");

			newRow = new JSONObject();
			column = 0;

			if (controlType.equalsIgnoreCase(TipoField.Input_Text.getMessage())) {
				for (int j = 0, cant = 8; j < cant; j++) {
					type = (String) ((JSONObject) fields.get(i + j)).get("type");
					if (!(type.toUpperCase().startsWith(TipoControlEnum.UnlockShort.getMessage()))) {
						newRow = new JSONObject();
						currentYPos = (Long) ((JSONObject) fields.get(i + j)).get("iY") + 1;
						valueCursorY = currentYPos;
						valueText = (String) ((JSONObject) fields.get(i + j)).get("text");
						valueCursorX = (Long) ((JSONObject) fields.get(i + j)).get("iX") + 1;
						tipoDatoColumna = (String) ((JSONObject) fields.get(i + j)).get("tipoDato");

						newListElements.put(column, createNewItem(newRow, valueText, valueCursorY, valueCursorX));
						column++;
					} else {
						i++;
						j--;
					}

				}
				i = i + 8;
			} else {
				break;
			}

			listadoFinal.add(newListElements);
			newListElements = new JSONObject();
		}

		data.put("list", listadoFinal);

		return data;

	}

	public JSONObject parseFieldsLiquidacion(JSONArray fields) {

		JSONArray listadoFinal = new JSONArray();

		JSONObject data = new JSONObject();
		Long valueCursorY = null;
		Long valueCursorX = null;
		Long currentYPos = null;
		JSONObject newRow = null;
		String valueText = "";

		for (int i = 0, size = fields.size(); i < size; i++) {

			String text = (String) ((JSONObject) fields.get(i)).get("text");

			if (text.trim().startsWith("Empresa") || text.trim().startsWith("Descrip")) {
				newRow = new JSONObject();
				currentYPos = (Long) ((JSONObject) fields.get(i+1)).get("iY") + 1;
				valueCursorY = currentYPos;
				valueText = (String) ((JSONObject) fields.get(i+1)).get("text");
				valueCursorX = (Long) ((JSONObject) fields.get(i+1)).get("iX");
				listadoFinal.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));
			
			}else if(text.trim().startsWith("*SI/*NO")){
				newRow = new JSONObject();				
				int j = 1;
				String type = (String) ((JSONObject) fields.get(i-j)).get("type");
				if(type.toUpperCase().startsWith(TipoControlEnum.Unlock.getMessage())){
					j = 2;
				}
				currentYPos = (Long) ((JSONObject) fields.get(i-j)).get("iY") + 1;
				valueCursorY = currentYPos;
				valueText = (String) ((JSONObject) fields.get(i-j)).get("text");
				valueCursorX = (Long) ((JSONObject) fields.get(i-j)).get("iX");
				listadoFinal.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));
				j = 1;
			}
			
		}

		data.put("list", listadoFinal);
		return data;
	}

	public DataView getListadoPrincipalLookup(String screen) {
		DataView dataForView = new DataView();
		// if (!haveError(screen)){
		// TAREAS hasta que Rol it no diga,no se controlan los errores.Solo el
		// de Sesion

		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			deleteGarbage(fields);
			dataForView.addResponse(getListado(fields, true));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());

		} else {
			setErrorResponseSesionInvalida(dataForView);
		}
		return dataForView;
	}

	public DataView getListado(String screen) {
		DataView dataForView = new DataView();

		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			dataForView.addResponse(parseListado(fields));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}

	public Boolean isConfirma(String screen) {
		JSONArray fields = getFields(screen);
		JSONObject elementoConfirma = (JSONObject) fields.get(fields.size() - 3);
		String textoConfirma = (String) elementoConfirma.get("text");
		if (textoConfirma.equalsIgnoreCase(TipoControlEnum.F1_Confirma.getMessage()))
			return true;
		return false;
	}

	public DataView getFieldsParsed(String screen) {
		DataView dataForView = new DataView();

		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			dataForView.addResponse(parseFieldsLiquidacion(fields));
			dataForView.setTypeResponse(TipoRespuestaEnum.Fields.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));
		}
		return dataForView;
	}

	public DataView hasAnyError(String dataToParse) {
		DataView dataView = null;
		if (haveError(dataToParse)) {
			dataView = new DataView();
			dataView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
		}
		if (finSesion(dataToParse)) {
			dataView = new DataView();
			dataView.setTypeResponse(TipoRespuestaEnum.Sesion_Invalida.getMessage());
		}
		return dataView;
	}
}
