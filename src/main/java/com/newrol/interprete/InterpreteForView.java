package com.newrol.interprete;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

import com.newrol.form.DataView;
import com.newrol.form.GeneralEnum;
import com.newrol.form.TipoControlEnum;
import com.newrol.form.TipoErrores;
import com.newrol.form.TipoRespuestaEnum;

public class InterpreteForView extends InterpreteConnector {
	public String getSessionId(String data) {
		JSONObject result = getJsonValue(data);
		if (result != null) {
			String sessionId = (String) result.get("sessionId");
			return sessionId;
		} else {
			return "Error";
		}

	}

	public void setErrorResponse(DataView dataForView, String dataToParse) {
		// Si el Error lo mando yo desde el conector,viene en forma literal,si
		// viene por el servidor AS400,viene en una linea especial
		JSONArray fields = getFields(dataToParse);

		if (dataToParse.equalsIgnoreCase("Error sesion invalidaAAAAA")) {
			setErrorResponseSesionInvalida(dataForView);
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());

		} else if (finSesion(dataToParse)) {
			dataForView.setTypeResponse(TipoRespuestaEnum.Sesion_Invalida.getMessage());
			dataForView.setError("Sesion Invalida");

		} else if (dataToParse.startsWith("Error")) {
			dataForView.setError(dataToParse);
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());

		} else if (esRegistroBloqueado(fields) == true) {
			dataForView.setError(TipoRespuestaEnum.SesionBloqueada.getMessage());
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
		} else {
			dataForView.setError(getErrorMessage(dataToParse));
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
		}
	}

	// Hay 2 maneras que podriamos detectar que la sesion esta Rota
	public boolean finSesion(String dataToParse) {
		if (dataToParse.startsWith("Error-Error Connection reset by peer: socket write error")) {
			return true;
		}
		JSONArray fields = getFields(dataToParse);
		if (fields.size() == 1) {
			JSONObject firstField = (JSONObject) fields.get(0);
			String fieldValue = ((String) firstField.get("type")).toUpperCase().trim();
			if (fieldValue.startsWith(TipoControlEnum.Unlock.getMessage())) {
				return true;
			} else {
				return false;
			}

		}

		return false;

	}

	public void setErrorResponseSesionInvalida(DataView dataForView) {

		dataForView.setError("Sesion Invalida");
		dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
	}

	public void getErrorResponseSesionInvalida() {
		DataView dataForView = new DataView();
		dataForView.setError("Sesion Invalida");
		dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
	}

	public DataView getConnectionStatus(String data) {
		String sessionId = getSessionId(data);
		DataView dataForView = new DataView();

		if (haveLoginError(data)) {
			dataForView.setError(GeneralEnum.Login_Error_Friendly.getMessage());
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());

		} else {
			dataForView.setResponseString(sessionId);
		}

		return dataForView;
	}

	/*
	 * public boolean haveError( String dataToParse){ //Alguns errores vienen en
	 * un String Literal if (dataToParse.startsWith("Error")){ return true; }
	 * JSONArray fields=getFields(dataToParse); deleteGarbage(fields); Long
	 * valueY=(Long) ((JSONObject)fields.get(fields.size()-1)).get("iY");
	 * 
	 * if (valueY==23 ){ return true; }else{ return false; } }
	 */
	public boolean haveError(String dataToParse) {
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
		deleteGarbage(fields);
		Long valueY = (Long) ((JSONObject) fields.get(fields.size() - 1)).get("iY");
		String valueText = (String) ((JSONObject) fields.get(fields.size() - 1)).get("text");
		if (valueY == 23) {
			if (avoidError(valueText)) {
				return false;
			} else {
				return true;
			}

		} else {
			return false;
		}
	}

	/*
	 * Hay erroes que vienen en la linea 23 ,que no hay que darles bolilla
	 */
	public boolean avoidError(String value) {
		if (value == null) {
			return false;
		}
		if (value.equalsIgnoreCase(TipoErrores.Principio_Lista.getMessage()) 
				|| value.equalsIgnoreCase(TipoErrores.Limite_Lista.getMessage())
				|| value.toUpperCase().startsWith(TipoErrores.CopyRight.getMessage())
				|| value.toUpperCase().startsWith(TipoErrores.CopyRight_2.getMessage())
				|| value.toUpperCase().startsWith(TipoErrores.CopyRight_3.getMessage())
				|| value.toUpperCase().startsWith(TipoErrores.No_Liquidaciones.getMessage())) {
			return true;
		}
		return false;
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

	// Sabemos que el Conector manda los errores asi.Se utiliza generalmente
	// cuando pasamos de una pantalla a otra y queremos
	// verificar solamente si hay errores del lado del conector.Ya que si
	// estabamos en una pantalla que nos devolvia error por un campo que no
	// se lleno o por un codigo invalido,en el Refresh,nos trae esta info,pero
	// no nos interesa,porque igualmente nos queremos mover de seccion
	public boolean haveErrorFromConnector(String dataToParse) {
		// Alguns errores vienen en un String Literal
		if (dataToParse.startsWith("Error")) {
			return true;
		} else {
			return false;
		}
	}

	public boolean haveLoginError(String dataToParse) {
		JSONArray fields = getFields(dataToParse);
		deleteGarbage(fields);
		if (fields.isEmpty()) {
			return false;
		}
		String value = (String) ((JSONObject) fields.get(fields.size() - 1)).get("text");

		if (value.toUpperCase().trim().startsWith(GeneralEnum.Login_Error.getMessage())
				|| value.toUpperCase().trim().startsWith(GeneralEnum.Login_Error2.getMessage())
				|| value.toUpperCase().trim().startsWith(GeneralEnum.Incorrect_Password.getMessage())) {
			return true;
		} else {
			return false;
		}
	}

	public void deleteGarbage(JSONArray fields) {
		deletionParseByText("ó", fields);
		deletionParseByText("Ñ", fields);
		deletionParseByText("í", fields);
		deletionParseByText("ñ", fields);
		deletionParseByType("UnlockKeyboard", fields);
	}

	public String getErrorMessage(String data) {
		JSONArray fields = getFields(data);
		Long valueY = (Long) ((JSONObject) fields.get(fields.size() - 1)).get("iY");

		if (valueY == 23) {
			return (String) ((JSONObject) fields.get(fields.size() - 1)).get("text");
		} else {
			return "";
		}

	}

	public DataView hasSesionError(String dataToParse) {
		DataView dataView = null;
		if (finSesion(dataToParse)) {
			dataView = new DataView();
			dataView.setTypeResponse(TipoRespuestaEnum.Sesion_Invalida.getMessage());
		}
		return dataView;
	}

	/*
	 * Condicion para que sea bloqueado
	 */
	public boolean esRegistroBloqueado(JSONArray fields) {
		String valueText = (String) ((JSONObject) fields.get(fields.size() - 1)).get("text");
		if (valueText.equalsIgnoreCase(TipoErrores.INTRO.getMessage())) {
			for (int i = 0, size = fields.size(); i < size; i++) {

				String text = (String) ((JSONObject) fields.get(i)).get("text");
				if (text.equalsIgnoreCase(TipoErrores.NODISPONIBLES.getMessage())
						|| text.equalsIgnoreCase(TipoErrores.NOHALLADOS.getMessage())) {

					return true;

				}
			}
		}
		return false;
	}
}
