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

@Service("conceptosInterpreteForView")
public class ConceptosInterpreteForView extends InterpreteForView {

	public DataView getListadoConceptos(String screen) {
		DataView dataForView = new DataView();
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			dataForView.addResponse(getListado(fields, false));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}

	public DataView getListadoNuevoConceptos(String screen) {
		DataView dataForView = new DataView();
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			dataForView.addResponse(parseListadoNuevoConcepto(fields, false));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}

	private JSONObject parseListadoNuevoConcepto(JSONArray fields, boolean b) {
		JSONArray listadoFinal = new JSONArray();

		JSONObject data = new JSONObject();
		Long valueCursorY = null;
		Long valueCursorX = null;
		Long currentYPos = null;
		JSONObject newRow = null;
		String valueText = "";
		String length="";

		for (int i = 0, size = fields.size(); i < size; i++) {

			String text = (String) ((JSONObject) fields.get(i)).get("text");

			if (text.trim().toUpperCase().indexOf("CODIGO DE") > -1) {
				newRow = new JSONObject();
				currentYPos = (Long) ((JSONObject) fields.get(i + 3)).get("iY") + 1;
				valueCursorY = currentYPos;
				valueText = (String) ((JSONObject) fields.get(i + 3)).get("text");
				valueText = valueText.trim();
				valueCursorX = (Long) ((JSONObject) fields.get(i + 3)).get("iX");
				listadoFinal.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));
			}

			String control = (String) ((JSONObject) fields.get(i)).get("controlType");

			if (control.equalsIgnoreCase(TipoControlEnum.Input.getMessage())) {
				newRow = new JSONObject();
				currentYPos = (Long) ((JSONObject) fields.get(i)).get("iY") + 1;
				valueCursorY = currentYPos;
				valueText = (String) ((JSONObject) fields.get(i)).get("text");
				valueText = valueText.trim();
				valueCursorX = (Long) ((JSONObject) fields.get(i)).get("iX");
				length=(String) ((JSONObject) fields.get(i)).get("length");
				listadoFinal.add(createNewItemWithLenght(newRow, valueText, valueCursorY, valueCursorX,length));
				//listadoFinal.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));
			}
		}

		data.put("list", listadoFinal);
		return data;
	}

	public DataView getFieldsCopiar(String screen) {
		DataView dataForView = new DataView();
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			dataForView.addResponse(parseListadoCopiarConcepto(fields));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}

	private JSONObject parseListadoCopiarConcepto(JSONArray fields) {
		JSONArray listadoFinal = new JSONArray();

		JSONObject data = new JSONObject();
		Long valueCursorY = null;
		Long valueCursorX = null;
		Long currentYPos = null;
		JSONObject newRow = null;
		String valueText = "";

		for (int i = 0, size = fields.size(); i < size; i++) {

			String text = (String) ((JSONObject) fields.get(i)).get("text");

			if (text.trim().toUpperCase().indexOf("CODIGO DE") > -1) {
				newRow = new JSONObject();
				currentYPos = (Long) ((JSONObject) fields.get(i + 3)).get("iY") + 1;
				valueCursorY = currentYPos;
				valueText = (String) ((JSONObject) fields.get(i + 3)).get("text");
				valueText = valueText.trim();
				valueCursorX = (Long) ((JSONObject) fields.get(i + 3)).get("iX");
				listadoFinal.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));

			}

			if (text.trim().toUpperCase().indexOf("DESCRIPCION") > -1) {

				newRow = new JSONObject();
				currentYPos = (Long) ((JSONObject) fields.get(i + 1)).get("iY") + 1;
				valueCursorY = currentYPos;
				valueText = (String) ((JSONObject) fields.get(i + 1)).get("text");
				valueText = valueText.trim();
				valueCursorX = (Long) ((JSONObject) fields.get(i + 1)).get("iX");
				listadoFinal.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));

			}

		}

		data.put("list", listadoFinal);
		return data;
	}

	public DataView getListadoCalculoConceptos(String screen) {
		DataView dataForView = new DataView();
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			dataForView.addResponse(parseListadoCalculo(fields));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}

	private JSONObject parseListadoCalculo(JSONArray fields) {
		JSONArray listadoFinal = new JSONArray();

		JSONObject data = new JSONObject();
		Long valueCursorY = null;
		Long valueCursorX = null;
		Long currentYPos = null;
		String length="";
		JSONObject newRow = null;
		String valueText = "";
		// int cantidadFilas = 12;
		int opXFila = 3;
		JSONObject filas = new JSONObject();
		JSONArray datos = new JSONArray();

		fields = deletionParseByType("UnlockKeyboard", fields);

		for (int i = 0, size = fields.size(); i < size; i++) {

			Long iY = (Long) ((JSONObject) fields.get(i)).get("iY");

			if (iY == 3) {
				// codigo y descripcion
				Long iX = (Long) ((JSONObject) fields.get(i)).get("iX");
				if (iX == 27 || iX == 34) {
					newRow = new JSONObject();
					currentYPos = (Long) ((JSONObject) fields.get(i)).get("iY") + 1;
					valueCursorY = currentYPos;
					valueText = (String) ((JSONObject) fields.get(i)).get("text");
					valueText = valueText.trim();
					valueCursorX = (Long) ((JSONObject) fields.get(i)).get("iX");
					datos.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));
				}
			}

			String control = (String) ((JSONObject) fields.get(i)).get("controlType");

			if (control.equalsIgnoreCase(TipoControlEnum.Input.getMessage())) {
				// guardo el text (Label) anterior por si hay error en ese input
				newRow = new JSONObject();
				valueCursorY = null;
				valueText = (String) ((JSONObject) fields.get(i - 1)).get("text");
				valueText = valueText.trim();
				valueCursorX = null;
				filas.put(0, createNewItem(newRow, valueText, valueCursorY, valueCursorX));

				for (int j = 0; j < opXFila; j++) {
					newRow = new JSONObject();
					currentYPos = (Long) ((JSONObject) fields.get(i + j)).get("iY") + 1;
					valueCursorY = currentYPos;
					valueText = (String) ((JSONObject) fields.get(i + j)).get("text");
					valueText = valueText.trim();
					valueCursorX = (Long) ((JSONObject) fields.get(i + j)).get("iX");
					length=(String) ((JSONObject) fields.get(i + j)).get("length");
					filas.put(j + 1, createNewItemWithLenght(newRow, valueText, valueCursorY, valueCursorX,length));
					//filas.put(j + 1, createNewItem(newRow, valueText, valueCursorY, valueCursorX));
				}

				// guardo el text (Label) siguiente por si hay error en ese
				// input
				newRow = new JSONObject();
				valueCursorY = null;
				valueText = (String) ((JSONObject) fields.get(i + opXFila)).get("text");
				valueText = valueText.trim();
				valueCursorX = null;
				filas.put(opXFila + 1, createNewItem(newRow, valueText, valueCursorY, valueCursorX));

				listadoFinal.add(filas);
				filas = new JSONObject();
				i = i + 3;
			}
		}

		// agrego que esta en pantalla Calculo (para el caso cuando da error al
		// momento de guardar y siga en esta pantalla)
		newRow = new JSONObject();
		valueText = "CALCULO";
		datos.add(createNewItem(newRow, valueText, null, null));

		data.put("datos", datos);
		data.put("list", listadoFinal);
		return data;
	}

	public DataView getListadoEvaluacionAutomaticaConceptos(String screen) {
		DataView dataForView = new DataView();
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			dataForView.addResponse(parseListadoAutomatica(fields));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}

	private JSONObject parseListadoAutomatica(JSONArray fields) {
		JSONArray listadoFinal = new JSONArray();

		JSONObject data = new JSONObject();
		Long valueCursorY = null;
		Long valueCursorX = null;
		Long currentYPos = null;
		JSONObject newRow = null;
		String length="";

		String valueText = "";

		for (int i = 0, size = fields.size(); i < size; i++) {

			Long iY = (Long) ((JSONObject) fields.get(i)).get("iY");

			if (iY == 4) {
				// codigo y descripcion
				Long iX = (Long) ((JSONObject) fields.get(i)).get("iX");
				if (iX == 27 || iX == 33) {
					newRow = new JSONObject();
					currentYPos = (Long) ((JSONObject) fields.get(i)).get("iY") + 1;
					valueCursorY = currentYPos;
					valueText = (String) ((JSONObject) fields.get(i)).get("text");
					valueText = valueText.trim();
					valueCursorX = (Long) ((JSONObject) fields.get(i)).get("iX");
					listadoFinal.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));
				}
			}

			String control = (String) ((JSONObject) fields.get(i)).get("controlType");

			if (control.equalsIgnoreCase(TipoControlEnum.Input.getMessage())) {

				newRow = new JSONObject();
				currentYPos = (Long) ((JSONObject) fields.get(i)).get("iY") + 1;
				valueCursorY = currentYPos;
				valueText = (String) ((JSONObject) fields.get(i)).get("text");
				valueText = valueText.trim();
				valueCursorX = (Long) ((JSONObject) fields.get(i)).get("iX");
				length=(String) ((JSONObject) fields.get(i)).get("length");
				listadoFinal.add(createNewItemWithLenght(newRow, valueText, valueCursorY, valueCursorX,length));

				//listadoFinal.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));

			}
		}

		data.put("list", listadoFinal);
		return data;
	}

	public DataView getListadoAtributos(String screen) {
		DataView dataForView = new DataView();
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			dataForView.addResponse(parseListadoAtributos(fields));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}

	private JSONObject parseListadoAtributos(JSONArray fields) {
		JSONArray listadoFinal = new JSONArray();

		JSONObject data = new JSONObject();
		Long valueCursorY = null;
		Long valueCursorX = null;
		Long currentYPos = null;
		JSONObject newRow = null;
		String valueText = "";
		String length="";

		for (int i = 0, size = fields.size(); i < size; i++) {

			Long iY = (Long) ((JSONObject) fields.get(i)).get("iY");

			if (iY == 4) {
				// codigo y descripcion
				Long iX = (Long) ((JSONObject) fields.get(i)).get("iX");
				if (iX == 27 || iX == 35) {
					newRow = new JSONObject();
					currentYPos = (Long) ((JSONObject) fields.get(i)).get("iY") + 1;
					valueCursorY = currentYPos;
					valueText = (String) ((JSONObject) fields.get(i)).get("text");
					valueText = valueText.trim();
					valueCursorX = (Long) ((JSONObject) fields.get(i)).get("iX");
					listadoFinal.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));
				}
			}

			String control = (String) ((JSONObject) fields.get(i)).get("controlType");

			if (control.equalsIgnoreCase(TipoControlEnum.Input.getMessage()) && iY != 4) {

				newRow = new JSONObject();
				currentYPos = (Long) ((JSONObject) fields.get(i)).get("iY") + 1;
				valueCursorY = currentYPos;
				valueText = (String) ((JSONObject) fields.get(i)).get("text");
				valueText = valueText.trim();
				valueCursorX = (Long) ((JSONObject) fields.get(i)).get("iX");
				length=(String) ((JSONObject) fields.get(i)).get("length");
				listadoFinal.add(createNewItemWithLenght(newRow, valueText, valueCursorY, valueCursorX,length));
				//listadoFinal.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));

			}
		}

		data.put("list", listadoFinal);
		return data;
	}

	public DataView getListadoOperadoresCalculo(String screen) {
		DataView dataForView = new DataView();
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			dataForView.addResponse(parseListadoOperadores(fields));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}

	private JSONObject parseListadoOperadores(JSONArray fields) {
		JSONArray listadoFinal = new JSONArray();

		JSONObject data = new JSONObject();
		Long valueCursorY = null;
		Long valueCursorX = null;
		Long currentYPos = null;
		JSONObject newRow = null;
		String valueText = "";
		String value = "";
		Long yPrimeraFila = null;
		int cantidadRegistrosPorFila = 2;
		Long posicionActual = null;
		int posicionFin = 21;
		int column = 0;
		JSONObject filas = new JSONObject();
		JSONArray tipoOperador = new JSONArray();

		fields = deletionParseByType("UnlockKeyboard", fields);

		for (int i = 0, size = fields.size(); i < size; i++) {
			Long iY = (Long) ((JSONObject) fields.get(i)).get("iY");

			if (iY == 5) {
				// tipo operador
				Long iX = (Long) ((JSONObject) fields.get(i)).get("iX");
				if (iX == 27) {
					newRow = new JSONObject();
					currentYPos = (Long) ((JSONObject) fields.get(i)).get("iY") + 1;
					valueCursorY = currentYPos;
					valueText = (String) ((JSONObject) fields.get(i)).get("text");
					valueText = valueText.trim();
					valueCursorX = (Long) ((JSONObject) fields.get(i)).get("iX");
					tipoOperador.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));
				}
			}

			value = (String) ((JSONObject) fields.get(i)).get("text");

			if (value.trim().toUpperCase().indexOf("OPC") > -1) {
				yPrimeraFila = (Long) ((JSONObject) fields.get(i)).get("iY") + 4;

				for (int j = 0, size2 = fields.size(); j < size2; j++) {
					posicionActual = (Long) ((JSONObject) fields.get(j)).get("iY");
					// String control = (String) ((JSONObject)
					// fields.get(i)).get("type");

					if (posicionActual == yPrimeraFila) {
						for (int k = j; k < cantidadRegistrosPorFila + j; k++) {
							valueText = (String) ((JSONObject) fields.get(k)).get("text");
							valueText = valueText.trim();
							newRow = new JSONObject();
							currentYPos = (Long) ((JSONObject) fields.get(k)).get("iY") + 1;
							valueCursorY = currentYPos;
							valueCursorX = (Long) ((JSONObject) fields.get(k)).get("iX");

							filas.put(column, createNewItem(newRow, valueText, valueCursorY, valueCursorX));
							column++;
						}
						column = 0;
						listadoFinal.add(filas);
						filas = new JSONObject();

						yPrimeraFila++;

					} else if (posicionActual == posicionFin) {

						break;
					}
				}
				
				//completado el listado salgo del for
				break;
			}

		}

		data.put("datos", tipoOperador);
		data.put("list", listadoFinal);

		return data;
	}

	public DataView getListadoOperadoresCalculoOp4(String screen) {
		DataView dataForView = new DataView();
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			dataForView.addResponse(parseListadoOperadoresOp4(fields));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}

	private JSONObject parseListadoOperadoresOp4(JSONArray fields) {

		JSONObject data = new JSONObject();
		Long valueCursorY = null;
		Long valueCursorX = null;
		Long currentYPos = null;
		JSONObject newRow = null;
		String valueText = "";
		String value = "";
		Long yPrimeraFila = (long) 6;

		Long posicionActual = null;
		int posicionFin = 21;

		JSONArray filas = new JSONArray();
		JSONArray tipoOperador = new JSONArray();

		fields = deletionParseByType("UnlockKeyboard", fields);

		for (int i = 0, size = fields.size(); i < size; i++) {
			Long iY = (Long) ((JSONObject) fields.get(i)).get("iY");

			if (iY == 2) {
				// tipo operador
				Long iX = (Long) ((JSONObject) fields.get(i)).get("iX");
				if (iX == 19) {
					newRow = new JSONObject();
					currentYPos = (Long) ((JSONObject) fields.get(i)).get("iY") + 1;
					valueCursorY = currentYPos;
					valueText = (String) ((JSONObject) fields.get(i)).get("text");
					valueText = valueText.trim();
					valueCursorX = (Long) ((JSONObject) fields.get(i)).get("iX");
					tipoOperador.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));
				}
			}

			if (iY == yPrimeraFila) {
				// yPrimeraFila = (Long) ((JSONObject) fields.get(i)).get("iY")
				// + 4;

				for (int j = 0, size2 = fields.size(); j < size2; j++) {
					posicionActual = (Long) ((JSONObject) fields.get(j)).get("iY");

					if (posicionActual == yPrimeraFila) {
						valueText = (String) ((JSONObject) fields.get(j + 1)).get("text");
						valueText = valueText.trim();
						newRow = new JSONObject();
						currentYPos = (Long) ((JSONObject) fields.get(j + 1)).get("iY") + 1;
						valueCursorY = currentYPos;
						valueCursorX = (Long) ((JSONObject) fields.get(j + 1)).get("iX");

						filas.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));
						yPrimeraFila++;

					} else if (posicionActual == posicionFin) {

						break;
					}

				}

			}

		}

		data.put("datos", tipoOperador);
		data.put("list", filas);

		return data;
	}

	public DataView getListadoOpGrupoValores(String screen, String grupo) {
		DataView dataForView = new DataView();
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			if (grupo.equals("7")) {
				dataForView.addResponse(parseListadoOp7GrupoValores(fields));
			} else {
				dataForView.addResponse(parseListadoOpGrupoValores(fields));
			}
			
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}

	private JSONObject parseListadoOpGrupoValores(JSONArray fields) {
		JSONObject data = new JSONObject();
		Long valueCursorY = null;
		Long valueCursorX = null;
		Long currentYPos = null;
		JSONObject newRow = null;
		String valueText = "";
		String value = "";
		Long yPrimeraFila = (long) 7;

		Long posicionActual = null;
		int posicionFin = 21;

		JSONArray filas = new JSONArray();
		JSONArray tipoOperador = new JSONArray();

		fields = deletionParseByType("UnlockKeyboard", fields);

		for (int i = 0, size = fields.size(); i < size; i++) {
			Long iY = (Long) ((JSONObject) fields.get(i)).get("iY");

			if (iY == 3) {
				// tipo operador
				Long iX = (Long) ((JSONObject) fields.get(i)).get("iX");
				if (iX == 19) {
					newRow = new JSONObject();
					currentYPos = (Long) ((JSONObject) fields.get(i)).get("iY") + 1;
					valueCursorY = currentYPos;
					valueText = (String) ((JSONObject) fields.get(i)).get("text");
					valueText = valueText.trim();
					valueCursorX = (Long) ((JSONObject) fields.get(i)).get("iX");
					tipoOperador.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));
				}
			}

			if (iY == yPrimeraFila) {

				for (int j = 0, size2 = fields.size(); j < size2; j++) {
					posicionActual = (Long) ((JSONObject) fields.get(j)).get("iY");

					if (posicionActual == yPrimeraFila) {
						valueText = (String) ((JSONObject) fields.get(j + 2)).get("text");
						valueText = valueText.trim();
						newRow = new JSONObject();
						currentYPos = (Long) ((JSONObject) fields.get(j + 2)).get("iY") + 1;
						valueCursorY = currentYPos;
						valueCursorX = (Long) ((JSONObject) fields.get(j + 2)).get("iX");

						filas.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));
						yPrimeraFila++;

					} else if (posicionActual == posicionFin) {

						break;
					}

				}

			}

		}

		data.put("datos", tipoOperador);
		data.put("list", filas);

		return data;
	}
	
	private JSONObject parseListadoOp7GrupoValores(JSONArray fields) {
		JSONObject data = new JSONObject();
		Long valueCursorY = null;
		Long valueCursorX = null;
		Long currentYPos = null;
		JSONObject newRow = null;
		String valueText = "";
		String value = "";
		Long yPrimeraFila = (long) 6;

		Long posicionActual = null;
		int posicionFin = 21;

		JSONArray listado = new JSONArray();
		JSONObject filas = new JSONObject();
		JSONArray tipoOperador = new JSONArray();
		
		int column = 0;
		boolean filaCompleta = false;

		fields = deletionParseByType("UnlockKeyboard", fields);

		for (int i = 0, size = fields.size(); i < size; i++) {
			Long iY = (Long) ((JSONObject) fields.get(i)).get("iY");

			if (iY == 3) {
				// tipo operador
				Long iX = (Long) ((JSONObject) fields.get(i)).get("iX");
				if (iX == 19) {
					newRow = new JSONObject();
					currentYPos = (Long) ((JSONObject) fields.get(i)).get("iY") + 1;
					valueCursorY = currentYPos;
					valueText = (String) ((JSONObject) fields.get(i)).get("text");
					valueText = valueText.trim();
					valueCursorX = (Long) ((JSONObject) fields.get(i)).get("iX");
					tipoOperador.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));
				}
			}

			if (iY == yPrimeraFila) {

				for (int j = 0, size2 = fields.size(); j < size2; j++) {
					Long iX = (Long) ((JSONObject) fields.get(j)).get("iX");

					if (iX == 2) {
						
						//chequeo si hay un "N" en la posicion anterior (que quiere decir que no se puede seleccionar)
						valueText = (String) ((JSONObject) fields.get(j-1)).get("text");
						valueText = valueText.trim();
						newRow = new JSONObject();
						currentYPos = (Long) ((JSONObject) fields.get(j-1)).get("iY") + 1;
						valueCursorY = currentYPos;
						valueCursorX = (Long) ((JSONObject) fields.get(j-1)).get("iX");
						if(valueText.equals("N")){
							filas.put(column, createNewItem(newRow, valueText, valueCursorY, valueCursorX));
						} else {
							filas.put(column, createNewItem(newRow, "", valueCursorY, valueCursorX));
						}
						column++;
						//fin chequeo
						
						valueText = (String) ((JSONObject) fields.get(j)).get("text");
						valueText = valueText.trim();
						newRow = new JSONObject();
						currentYPos = (Long) ((JSONObject) fields.get(j)).get("iY") + 1;
						valueCursorY = currentYPos;
						valueCursorX = (Long) ((JSONObject) fields.get(j)).get("iX");

						filas.put(column, createNewItem(newRow, valueText, valueCursorY, valueCursorX));
						column++;
						
						for (int k = j + 1; filaCompleta == false; k++) {
							valueCursorX = (Long) ((JSONObject) fields.get(k)).get("iX");
							
							if(valueCursorX == 6 || valueCursorX == 23 || valueCursorX == 54) {
								valueText = (String) ((JSONObject) fields.get(k)).get("text");
								valueText = valueText.trim();
								newRow = new JSONObject();
								currentYPos = (Long) ((JSONObject) fields.get(k)).get("iY") + 1;
								valueCursorY = currentYPos;

								filas.put(column, createNewItem(newRow, valueText, valueCursorY, valueCursorX));
								column++;
							} else {
								break;
							}
						}
						
						column = 0;
						listado.add(filas);
						filas = new JSONObject();

					} 

				}

			}

		}

		data.put("datos", tipoOperador);
		data.put("list", listado);

		return data;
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
	
	public boolean isPantallaForConfirm(String screen) {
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

	public DataView getListadoOperadoresCalculoOp(String screen) {
		DataView dataForView = new DataView();
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			fields = deletionParseByType("UnlockKeyboard", fields);
			dataForView.addResponse(getListado(fields, true));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}

	public DataView getListadoOpcionesTransferir(String screen) {
		DataView dataForView = new DataView();
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			dataForView.addResponse(getListado(fields, false));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}

	public Boolean evaluarEsLista(String screen) {
		Boolean result = false;
		JSONArray fields = getFields(screen);
		result = isScreenListEstructuras(fields); 

		return result;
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

	public DataView getListadoLookup(String screen) {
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

	public JSONObject parseListado(JSONArray fields) {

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
		// Esto es porque cuando pagina,la proxima tanda de datos,lo unico que
		// manda son los datos,y arriba de todo un Input que no deberia
		// estar,entonces
		// se,que debo empezar a iterar desde el elemento 1
		if (start == 0) {
			start = 1;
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
						valueText = valueText.trim();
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

	public boolean sigueEnCalculo(String screen) {
		Boolean sigueEnCalculo = false;
		JSONArray fields = getFields(screen);

		for (int i = 0, size = fields.size(); i < size; i++) {
			String value = (String) ((JSONObject) fields.get(i)).get("text");
			if (value.trim().toUpperCase().startsWith("OPERADOR")) {
				sigueEnCalculo = true;
				break;
			}
		}

		return sigueEnCalculo;
	}
	
	public boolean sigueEnFormCreaOperador(String screen) {
		Boolean sigueEnForm = false;
		JSONArray fields = getFields(screen);

		for (int i = 0, size = fields.size(); i < size; i++) {
			String value = (String) ((JSONObject) fields.get(i)).get("text");
			if (value.trim().toUpperCase().indexOf("TIPO") > -1) {
				sigueEnForm = true;
				break;
			}
		}

		return sigueEnForm;
	}

	public DataView getListadoInfoOpCalculo(String screen) {
		DataView dataForView = new DataView();
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			if (creaOperador(fields)) {
				JSONObject data = new JSONObject();
				dataForView.addResponse(data);
				dataForView.setTypeResponse(TipoRespuestaEnum.CreaOperador.getMessage());
			} else {
				dataForView.addResponse(getParseListadoInfoOp(fields));
				dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			}

			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}

	private boolean creaOperador(JSONArray fields) {
		String valueText = "";
		Boolean respuesta = false;
		for (int i = 0, size = fields.size(); i < size; i++) {
			valueText = (String) ((JSONObject) fields.get(i)).get("text");
			if (valueText.trim().equalsIgnoreCase("Tipo de Operadores Disponibles")) {
				respuesta = true;
				break;
			}
		}
		return respuesta;
	}

	private JSONObject getParseListadoInfoOp(JSONArray fields) {
		JSONArray listadoFinal = new JSONArray();

		JSONObject data = new JSONObject();
		Long valueCursorY = null;
		Long valueCursorX = null;
		Long currentYPos = null;
		Long currentYPosNext = null;
		JSONObject newRow = null;
		String valueText = "";
		JSONObject filas = new JSONObject();
		JSONArray datos = new JSONArray();
		int nroFila = 0;

		fields = deletionParseByType("UnlockKeyboard", fields);

		for (int i = 0, size = fields.size(); i < size; i++) {

			Long iY = (Long) ((JSONObject) fields.get(i)).get("iY");

			// DATOS
			if (iY == 5 || iY == 6) {
				// agente y legajo
				Long iX = (Long) ((JSONObject) fields.get(i)).get("iX");
				if (iX == 23) {
					newRow = new JSONObject();
					currentYPos = (Long) ((JSONObject) fields.get(i)).get("iY") + 1;
					valueCursorY = currentYPos;
					valueText = (String) ((JSONObject) fields.get(i)).get("text");
					valueText = valueText.trim();
					valueCursorX = (Long) ((JSONObject) fields.get(i)).get("iX");
					datos.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));
				}
			}
			
			// Caso Codigo de Tabla
			if (iY == 9) {
				Long iX = (Long) ((JSONObject) fields.get(i)).get("iX");
				if (iX == 33) {
					newRow = new JSONObject();
					currentYPos = (Long) ((JSONObject) fields.get(i)).get("iY") + 1;
					valueCursorY = currentYPos;
					valueText = (String) ((JSONObject) fields.get(i)).get("text");
					valueText = valueText.trim();
					valueCursorX = (Long) ((JSONObject) fields.get(i)).get("iX");
					datos.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));
				}
			}

			// FILAS
			if (iY > 9 && iY < 21) {
				long filaActual = iY;
				for (int j = 0; filaActual == iY; j++) {
					currentYPos = (Long) ((JSONObject) fields.get(i + j)).get("iY");
					currentYPosNext = (Long) ((JSONObject) fields.get(i + j + 1)).get("iY");
					// pregunto si el siguiente corresponde a la misma fila o
					// no, para saber cual es el ultimo elemento, en caso de que
					// sea el ultimo no lo agrego ya que es basura
					if (currentYPos == currentYPosNext) {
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
							valueText = valueText.replaceAll("\\:", " ");
							valueText = valueText + ":";

						}

						valueCursorX = (Long) ((JSONObject) fields.get(i + j)).get("iX");
						filas.put(nroFila, createNewItem(newRow, valueText, valueCursorY, valueCursorX));
						nroFila++;
						
					} else {
						if (currentYPosNext == 18) { //caso de estructura donde vienen dos input separados en filas distintas
							newRow = new JSONObject();
							valueCursorY = (long) 18;
							valueText = (String) ((JSONObject) fields.get(i + j + 1)).get("text");
							valueText = valueText.trim();
							valueCursorX = (Long) ((JSONObject) fields.get(i + j + 1)).get("iX");
							filas.put(nroFila, createNewItem(newRow, valueText, valueCursorY, valueCursorX));
						}
					}
				}

				listadoFinal.add(filas);
				filas = new JSONObject();
				nroFila = 0;

			}

		}

		data.put("datos", datos);
		data.put("list", listadoFinal);

		return data;
	}

	public DataView getFormOperadoresCalculo(String screen) {
		DataView dataForView = new DataView();
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			dataForView.addResponse(parseFormOperador(fields));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}

	private JSONObject parseFormOperador(JSONArray fields) {
		JSONArray listadoFinal = new JSONArray();

		JSONObject data = new JSONObject();
		Long valueCursorY = null;
		Long valueCursorX = null;
		Long currentYPos = null;
		JSONObject newRow = null;
		String valueText = "";
		String controlType = "";
		JSONObject filas = new JSONObject();
		JSONArray datos = new JSONArray();
		int nroFila = 0;

		fields = deletionParseByType("UnlockKeyboard", fields);

		for (int i = 0, size = fields.size(); i < size; i++) {

			Long iY = (Long) ((JSONObject) fields.get(i)).get("iY");

			// DATOS
			if (iY == 5 || iY == 6) {
				// definicion operador y tipo
				Long iX = (Long) ((JSONObject) fields.get(i)).get("iX");
				if (iX == 23) {
					newRow = new JSONObject();
					currentYPos = (Long) ((JSONObject) fields.get(i)).get("iY") + 1;
					valueCursorY = currentYPos;
					valueText = (String) ((JSONObject) fields.get(i)).get("text");
					valueText = valueText.trim();
					valueCursorX = (Long) ((JSONObject) fields.get(i)).get("iX");
					datos.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));
				}
			}

			// FILAS
			if (iY >= 9 && iY < 21) {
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
					valueText = valueText.trim();
					controlType = (String) ((JSONObject) fields.get(i + j)).get("controlType");
					String lenght = (String) ((JSONObject) fields.get(i + j)).get("length");

					// sub-titulo para opcion 2
					if (lenght.equals("80")) {
						controlType = "Subtitulo";
					}

					if (j == 0 && controlType.equalsIgnoreCase(TipoControlEnum.Label.getMessage())) {
						valueText = valueText.replaceAll("\\.", " ");
						valueText = valueText.trim();
						valueText = valueText.replaceAll("\\:", " ");
						valueText = valueText + ":";
					}

					if (controlType.equalsIgnoreCase(TipoControlEnum.Input.getMessage())) {
						String labelNext = (String) ((JSONObject) fields.get(i + j + 1)).get("text");

						if (lenght.equals("1") || (lenght.equals("3") || lenght.equals("4") || lenght.equals("7"))
								&& !labelNext.trim().equalsIgnoreCase("F4=Lista")) {
							controlType = "InputSelect";
						}
						
						if (lenght.equals("2")){
							controlType = "InputSelectPeriodos";
						}

						if (labelNext.trim().equalsIgnoreCase("F4=Lista")) {
							// tomo el string del label principal para
							// determinar que tipo de lookup tendra.
							String textLabelPrincipal = (String) ((JSONObject) fields.get(i + j - 1)).get("text");
							if (textLabelPrincipal.contains("/")) {
								controlType = "InputWithLookupEstructura";
							} else if (textLabelPrincipal.contains("Constante")) {
								controlType = "InputWithLookupConstante";
							} else if (textLabelPrincipal.contains("de Tabla")) {
								controlType = "InputWithLookupCodTabla";
							} else {
								controlType = "InputWithLookup";
							}

						}

						// Solo input en una fila, agrego un elemento Label para
						// que quede luego alineado
						if (j == 0) {
							JSONObject newPrevRow = new JSONObject();
							filas.put(nroFila,
									createItemWithControlType(newPrevRow, "", valueCursorY, valueCursorX, "Label"));
							nroFila++;
						}
					}

					valueCursorX = (Long) ((JSONObject) fields.get(i + j)).get("iX");
					filas.put(nroFila,
							createItemWithControlType(newRow, valueText, valueCursorY + 1, valueCursorX, controlType));
					nroFila++;

				}

				listadoFinal.add(filas);
				filas = new JSONObject();
				nroFila = 0;

			}

		}

		data.put("datos", datos);
		data.put("list", listadoFinal);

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
					valueText = valueText.trim();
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

	public DataView getListadoConstantes(String screen) {
		DataView dataForView = new DataView();
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			dataForView.addResponse(parseListConstantes(fields));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}

	private JSONObject parseListConstantes(JSONArray fields) {
		JSONArray listadoFinal = new JSONArray();

		JSONObject data = new JSONObject();
		Long valueCursorY = null;
		Long valueCursorX = null;
		Long currentYPos = null;
		JSONObject newRow = null;
		String valueText = "";
		// int cantidadFilas = 12;
		int opXFila = 4;
		JSONObject filas = new JSONObject();
		JSONArray datos = new JSONArray();

		fields = deletionParseByType("UnlockKeyboard", fields);

		for (int i = 0, size = fields.size(); i < size; i++) {

			Long iY = (Long) ((JSONObject) fields.get(i)).get("iY");

			// DATOS
			if (iY == 2 || iY == 3) {
				// definicion operador y tipo
				Long iX = (Long) ((JSONObject) fields.get(i)).get("iX");
				if (iX == 24) {
					newRow = new JSONObject();
					currentYPos = (Long) ((JSONObject) fields.get(i)).get("iY") + 1;
					valueCursorY = currentYPos;
					valueText = (String) ((JSONObject) fields.get(i)).get("text");
					valueText = valueText.trim();
					valueCursorX = (Long) ((JSONObject) fields.get(i)).get("iX");
					datos.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));
				}
			}

			if (iY >= 10) {
				String control = (String) ((JSONObject) fields.get(i)).get("controlType");

				if (control.equalsIgnoreCase(TipoControlEnum.Input.getMessage())) {
					for (int j = 0; j < opXFila; j++) {
						newRow = new JSONObject();
						currentYPos = (Long) ((JSONObject) fields.get(i + j)).get("iY") + 1;
						valueCursorY = currentYPos;
						valueText = (String) ((JSONObject) fields.get(i + j)).get("text");
						valueText = valueText.trim();
						valueCursorX = (Long) ((JSONObject) fields.get(i + j)).get("iX");
						filas.put(j, createNewItem(newRow, valueText, valueCursorY, valueCursorX));
					}

					listadoFinal.add(filas);
					filas = new JSONObject();
					i = i + 3;
				}
			}
		}

		data.put("datos", datos);
		data.put("list", listadoFinal);
		return data;
	}

	public DataView getListadoGrupoValoresOpValoresDelSistema(String screen) {
		DataView dataForView = new DataView();
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			dataForView.addResponse(parseListadoOpGrupoValoresOpValoresDelSistema(fields));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}

	private JSONObject parseListadoOpGrupoValoresOpValoresDelSistema(JSONArray fields) {
		JSONObject data = new JSONObject();
		Long valueCursorY = null;
		Long valueCursorX = null;
		Long currentYPos = null;
		JSONObject newRow = null;
		String valueText = "";
		String value = "";
		Long yPrimeraFila = (long) 4;

		Long posicionActual = null;
		Long posicionFin = (long) 18;
		int cantidadRegistrosPorFila = 3;	
		
		JSONArray listado = new JSONArray();
		JSONObject filas = new JSONObject();
		JSONArray tipoOperador = new JSONArray();
		
		int column = 0;

		fields = deletionParseByType("UnlockKeyboard", fields);

		for (int i = 0, size = fields.size(); i < size; i++) {
			Long iY = (Long) ((JSONObject) fields.get(i)).get("iY");

			if (iY == 2 || iY == 3) {
				// tipo operador
				Long iX = (Long) ((JSONObject) fields.get(i)).get("iX");
				if (iX == 19) {
					newRow = new JSONObject();
					currentYPos = (Long) ((JSONObject) fields.get(i)).get("iY") + 1;
					valueCursorY = currentYPos;
					valueText = (String) ((JSONObject) fields.get(i)).get("text");
					valueText = valueText.trim();
					valueCursorX = (Long) ((JSONObject) fields.get(i)).get("iX");
					tipoOperador.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));
				}
			}

			if (iY >= yPrimeraFila && iY <= posicionFin) {
				int j = 0;
				for (j = 0; column < cantidadRegistrosPorFila; j++) {
					Long iX = (Long) ((JSONObject) fields.get(i+j)).get("iX");

					if (iX == 2 || iX == 6 || iX == 23) {		
						valueText = (String) ((JSONObject) fields.get(i+j)).get("text");
						valueText = valueText.trim();
						newRow = new JSONObject();
						currentYPos = (Long) ((JSONObject) fields.get(i+j)).get("iY") + 1;
						valueCursorY = currentYPos;
						valueCursorX = (Long) ((JSONObject) fields.get(i+j)).get("iX");

						filas.put(column, createNewItem(newRow, valueText, valueCursorY, valueCursorX));
						column++;
						
					} 
					
				}
				i=i+j;
				if(i > size) {
					break;
				} else {
					i--;
				}
				column = 0;
				listado.add(filas);
				filas = new JSONObject();

			}

		}

		data.put("datos", tipoOperador);
		data.put("list", listado);

		return data;
	}

}