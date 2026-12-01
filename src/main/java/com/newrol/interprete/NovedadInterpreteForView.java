package com.newrol.interprete;

import java.text.ParseException;
import java.util.List;
import java.util.Map;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import com.newrol.exceptions.ConnectorException;
import com.newrol.form.DataView;
import com.newrol.form.Seccion;
import com.newrol.form.TipoRespuestaEnum;
import com.newrol.form.TipoSeccionEnum;

public class NovedadInterpreteForView extends InterpreteForView {

	public DataView getDataSeccion(String dataToParse, String proximaSeccion) throws ParseException {
		// TODO Auto-generated method stub
		if (proximaSeccion.equals(TipoSeccionEnum.Principal.getValue().toString())) {
			return getDataSeccionPrincipal(dataToParse);
		}
		if (proximaSeccion.equals(TipoSeccionEnum.Periodo.getValue().toString())) {
			return getDataSeccionPeriodo(dataToParse);
		}
		if (proximaSeccion.equals(TipoSeccionEnum.Licencia.getValue().toString())) {
			return getDataSeccionLicencia(dataToParse);
		}
		if (proximaSeccion.equals(TipoSeccionEnum.PeriodoJustificado.getValue().toString())) {
			return getDataSeccionPeriodoJustificado(dataToParse);
		}
		if (proximaSeccion.equals(TipoSeccionEnum.PeriodoJustificadoConleyenda.getValue().toString())) {
			return getDataSeccionPeriodoJustificadoConLeyenda(dataToParse);
		}
		if (proximaSeccion.equals(TipoSeccionEnum.PeriodoFull.getValue().toString())) {
			return getDataSeccionPeriodoFull(dataToParse);
		}
		if (proximaSeccion.equals(TipoSeccionEnum.ConfirmacionDomicilio.getValue().toString())) {
			return getDataSeccionDomicilio(dataToParse);
		}
		if (proximaSeccion.equals(TipoSeccionEnum.Familiar.getValue().toString())) {
			return getDataSeleccionFamiliar(dataToParse);
		}
		if (proximaSeccion.equals(TipoSeccionEnum.FinSecciones.getValue().toString())) {
			return getFinSecciones(dataToParse);
		}

		return null;
	}

	private DataView getFinSecciones(String dataToParse) {
		DataView dataForView = new DataView();
		if (!haveError(dataToParse)) {
			dataForView.setResponseString("Guardado con Exito");
			dataForView.setTypeResponse(TipoRespuestaEnum.NovedadGuardada.getMessage());
		} else {
			setErrorResponse(dataForView, dataToParse);
		}
		return dataForView;
	}

	private DataView getDataSeccionPeriodoFull(String dataToParse) {
		DataView dataForView = new DataView();
		if (!haveError(dataToParse)) {
			JSONArray fields = getFields(dataToParse);
			deleteGarbage(fields);
			// parseDate("Fecha",fields);
			dataForView.addResponseMap(getParsedFields(fields, 2));
			dataForView.addValueToResponse("seccionId", TipoSeccionEnum.PeriodoFull.getValue());

		} else {
			setErrorResponse(dataForView, dataToParse);

		}
		return dataForView;
	}

	private DataView getDataSeccionPeriodoJustificado(String dataToParse) {
		DataView dataForView = new DataView();
		if (!haveError(dataToParse)) {
			JSONArray fields = getFields(dataToParse);
			deletionParseByText("dd mm aaaa", fields);
			deleteGarbage(fields);
			parseDate("Hasta", fields);
			parseDate("Desde", fields);
			parseDate("Fecha", fields);
			dataForView.addResponseMap(getParsedFields(fields, 9));
			dataForView.addValueToResponse("seccionId", TipoSeccionEnum.PeriodoJustificado.getValue());

		} else {
			setErrorResponse(dataForView, dataToParse);
		}
		return dataForView;
	}

	private DataView getDataSeccionPeriodoJustificadoConLeyenda(String dataToParse) {
		DataView dataForView = new DataView();
		if (!haveError(dataToParse)) {
			// ww
			JSONArray fields = getFields(dataToParse);
			deletionParseByText("dd mm aaaa", fields);
			deleteGarbage(fields);
			parseDate("Fecha", fields);
			parseDate("Hasta", fields);
			parseDate("Desde", fields);
			joinData("Justificado", fields, 3, "");
			joinData("Tiene acreditado", fields, 8, "  ");
			dataForView.addResponseMap(getParsedFields(fields, 8));
			dataForView.addValueToResponse("seccionId", TipoSeccionEnum.PeriodoJustificadoConleyenda.getValue());
		} else {
			setErrorResponse(dataForView, dataToParse);
		}

		return dataForView;
	}

	private DataView getDataSeccionLicencia(String dataToParse) {
		DataView dataForView = new DataView();
		if (!haveError(dataToParse)) {
			JSONArray fields = getFields(dataToParse);
			deleteGarbage(fields);
			dataForView.addResponse(getListado(fields, false));
			dataForView.addValueToResponse("seccionId", TipoSeccionEnum.Licencia.getValue());
		} else {
			setErrorResponse(dataForView, dataToParse);
		}
		return dataForView;
	}

	public DataView getDataSeccionPeriodo(String dataToParse) {
		DataView dataForView = new DataView();
		if (!haveError(dataToParse)) {
			JSONArray fields = getFields(dataToParse);
			deletionParseByText("dd mm aaaa", fields);
			deleteGarbage(fields);
			parseDate("Hasta", fields);
			parseDate("Desde", fields);
			// joinData("Justificado",fields,3,"");
			dataForView.addResponseMap(getParsedFields(fields, 11));
			dataForView.addValueToResponse("seccionId", TipoSeccionEnum.Periodo.getValue());

		} else {
			setErrorResponse(dataForView, dataToParse);

		}
		return dataForView;
	}

	public DataView getDataSeccionPrincipal(String dataToParse) {
		// getErrorMessage()
		DataView dataForView = new DataView();
		if (!haveError(dataToParse)) {
			dataForView.addResponseMap(getParsedFields(dataToParse, 0));
		} else {
			setErrorResponse(dataForView, dataToParse);

		}
		return dataForView;
	}

	public DataView getDataGeneric(String dataToParse) {
		// getErrorMessage()
		DataView dataForView = new DataView();
		if (!haveError(dataToParse)) {
			JSONArray fields = getFields(dataToParse);
			dataForView.addResponseMap(getParsedFields(fields, 0));
		} else {
			setErrorResponse(dataForView, dataToParse);

		}
		return dataForView;
	}

	public DataView getDataSeccionDomicilio(String dataToParse) {
		DataView dataForView = new DataView();
		if (!haveError(dataToParse)) {
			JSONArray fields = getFields(dataToParse);
			deleteGarbage(fields);
			parseDate("Hasta", fields);
			// parseDate("Hasta",fields);
			// joinData("Otro Domicilio",fields,3,"");
			dataForView.addResponseMap(getParsedFields(fields, 0));
			dataForView.addValueToResponse("seccionId", TipoSeccionEnum.ConfirmacionDomicilio.getValue());

		} else {
			setErrorResponse(dataForView, dataToParse);

		}
		return dataForView;
	}

	public String getDataSeccionLicencia() {
		return null;
	}

	public String getDataSeccionPrincipa() {
		return null;
	}

	public void getAltaNovedad(String fakeResponse) {
		// TODO Auto-generated method stub

	}

	public DataView getDataSeleccionAgenteNovedad(String dataToParse) {
		DataView dataForView = new DataView();
		if (!haveError(dataToParse)) {
			JSONArray fields = getFields(dataToParse);
			deleteGarbage(fields);
			// Hago primero esta operacion,para que quede seteada la informacion
			joinData("Dependencia", fields, 2, " ");
			parseDate("Fec.Nove", fields);
			String[] keys = new String[3];
			keys[0] = "Dependencia";
			keys[1] = "Agente";
			// Se pone la Key asi,y no como en el Parse Date,porque dentro del
			// metodo getUniqueFields,se borran los puntos
			keys[2] = "FecNove";
			// dataForView.addResponse(getParsedFields(dataToParse,0));
			dataForView.addResponseMap(getUniqueFields(fields, keys));

		} else {
			setErrorResponse(dataForView, dataToParse);
		}
		return dataForView;

	}

	public Map<String, String> getHeaderData(String dataToParse) {
		DataView dataForView = new DataView();
		JSONArray fields = getFields(dataToParse);
		deleteGarbage(fields);
		String[] keys = new String[3];
		keys[0] = "Novedad";
		// dataForView.addResponse(getParsedFields(dataToParse,0));
		return getUniqueFields(fields, keys);

	}

	public DataView getDataSeleccionFamiliar(String response) {
		DataView dataForView = new DataView();
		if (!haveError(response)) {
			JSONArray fields = getFields(response);
			deleteGarbage(fields);
			dataForView.addResponse(getListado(fields, false));
			dataForView.addValueToResponse("seccionId", TipoSeccionEnum.Familiar.getValue());
		} else {
			setErrorResponse(dataForView, response);
		}
		return dataForView;

	}

	public DataView getDataAltaNovedad(String dataToParse) {
		// TODO Auto-generated method stub
		DataView dataForView = new DataView();
		if (!haveError(dataToParse)) {
			JSONArray fields = getFields(dataToParse);
			parseDate("Fecha", fields);
			dataForView.addResponseMap(getParsedFields(dataToParse, 0));
		} else {
			setErrorResponse(dataForView, dataToParse);
		}
		return dataForView;
	}

	public DataView getNovedadSinFirmar(String dataToParse) {
		// TODO Auto-generated method stub
		DataView dataForView = new DataView();
		if (!haveError(dataToParse)) {
			JSONArray fields = getFields(dataToParse);
			deleteGarbage(fields);
			joinData("Novedad", fields, 2, " ");
			joinData("Período", fields, 3, " ");
			dataForView.addResponseMap(getParsedFields(fields, 6));
		} else {
			setErrorResponse(dataForView, dataToParse);
		}
		return dataForView;
	}

	public DataView getFirmaNovedad(String dataToParse) {
		// TODO Auto-generated method stub
		DataView dataForView = new DataView();
		if (!haveError(dataToParse)) {
			JSONArray fields = getFields(dataToParse);
			deleteGarbage(fields);
			// deletionParseByPosition(12,fields);
			joinData("Novedad", fields, 2, " ");
			joinData("Período", fields, 3, " ");
			dataForView.addResponseMap(getParsedFields(fields, 6));
		} else {
			setErrorResponse(dataForView, dataToParse);
		}
		return dataForView;
	}

	public boolean isPantallaNovedadesSinFirma(String screen) {
		// TODO Auto-generated method stub
		if (screen != null) {
			JSONArray fields = getFields(screen);
			deleteGarbage(fields);
			JSONObject field = (JSONObject) fields.get(fields.size() - 1);
			String fieldValue = (String) field.get("text");
			if (fieldValue.equalsIgnoreCase("F10=Alta Novedad")) {
				return true;
			} else {
				return false;
			}
		} else {
			return false;
		}

	}

	public boolean isPantallaFirmaNovedades(String screen) {
		if (screen != null) {
			JSONArray fields = getFields(screen);
			deleteGarbage(fields);
			JSONObject field = (JSONObject) fields.get(1);
			String fieldValue = (String) field.get("text");
			if (fieldValue.equalsIgnoreCase("Situar X Dependencia.")) {
				return true;
			} else {
				return false;
			}
		} else {
			return false;
		}
	}

	public boolean isPantallaForCall(String screen) {
		// TODO Auto-generated method stub
		try {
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
		} catch (Exception exception) {
			try {
				throw new ConnectorException("Fin Sesion");
			} catch (ConnectorException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		return false;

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

	public boolean isPantallaMenuGeneral(String screen) {
		// TODO Auto-generated method stub

		if (screen != null) {
			JSONArray fields = getFields(screen);
			deleteGarbage(fields);
			JSONObject field = (JSONObject) fields.get(0);
			String fieldValue = (String) field.get("text");
			if (fieldValue.equalsIgnoreCase("MN0000")) {
				return true;
			} else {
				return false;
			}
		} else {
			return false;
		}

	}

	public DataView getNovedadesSinFirma(String screen) {
		DataView dataForView = new DataView();
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			deleteGarbage(fields);
			dataForView.addResponse(getListado(fields, false));
		} else {
			setErrorResponse(dataForView, screen);
		}
		return dataForView;
	}

	public DataView checkErrores(String screen) {
		DataView dataForView = new DataView();

		if (haveError(screen)) {
			setErrorResponse(dataForView, screen);
		}
		return dataForView;
	}

	public DataView getAgentes(String screen) {
		DataView dataForView = new DataView();
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			deleteGarbage(fields);
			dataForView.addResponse(getListado(fields, false));
		} else {
			setErrorResponse(dataForView, screen);
		}
		return dataForView;
	}

	public DataView getFirmaNovedades(String screen) {
		DataView dataForView = new DataView();
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			deleteGarbage(fields);
			dataForView.addResponse(getListado(fields, false));
		} else {
			setErrorResponse(dataForView, screen);
		}
		return dataForView;
	}

	public DataView getListado(String screen) {
		DataView dataForView = new DataView();
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			deleteGarbage(fields);
			dataForView.addResponse(getListado(fields, false));
		} else {
			setErrorResponse(dataForView, screen);
		}
		return dataForView;
	}

	public DataView getListadoLookup(String screen) {
		DataView dataForView = new DataView();
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			deleteGarbage(fields);
			dataForView.addResponse(getListado(fields, true));
		} else {
			setErrorResponse(dataForView, screen);
		}
		return dataForView;
	}

	public DataView pudoSalir(String screen) {
		DataView dataForView = new DataView();
		if (!haveError(screen)) {
			dataForView.setTypeResponse(TipoRespuestaEnum.Succ.getMessage());

		} else {
			setErrorResponse(dataForView, screen);
		}
		return dataForView;
	}

	public DataView getContinue(String screen) {
		DataView dataForView = new DataView();
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			dataForView.addResponse(fields);
		} else {
			setErrorResponse(dataForView, screen);
		}
		return dataForView;
	}

	public DataView getMenu(List list) {
		DataView dataForView = new DataView();
		dataForView.addResponse(list);

		return dataForView;
	}

	public boolean isPantallaConfirmar(String screen) {
		if (screen != null) {
			JSONArray fields = getFields(screen);
			deleteGarbage(fields);
			JSONObject field = (JSONObject) fields.get(2);
			String fieldValue = ((String) field.get("text")).trim();

			return (fieldValue.equalsIgnoreCase("Se han producido"));
		} else {
			return false;
		}
	}
}
