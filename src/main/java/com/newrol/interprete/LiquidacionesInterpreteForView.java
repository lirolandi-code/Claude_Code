package com.newrol.interprete;

import java.util.ArrayList;
import java.util.List;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.stereotype.Service;

import com.newrol.form.DataView;
import com.newrol.form.ErrorEnum;
import com.newrol.form.GeneralEnum;
import com.newrol.form.TipoControlEnum;
import com.newrol.form.TipoData;
import com.newrol.form.TipoField;
import com.newrol.form.TipoRespuestaEnum;

@Service("liquidacionesInterpreteForView")
public class LiquidacionesInterpreteForView extends InterpreteForView {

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
			Long iX = (Long) ((JSONObject) fields.get(i)).get("iX");
			Long iY = (Long) ((JSONObject) fields.get(i)).get("iY");

			if (listStartFound == true) {
				String control = (String) ((JSONObject) fields.get(i)).get("controlType");

				if (control.equalsIgnoreCase(TipoControlEnum.Input.getMessage())) {
					start = i;
					break;
				}
			} else if(iX == 67 && iY == 3) {
				data.put("empresa", value);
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
	
	public JSONObject parseListadoPaginate(JSONArray fields) {
		JSONArray listadoFinal = new JSONArray();

		JSONObject data = new JSONObject();
		JSONObject newListElements = new JSONObject();
		Long valueCursorY = null;
		Long valueCursorX = null;
		Long currentYPos = null;
		int column = 0;
		JSONObject newRow = null;
		String valueText = "";
		String tipoDatoColumna;
		String controlType, type;
		
		
		for (int i = 0, size = fields.size(); i < size; i++) {
			String value = (String) ((JSONObject) fields.get(i)).get("text");
			Long iX = (Long) ((JSONObject) fields.get(i)).get("iX");
			Long iY = (Long) ((JSONObject) fields.get(i)).get("iY");
			controlType = (String) ((JSONObject) fields.get(i)).get("controlType");

			//recupero la empresa
			if(iX == 67 && iY == 3) {
				data.put("empresa", value);
			} else {
				if(iY >= 7) {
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
			}
		}
		
		data.put("list", listadoFinal);
		return data;
	}

	public JSONObject parseListadoValorizar(JSONArray fields) {

		JSONArray listadoFinal = new JSONArray();

		JSONObject data = new JSONObject();
		Long valueCursorY = null;
		Long valueCursorX = null;
		Long currentYPos = null;
		JSONObject newRow = null;
		String valueText = "";

		for (int i = 0, size = fields.size(); i < size; i++) {

			String control = (String) ((JSONObject) fields.get(i)).get("controlType");

			if (control.equalsIgnoreCase(TipoField.Input_Text.getMessage())) {
				newRow = new JSONObject();
				currentYPos = (Long) ((JSONObject) fields.get(i)).get("iY") + 1;
				valueCursorY = currentYPos;
				valueText = (String) ((JSONObject) fields.get(i)).get("text");
				valueCursorX = (Long) ((JSONObject) fields.get(i)).get("iX");
				listadoFinal.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));
			}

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
		String length = "";

		for (int i = 0, size = fields.size(); i < size; i++) {

			String control = (String) ((JSONObject) fields.get(i)).get("controlType");

			if (control.equalsIgnoreCase(TipoControlEnum.Input.getMessage())) {
				newRow = new JSONObject();
				currentYPos = (Long) ((JSONObject) fields.get(i)).get("iY") + 1;
				valueCursorY = currentYPos;
				valueText = (String) ((JSONObject) fields.get(i)).get("text");
				valueCursorX = (Long) ((JSONObject) fields.get(i)).get("iX");
				length = (String) ((JSONObject) fields.get(i)).get("length");
				listadoFinal.add(createNewItemWithLenght(newRow, valueText, valueCursorY, valueCursorX, length));
			}
		}

		data.put("list", listadoFinal);
		return data;
	}
	
	public JSONObject parseFieldsLiquidacionVisualizar(JSONArray fields) {

		JSONArray listadoFinal = new JSONArray();

		JSONObject data = new JSONObject();
		Long valueCursorY = null;
		Long valueCursorX = null;
		Long currentYPos = null;
		JSONObject newRow = null;
		String valueText = "";
		String length = "";
		Long primeraFila = (long) 5;
		
		fields = deletionParseByType("UnlockKeyboard", fields);

		for (int i = 0, size = fields.size(); i < size; i++) {

			Long fila = (Long) ((JSONObject) fields.get(i)).get("iY");
			if ((fila >= 5 && fila <= 12) || (fila >= 16 && fila <= 18)) {
				
				Long column = (Long) ((JSONObject) fields.get(i)).get("iX");
				if(column == 34) {
					newRow = new JSONObject();
					currentYPos = (Long) ((JSONObject) fields.get(i)).get("iY") + 1;
					valueCursorY = currentYPos;
					valueText = (String) ((JSONObject) fields.get(i)).get("text");
					valueCursorX = (Long) ((JSONObject) fields.get(i)).get("iX");
					length = (String) ((JSONObject) fields.get(i)).get("length");
					listadoFinal.add(createNewItemWithLenght(newRow, valueText, valueCursorY, valueCursorX, length));
				} else {
					if(column == 39 && (fila == 11 || fila == 12 || fila == 17 || fila == 18)) {
						newRow = new JSONObject();
						currentYPos = (Long) ((JSONObject) fields.get(i)).get("iY") + 1;
						valueCursorY = currentYPos;
						valueText = (String) ((JSONObject) fields.get(i)).get("text");
						valueCursorX = (Long) ((JSONObject) fields.get(i)).get("iX");
						length = (String) ((JSONObject) fields.get(i)).get("length");
						listadoFinal.add(createNewItemWithLenght(newRow, valueText, valueCursorY, valueCursorX, length));
					} else if(column == 44 && (fila == 12 || fila == 17)) {
						newRow = new JSONObject();
						currentYPos = (Long) ((JSONObject) fields.get(i)).get("iY") + 1;
						valueCursorY = currentYPos;
						valueText = (String) ((JSONObject) fields.get(i)).get("text");
						valueCursorX = (Long) ((JSONObject) fields.get(i)).get("iX");
						length = (String) ((JSONObject) fields.get(i)).get("length");
						listadoFinal.add(createNewItemWithLenght(newRow, valueText, valueCursorY, valueCursorX, length));
					}
				}
			}
		}

		data.put("list", listadoFinal);
		return data;
	}

	public JSONObject parseListadoConsultaSeleccionar(JSONArray fields) {
		JSONArray listadoFinal = new JSONArray();

		JSONObject data = new JSONObject();
		Long valueCursorY = null;
		Long valueCursorX = null;
		Long currentYPos = null;
		JSONObject newRow = null;
		String valueText = "";
		String value = "";
		Long yPrimeraFila = null;
		int cantidadRegistrosPorFila = 5;
		Long posicionActual = null;
		int posicionFin = 21;
		int column = 0;
		JSONArray datos = new JSONArray();
		JSONObject filas = new JSONObject();
		JSONArray neto = new JSONArray();

		fields = deletionParseByType("UnlockKeyboard", fields);

		for (int i = 0, size = fields.size(); i < size; i++) {
			value = (String) ((JSONObject) fields.get(i)).get("text");

			if (value.trim().toUpperCase().indexOf("LEGAJO") > -1) {
				valueText = (String) ((JSONObject) fields.get(i + 1)).get("text");
				newRow = new JSONObject();
				currentYPos = (Long) ((JSONObject) fields.get(i + 1)).get("iY") + 1;
				valueCursorY = currentYPos;
				valueCursorX = (Long) ((JSONObject) fields.get(i + 1)).get("iX");
				datos.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));
			}

			if (value.trim().toUpperCase().indexOf("APELLIDO") > -1) {
				valueText = (String) ((JSONObject) fields.get(i + 1)).get("text");
				newRow = new JSONObject();
				currentYPos = (Long) ((JSONObject) fields.get(i + 1)).get("iY") + 1;
				valueCursorY = currentYPos;
				valueCursorX = (Long) ((JSONObject) fields.get(i + 1)).get("iX");
				datos.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));
			}

			if (value.trim().toUpperCase().indexOf("DIGO") > -1) { // ENCUENTRO
																	// LA FILA
																	// DE
																	// TITULOS
																	// DE TABLA
				yPrimeraFila = (Long) ((JSONObject) fields.get(i)).get("iY") + 1;

				for (int j = 0, size2 = fields.size(); j < size2; j++) {
					posicionActual = (Long) ((JSONObject) fields.get(j)).get("iY");

					if (posicionActual == yPrimeraFila) {
						for (int k = j; k < cantidadRegistrosPorFila + j; k++) {
							valueText = (String) ((JSONObject) fields.get(k)).get("text");
							newRow = new JSONObject();
							currentYPos = (Long) ((JSONObject) fields.get(k)).get("iY");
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
						for (int z = j + 1; z < j + 4; z++) {
							valueText = (String) ((JSONObject) fields.get(z)).get("text");
							newRow = new JSONObject();
							currentYPos = (Long) ((JSONObject) fields.get(z)).get("iY");
							valueCursorY = currentYPos;
							valueCursorX = (Long) ((JSONObject) fields.get(z)).get("iX");

							neto.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));
						}
						break;
					}

				}

			}

		}

		data.put("datos", datos);
		data.put("list", listadoFinal);
		data.put("neto", neto);

		return data;
	}

	public JSONObject parseListadoConsultaSeleccionarPaginate(JSONArray fields) {
		JSONArray listadoFinal = new JSONArray();

		JSONObject data = new JSONObject();
		Long valueCursorY = null;
		Long valueCursorX = null;
		Long currentYPos = null;
		JSONObject newRow = null;
		String valueText = "";
		boolean failed=false;
		
		fields = deletionParseByType("UnlockKeyboard", fields);

		int cantidadRegistrosPorFila = 0;
		int column = 0;
		JSONObject filas = new JSONObject();

		for (int i = 0, size = fields.size(); i < size; i++) { 
			if (i + 1==size || valueText.equalsIgnoreCase("+")){
				break;
			}
			while (true) {
				
				currentYPos = (Long) ((JSONObject) fields.get(i+column)).get("iY");
				//Chequeo si no cambio de fila
				if (currentYPos==valueCursorY || valueCursorY ==null){
					
					valueText = (String) ((JSONObject) fields.get(i+column)).get("text");
					if (valueText.equalsIgnoreCase("+")){
						valueCursorY =null;
						break;
					}
					newRow = new JSONObject();
					valueCursorY = currentYPos;
					valueCursorX = (Long) ((JSONObject) fields.get(i+column)).get("iX");
					
					filas.put(column, createNewItem(newRow, valueText, valueCursorY, valueCursorX));
					column++;
					cantidadRegistrosPorFila++;
				}else{
					valueCursorY =null;
					break;
				}
				
			}
				listadoFinal.add(filas);
				filas = new JSONObject();
				i = i+cantidadRegistrosPorFila-1;
				column = 0;
				cantidadRegistrosPorFila=0;
			
			

		}

		data.put("list", listadoFinal);

		return data;

	}

	public JSONObject parseFieldsInfoAdicional(JSONArray fields) {

		JSONArray listadoFinal = new JSONArray();

		JSONObject data = new JSONObject();
		Long valueCursorY = null;
		Long valueCursorX = null;
		JSONObject newRow = null;
		String valueText, type = "";

		for (int i = 0, size = fields.size(); i < size; i++) {

			String control = (String) ((JSONObject) fields.get(i)).get("controlType");
			valueCursorY = (Long) ((JSONObject) fields.get(i)).get("iY") + 1;
			valueCursorX = (Long) ((JSONObject) fields.get(i)).get("iX") + 1;
			if ((valueCursorY == 5 && valueCursorX == 35) || (valueCursorY == 6 && valueCursorX == 35)) {
				type = (String) ((JSONObject) fields.get(i)).get("type");
				if (!(type.toUpperCase().startsWith(TipoControlEnum.UnlockShort.getMessage()))) {
					newRow = new JSONObject();
					valueText = (String) ((JSONObject) fields.get(i)).get("text");
					listadoFinal.add(createNewItem(newRow, valueText, valueCursorY, valueCursorX));
				}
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

	public DataView getListadoValorizarLookup(String screen) {
		DataView dataForView = new DataView();
		// if (!haveError(screen)){
		// TAREAS hasta que Rol it no diga,no se controlan los errores.Solo el
		// de Sesion

		if (!haveError(screen) || isFinLookup(screen)) {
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
	
	public DataView getListadoPaginate(String screen) {
		DataView dataForView = new DataView();

		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			dataForView.addResponse(parseListadoPaginate(fields));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}

	public DataView getListadoConsultaPrincipal(String screen) {
		DataView dataForView = new DataView();
		// Arreglo .Hasta que arreglen linea 23
		// if (!haveError(screen)){
		if (true) {
			JSONArray fields = getFields(screen);
			deleteGarbage(fields);
			dataForView.addResponse(getListado(fields, false));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}
	public DataView getListadoConsultaPrincipalFromLookup(String screen) {
		DataView dataForView=new DataView();
	    //Arreglo .Hasta que arreglen linea 23
		if (!haveError(screen)){
			JSONArray fields=getFields(screen);
			dataForView.addResponse(getListado(fields,false));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));
			
		}else{
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

			
		}
		return dataForView;
	}

	public DataView getListadoValorizar(String screen) {
		DataView dataForView = new DataView();

		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			dataForView.addResponse(parseListadoValorizar(fields));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}

	public DataView getListadoConsultaSeleccionar(String screen) {
		DataView dataForView = new DataView();

		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			dataForView.addResponse(parseListadoConsultaSeleccionar(fields));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}

	public DataView getListadoConsultaSeleccionarPaginate(String screen) {
		DataView dataForView = new DataView();

		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			dataForView.addResponse(parseListadoConsultaSeleccionarPaginate(fields));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}

	public DataView getListadoConsultaLookup(String screen) {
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
	
	public DataView getFieldsParsedVisualizar(String screen) {
		DataView dataForView = new DataView();

		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			dataForView.addResponse(parseFieldsLiquidacionVisualizar(fields));
			dataForView.setTypeResponse(TipoRespuestaEnum.Fields.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));
		}
		return dataForView;
	}

	public DataView getFieldsParsedInfoAdicional(String screen) {
		DataView dataForView = new DataView();

		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			dataForView.addResponse(parseFieldsInfoAdicional(fields));
			dataForView.setTypeResponse(TipoRespuestaEnum.Fields.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));
		}
		return dataForView;
	}
	public DataView hasAnyErrorWithMessage(String dataToParse) {
		DataView dataView = null;
		if (haveError(dataToParse)) {
			dataView = new DataView();
			dataView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataView.setError(getErrorMessage(dataToParse));

		}
		if (finSesion(dataToParse)) {
			dataView = new DataView();
			dataView.setTypeResponse(TipoRespuestaEnum.Sesion_Invalida.getMessage());
			dataView.setError("Sesion Invalida");

		}
		return dataView;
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

	public boolean haveErrorSesion(String dataToParse) {
		// Alguns errores vienen en un String Literal
		return false;
		/*
		 * if (dataToParse.startsWith("Error-sesion invalida")){ return true; }
		 * return false;
		 */

	}

	public DataView getFieldsStructure(String screen) {
		DataView dataForView = new DataView();
		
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

	private boolean isPantallaPrincipal(DataView dataForView, JSONArray fields) {
		JSONArray camposBusqueda = (JSONArray) ((JSONObject) dataForView.getResponse().get("values"))
				.get("searchFields");
		for (int i = 0, size = camposBusqueda.size(); i < size; i++) {

			JSONObject campo = (JSONObject) camposBusqueda.get(i);
			String nameCampo = (String) campo.get("name");
			if (nameCampo.toUpperCase().startsWith("SELECCIONAR EMPRESA")) {
				return true;
			}
		}
		
		return false;
	}
}
