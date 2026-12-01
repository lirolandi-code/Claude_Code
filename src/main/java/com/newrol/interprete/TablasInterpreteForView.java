package com.newrol.interprete;

import java.util.ArrayList;
import java.util.List;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.stereotype.Service;

import com.newrol.form.DataView;
import com.newrol.form.ErrorEnum;
import com.newrol.form.GeneralEnum;
import com.newrol.form.RowSelected;
import com.newrol.form.TipoControlEnum;
import com.newrol.form.TipoData;
import com.newrol.form.TipoField;
import com.newrol.form.TipoRespuestaEnum;

@Service("tablasInterpreteForView")
public class TablasInterpreteForView extends InterpreteForView {

	public DataView getListadoTablas(String screen) {
		DataView dataForView = new DataView();
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			fields = deletionParseByType("UnlockKeyboard", fields);
			dataForView.addResponse(parseListadoTablas(fields));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}

	private JSONObject parseListadoTablas(JSONArray fields) {
		JSONArray listadoFinal = new JSONArray();

		JSONObject data = new JSONObject();
		Long valueCursorY = null;
		Long valueCursorX = null;
		Long currentYPos = null;
		JSONObject newRow = null;
		String valueText = "";
		int opXFila = 4;
		JSONObject filas = new JSONObject();

		fields = deletionParseByType("UnlockKeyboard", fields);

		for (int i = 0, size = fields.size(); i < size; i++) {

			Long iY = (Long) ((JSONObject) fields.get(i)).get("iY");

			if (iY >= 10) {
				String control = (String) ((JSONObject) fields.get(i)).get("controlType");

				if (control.equalsIgnoreCase(TipoControlEnum.Input.getMessage())) {
					for (int j = 0; j < opXFila; j++) {
						newRow = new JSONObject();
						currentYPos = (Long) ((JSONObject) fields.get(i + j)).get("iY") + 1;
						valueCursorY = currentYPos;
						valueText = (String) ((JSONObject) fields.get(i + j)).get("text");
						valueCursorX = (Long) ((JSONObject) fields.get(i + j)).get("iX");
						filas.put(j, createNewItem(newRow, valueText, valueCursorY, valueCursorX));
					}

					listadoFinal.add(filas);
					filas = new JSONObject();
					i = i + 3;
				}
			}
		}

		data.put("list", listadoFinal);
		return data;

	}

	public DataView getListadoNuevaTabla(String screen) {
		DataView dataForView = new DataView();
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			fields = deletionParseByType("UnlockKeyboard", fields);
			dataForView.addResponse(parseListadoNuevaTabla(fields));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}

	private JSONObject parseListadoNuevaTabla(JSONArray fields) {
		JSONArray listadoFinal = new JSONArray();

		JSONObject data = new JSONObject();
		Long valueCursorY = null;
		Long valueCursorX = null;
		Long currentYPos = null;
		JSONObject newRow = null;
		String valueText = "";

		for (int i = 0, size = fields.size(); i < size; i++) {
			Long iX = (Long) ((JSONObject) fields.get(i)).get("iX");
			if (iX == 34) {
				newRow = new JSONObject();
				currentYPos = (Long) ((JSONObject) fields.get(i)).get("iY") + 1;
				valueCursorY = currentYPos;
				valueText = (String) ((JSONObject) fields.get(i)).get("text");
				valueCursorX = (Long) ((JSONObject) fields.get(i)).get("iX") + 1;
				listadoFinal.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));
			}
		}

		data.put("list", listadoFinal);
		return data;
	}

	public DataView getFormNewTablaCampos(String screen) {
		DataView dataForView = new DataView();
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			fields = deletionParseByType("UnlockKeyboard", fields);
			dataForView.addResponse(parseListadoNuevaTablaCampos(fields));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}

	private JSONObject parseListadoNuevaTablaCampos(JSONArray fields) {
		JSONArray listadoFinal = new JSONArray();

		JSONObject data = new JSONObject();
		Long valueCursorY = null;
		Long valueCursorX = null;
		Long currentYPos = null;
		JSONObject newRow = null;
		String valueText = "";

		for (int i = 0, size = fields.size(); i < size; i++) {
			Long iX = (Long) ((JSONObject) fields.get(i)).get("iX");
			Long iY = (Long) ((JSONObject) fields.get(i)).get("iY");
			
			if (iX == 25 && iY != 8) {
				newRow = new JSONObject();
				currentYPos = (Long) ((JSONObject) fields.get(i)).get("iY") + 1;
				valueCursorY = currentYPos;
				valueText = (String) ((JSONObject) fields.get(i)).get("text");
				valueCursorX = (Long) ((JSONObject) fields.get(i)).get("iX") + 1;
				listadoFinal.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));
			}
		}

		data.put("list", listadoFinal);
		return data;
	}

	public DataView getListadoVisualizar(String screen) {
		DataView dataForView = new DataView();
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			fields = deletionParseByType("UnlockKeyboard", fields);
			dataForView.addResponse(parseListadoVisualizar(fields));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}

	private JSONObject parseListadoVisualizar(JSONArray fields) {
		JSONArray listadoFinal = new JSONArray();

		JSONObject data = new JSONObject();
		Long valueCursorY = null;
		Long valueCursorX = null;
		Long currentYPos = null;
		JSONObject newRow = null;
		String valueText = "";
		int opXFila = 3;
		int column = 0;
		int filaConDatos = 9; //primer fila con datos
		JSONObject fila = new JSONObject();
		JSONArray datos = new JSONArray();
		JSONArray filas = new JSONArray();

		for (int i = 0, size = fields.size(); i < size; i++) {
			Long iX = (Long) ((JSONObject) fields.get(i)).get("iX");

			if (iX == 24) {
				newRow = new JSONObject();
				currentYPos = (Long) ((JSONObject) fields.get(i)).get("iY") + 1;
				valueCursorY = currentYPos;
				valueText = (String) ((JSONObject) fields.get(i)).get("text");
				valueCursorX = (Long) ((JSONObject) fields.get(i)).get("iX") + 1;
				listadoFinal.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));
			}

			Long iY = (Long) ((JSONObject) fields.get(i)).get("iY");

			if (8 < iY && filaConDatos == iY) {
				for (int k = 0; k < opXFila; k++) {
					valueText = (String) ((JSONObject) fields.get(i + k)).get("text");
					newRow = new JSONObject();
					currentYPos = (Long) ((JSONObject) fields.get(i + k)).get("iY") + 1;
					valueCursorY = currentYPos;
					valueCursorX = (Long) ((JSONObject) fields.get(i + k)).get("iX");

					fila.put(column, createNewItem(newRow, valueText, valueCursorY, valueCursorX));
					column++;
				}
				
				column = 0;
				filas.add(fila);
				fila = new JSONObject();
				i = i + 2;
				filaConDatos++;
			}

		}
		
		data.put("list", listadoFinal);
		data.put("filas", filas);
		
		return data;
	}

	public DataView getFormEditar(String screen) {
		DataView dataForView = new DataView();
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			fields = deletionParseByType("UnlockKeyboard", fields);
			dataForView.addResponse(parseFormEditar(fields));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}

	private JSONObject parseFormEditar(JSONArray fields) {
		JSONArray listadoFinal = new JSONArray();

		JSONObject data = new JSONObject();
		Long valueCursorY = null;
		Long valueCursorX = null;
		Long currentYPos = null;
		JSONObject newRow = null;
		String valueText = "";

		for (int i = 0, size = fields.size(); i < size; i++) {
			Long iX = (Long) ((JSONObject) fields.get(i)).get("iX");
			if (iX == 34) {
				newRow = new JSONObject();
				currentYPos = (Long) ((JSONObject) fields.get(i)).get("iY") + 1;
				valueCursorY = currentYPos;
				valueText = (String) ((JSONObject) fields.get(i)).get("text");
				valueCursorX = (Long) ((JSONObject) fields.get(i)).get("iX") + 1;
				listadoFinal.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));
			}
		}

		data.put("list", listadoFinal);
		return data;
	}

	public DataView getListTablaEditar(String screen) {
		DataView dataForView = new DataView();
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			fields = deletionParseByType("UnlockKeyboard", fields);
			dataForView.addResponse(parseListEditar(fields));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}

	private JSONObject parseListEditar(JSONArray fields) {
		//JSONArray listado = new JSONArray();

		JSONObject data = new JSONObject();
		Long valueCursorY = null;
		Long valueCursorX = null;
		Long currentYPos = null;
		JSONObject newRow = null;
		String valueText = "";
		int opXFila = 4;
		int column = 0;
		int filaConDatos = 13; //primer fila con datos
		JSONObject fila = new JSONObject();
		JSONArray datos = new JSONArray();
		JSONArray filas = new JSONArray();

		for (int i = 0, size = fields.size(); i < size; i++) {
			Long iX = (Long) ((JSONObject) fields.get(i)).get("iX");
			Long iY = (Long) ((JSONObject) fields.get(i)).get("iY");
			
			if (iX == 24 && iY < 7) { //datos
				newRow = new JSONObject();
				currentYPos = (Long) ((JSONObject) fields.get(i)).get("iY") + 1;
				valueCursorY = currentYPos;
				valueText = (String) ((JSONObject) fields.get(i)).get("text");
				valueCursorX = (Long) ((JSONObject) fields.get(i)).get("iX") + 1;
				datos.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));
			}

			if (13 <= iY && filaConDatos == iY) {
				for (int k = 0; k < opXFila; k++) {
					valueText = (String) ((JSONObject) fields.get(i + k)).get("text");
					newRow = new JSONObject();
					currentYPos = (Long) ((JSONObject) fields.get(i + k)).get("iY") + 1;
					valueCursorY = currentYPos;
					valueCursorX = (Long) ((JSONObject) fields.get(i + k)).get("iX") + 1;

					fila.put(column, createNewItem(newRow, valueText, valueCursorY, valueCursorX));
					column++;
				}
				
				column = 0;
				filas.add(fila);
				fila = new JSONObject();
				i = i + 3;
				filaConDatos++;
			}

		}
		
		data.put("datos", datos);
		data.put("filas", filas);
		
		return data;
	}

	public DataView getListadoCodTabla(String screen) {
		DataView dataForView = new DataView();
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			dataForView.addResponse(parseListCodTabla(fields));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}

	private JSONObject parseListCodTabla(JSONArray fields) {
		JSONArray listadoFinal = new JSONArray();

		JSONObject data = new JSONObject();
		Long valueCursorY = null;
		Long valueCursorX = null;
		Long currentYPos = null;
		JSONObject newRow = null;
		String valueText = "";
		// int cantidadFilas = 12;
		int opXFila = 3;
		JSONObject filas = new JSONObject();

		fields = deletionParseByType("UnlockKeyboard", fields);

		for (int i = 0, size = fields.size(); i < size; i++) {

			String control = (String) ((JSONObject) fields.get(i)).get("controlType");

			if (control.equalsIgnoreCase(TipoControlEnum.Input.getMessage())) {
				for (int j = 0; j < opXFila; j++) {
					newRow = new JSONObject();
					currentYPos = (Long) ((JSONObject) fields.get(i + j)).get("iY") + 1;
					valueCursorY = currentYPos;
					valueText = (String) ((JSONObject) fields.get(i + j)).get("text");
					valueCursorX = (Long) ((JSONObject) fields.get(i + j)).get("iX");
					filas.put(j, createNewItem(newRow, valueText, valueCursorY, valueCursorX));
				}

				listadoFinal.add(filas);
				filas = new JSONObject();
				// i = i + 2;
			}
		}

		data.put("list", listadoFinal);
		return data;
	}

}