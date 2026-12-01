package com.newrol.interprete;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.stereotype.Service;

import com.newrol.form.DataView;
import com.newrol.form.TipoControlEnum;
import com.newrol.form.TipoData;
import com.newrol.form.TipoErrores;
import com.newrol.form.TipoRespuestaEnum;

@Service("gapInterpreteForView")
public class GapInterpreteForView extends InterpreteForView {

	public DataView getListado(String screen, boolean isLookup) {
		DataView dataForView = new DataView();
		
		if (haveErrorPrincipioLista(screen)) {
			JSONArray fields = getFields(screen);
			dataForView.addResponse(getListadoVacio(fields, false));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));
			return dataForView;
		}
		
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			deleteGarbage(fields);
			dataForView.addResponse(getListado(fields, isLookup));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			setErrorResponse(dataForView, screen);
		}
		return dataForView;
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

	public DataView getDataReporte(String screen) {
		DataView dataForView = new DataView();
		// if (!haveError(screen)){
		// TAREAS hasta que Rol it no diga,no se controlan los errores.Solo el
		// de Sesion

		if (!haveErrorSesion(screen)) {
			JSONArray fields = getFields(screen);
			deleteGarbage(fields);
			dataForView.setResponseArray(fields);
			dataForView.setTypeResponse(TipoRespuestaEnum.Reporte.getMessage());

		} else {
			setErrorResponseSesionInvalida(dataForView);
		}
		return dataForView;
	}

	public DataView getListadoSpecialLookup(String screen) {
		DataView dataForView = new DataView();
		// TAREAS hasta que Rol it no diga,no se controlan los errores.Solo el
		// de Sesion
		// if (!haveError(screen)){
		if (!haveErrorSesion(screen)) {
			JSONArray fields = getFields(screen);
			deleteGarbage(fields);
			dataForView.addResponse(getListado(fields, false));
		} else {
			setErrorResponse(dataForView, screen);

			//setErrorResponseSesionInvalida(dataForView);
		}
		// }else{
		// setErrorResponse(dataForView,screen);
		// }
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
	
	public boolean haveErrorPrincipioLista(String dataToParse) {
		JSONArray fields = getFields(dataToParse);
		//si no hay datos no quiere decir que hay error
		deleteGarbage(fields);
		Long valueY = (Long) ((JSONObject) fields.get(fields.size() - 1)).get("iY");
		String valueText = (String) ((JSONObject) fields.get(fields.size() - 1)).get("text");
		if (valueY == 23) {
			return (valueText.equalsIgnoreCase(TipoErrores.Principio_Lista.getMessage()));
		} else {
			return false;
		}
	}

	public boolean haveError(String dataToParse) {
		// Alguns errores vienen en un String Literal
		
		
		if (dataToParse.startsWith("Error")) {
			return true;
		}
		if (finSesion(dataToParse)) {
			return true;
		}
		JSONArray fields = getFields(dataToParse);
		if (esRegistroBloqueado(fields)){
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
	
	

	public boolean haveErrorSesion(String dataToParse) {
		// Alguns errores vienen en un String Literal
		return false;
		/*
		 * if (dataToParse.startsWith("Error-sesion invalida")){ return true; }
		 * return false;
		 */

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

	public DataView getListadoVisualizar(String screen) {
		DataView dataForView = new DataView();
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			if(isScreenList(fields)){
				deleteGarbage(fields);
				dataForView.addResponse(getListado(fields, false));
				dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
				dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));
			}else{
				dataForView.addResponse(parseListadoVisualizar(fields, false));
				dataForView.setTypeResponse(TipoRespuestaEnum.Fields.getMessage());
			}
			
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}

	public JSONObject parseListadoVisualizar(JSONArray fields, boolean b) {
		JSONArray listadoFinal = new JSONArray();

		JSONObject data = new JSONObject();
		Long valueCursorY = null;
		Long valueCursorX = null;
		Long currentYPos = null;
		JSONObject newRow = null;
		String valueText = "";
		JSONObject filas = new JSONObject();
		JSONArray datos = new JSONArray();
		JSONArray btnNext = new JSONArray();
		String next = "false";
		int nroFila = 0;

		// fields = deletionParseByType("UnlockKeyboard", fields);

		for (int i = 0, size = fields.size(); i < size; i++) {

			Long iY = (Long) ((JSONObject) fields.get(i)).get("iY");

			// DATOS
			if (iY == 4 || iY == 5) {
				// agente y legajo
				Long iX = (Long) ((JSONObject) fields.get(i)).get("iX");
				if (iX == 23) {
					newRow = new JSONObject();
					currentYPos = (Long) ((JSONObject) fields.get(i)).get("iY") + 1;
					valueCursorY = currentYPos;
					valueText = (String) ((JSONObject) fields.get(i)).get("text");
					valueCursorX = (Long) ((JSONObject) fields.get(i)).get("iX");
					datos.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));
				}
			}

			// FILAS
			if (iY > 9 && iY < 21) {
				long filaActual = iY;
				for (int j = 0; filaActual == iY; j++) {
					currentYPos = (Long) ((JSONObject) fields.get(i + j)).get("iY");
					if (currentYPos != iY) {
						i = i + j - 1;
						break;
					}
					newRow = new JSONObject();
					valueCursorY = currentYPos;
					valueText = (String) ((JSONObject) fields.get(i + j)).get("text");

					if (j == 0) {
						valueText = valueText.replaceAll("\\.", " ");
						valueText = valueText.trim();
						valueText = valueText+":";
					}

					valueCursorX = (Long) ((JSONObject) fields.get(i + j)).get("iX");
					filas.put(nroFila, createNewItem(newRow, valueText, valueCursorY, valueCursorX));
					nroFila++;
				}

				listadoFinal.add(filas);
				filas = new JSONObject();
				nroFila = 0;

			}

			if (iY == 22) {
				valueText = (String) ((JSONObject) fields.get(i)).get("text");
				valueText = valueText.trim();
				
				if (valueText.equalsIgnoreCase("más...") || valueText.equalsIgnoreCase("+")) {
					next = "true";
				}
			}
		}
		
		newRow = new JSONObject();
		valueCursorY = null;
		valueCursorX = null;
		btnNext.add(createNewItem(newRow, next, valueCursorY, valueCursorX));
		data.put("btnNext", btnNext);
		
		data.put("datos", datos);
		data.put("list", listadoFinal);
		
		return data;
	}


}
