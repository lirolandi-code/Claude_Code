package com.newrol.interprete;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.form.GeneralEnum;
import com.newrol.form.LookupForm;
import com.newrol.form.TipoControlEnum;
import com.newrol.form.TipoData;
import com.newrol.form.TipoField;
import com.newrol.manager.LookupManager;

@Service("interpreteConnector")
public class InterpreteConnector {
	@Autowired
	InterpreteFields interpreteFields;

	@Autowired
	private LookupManager lookupManager;

	public JSONObject getJsonValue(String data) {
		JSONObject jsonObject = (JSONObject) JSONValue.parse(data);
		return jsonObject;
	}

	public JSONArray getFields(String data) {
		JSONArray fields = (JSONArray) getJsonValue(data).get("fields");
		return fields;
	}

	public JSONArray deletionParseByText(String keyToDelete, JSONArray fields) {

		for (int i = 0, size = fields.size(); i < fields.size(); i++) {
			JSONObject field = (JSONObject) fields.get(i);
			String fieldValue = (String) field.get("text");
			if (fieldValue.equals(keyToDelete)) {
				fields.remove(i);
				i--;
			}

		}
		return fields;
	}

	public void deletionParseByPosition(int position, JSONArray fields) {

		fields.remove(position);
	}

	public JSONArray deletionParseByType(String keyToDelete, JSONArray fields) {

		for (int i = 0, size = fields.size(); i < fields.size(); i++) {
			JSONObject field = (JSONObject) fields.get(i);
			String fieldValue = (String) field.get("type");
			if (fieldValue.equals(keyToDelete)) {
				fields.remove(i);
				i--;
			}

		}
		return fields;
	}

	public JSONArray parseDate(String keyDate, JSONArray fields) {

		for (int i = 0, size = fields.size(); i < fields.size(); i++) {
			JSONObject field = (JSONObject) fields.get(i);
			String fieldValue = (String) field.get("text");
			if (fieldValue.startsWith(keyDate)) {
				// field.put("text",)
				JSONObject nextField = (JSONObject) fields.get(i + 1);

				nextField.put("text",
						(((JSONObject) fields.get(i + 1)).get("text") + "-"
								+ ((JSONObject) fields.get(i + 2)).get("text") + "-"
								+ ((JSONObject) fields.get(i + 3)).get("text")));

				fields.remove(i + 3);
				fields.remove(i + 2);
				// fields.remove(i+1);
			}

		}
		return fields;
	}

	public JSONArray joinData(String keyDate, JSONArray fields, int fieldsToJoin, String divider) {
		// ff
		for (int i = 0, size = fields.size(); i < fields.size(); i++) {
			JSONObject field = (JSONObject) fields.get(i);
			String fieldValue = (String) field.get("text");
			if (fieldValue.startsWith(keyDate)) {
				// field.put("text",)
				// JSONObject nextField = (JSONObject) fields.get(i+1);
				String finalValue = "";
				for (int j = 0, sizeFieldsToJoin = fieldsToJoin; j < fieldsToJoin; j++) {
					finalValue += ((JSONObject) fields.get(i + j + 1)).get("text");
					if (j + 1 < fieldsToJoin) {
						finalValue += divider;
					}
				}
				// A i le agrego 1 .Este Hack,es para no borrar todos los
				// elementos a unir,
				// sino ,todos menos 1,asi en esa posicion,puedo escribir el
				// valor resultante
				for (int j = i + fieldsToJoin; j > i + 1; j--) {
					fields.remove(j);
				}
				JSONObject nextField = (JSONObject) fields.get(i + 1);
				nextField.put("text", finalValue);

				// fields.remove(i+3);
				// fields.remove(i+2);
				// fields.remove(i+1);
				break;
			}

		}
		return fields;
	}

	public boolean isScreenList(JSONArray fields) {
		boolean listStartFound = false;
		for (int i = 0, size = fields.size(); i < size; i++) {
			String value = (String) ((JSONObject) fields.get(i)).get("text");

			if (value.trim().startsWith("Opc")) {
				listStartFound = true;
				break;
			}
		}

		return listStartFound;

	}

	public boolean isScreenListEstructuras(JSONArray fields) {
		boolean listStartFound = false;
		for (int i = 0, size = fields.size(); i < size; i++) {
			String value = (String) ((JSONObject) fields.get(i)).get("text");

			if (value.trim().indexOf("Utilizado en más de una Estructura") > -1) {
				listStartFound = true;
				break;
			}
		}

		return listStartFound;

	}

	public JSONArray parseFieldsComplete(JSONArray fields) {
		JSONArray parsedFields = new JSONArray();
		// parsedFields.add(setNombreYLegajo(fields));
		int start = 0;
		int i, size, j;
		JSONObject fieldSearch = null;
		for (j = 0, size = fields.size(); j < size; j++) {

			String control = (String) ((JSONObject) fields.get(j)).get("controlType");
			String text = (String) ((JSONObject) fields.get(j)).get("text");

			if (control.equalsIgnoreCase(TipoControlEnum.Input.getMessage())) {
				start = j - 1;
				break;
			}

			// Hay ocaciones como en NOVA25CL que el primer campo a empezar a su lado en
			// lugar de un input,tiene otro label.Estos campos vienen
			// Marcados con _I
			if (control.equalsIgnoreCase(TipoControlEnum.Label.getMessage())) {
				if (text.toLowerCase().contains(TipoControlEnum.Informativo.getMessage().toLowerCase())) {
					start = j;
					break;
				}
			}
		}

		for (i = start, size = fields.size(); i < size; i++) {
			// Puede pasar Por ejemplo en NOVA25CL,que en el alta ,se da la logica que la i
			// la incrementamos de tantas maneras,que cuando llega a la ultima
			// posicion el i+1 siempre falla,entonces,ni bien sabemos que la posicion de I
			// es igual o mayor al total de la lista,se termina de iterar,ya que
			// siempre se necesita el proximo elemento
			if (i >= fields.size() - 1) {
				break;
			}
			if (fields.get(i) != null && fields.get(i + 1) != null) {
				JSONObject field = (JSONObject) fields.get(i);
				Long cursorY = (Long) field.get("iY");
				JSONObject nextField = (JSONObject) fields.get(i + 1);
				String control = (String) field.get("controlType");
				boolean hasSearch = false;
				if (!isEndList(cursorY)) {
					if (!control.equalsIgnoreCase(TipoControlEnum.Input.getMessage())) {
						if (interpreteFields.isFieldPorcentajeTest(fields, i)) {

							interpreteFields.doPorcentajeTest(parsedFields, fields, i);
							i = i + 5;
						} else if (interpreteFields.isFieldFecha(fields, i)) {

							interpreteFields.doFecha(parsedFields, fields, i);
							i = i + 5;
						} else if (interpreteFields.isFieldMemo(field)) {

							interpreteFields.doMemo(parsedFields, fields, i);
							i = i + 1;
						} else if (interpreteFields.isFieldDocumento(field)) {

							interpreteFields.doDocumento(parsedFields, fields, i);
							i = i + 1;
						} else {
							// F4=Lista
							if ((i + 2) < fields.size() && fields.get(i + 2) != null) {
								fieldSearch = (JSONObject) fields.get(i + 2);
								if (isSearchField(fieldSearch)) {
									hasSearch = true;
									i++;
								}
								// Si es Fecha con otro Formato ddmmaaa.Avanzo otra posicion
								if (interpreteFields.isFieldFechaCompleta(fields, i)) {
									i++;
								}
								// Me fijo si tiene algo mas a la derecha,algun label o Algo asi,y avanzo 1
								// posicion Mas
								if (interpreteFields.havaExtraLabel(fields, i)) {
									i++;
								}
							}
							String labelValue = (String) field.get("text");
							Long cursorXInput = (Long) nextField.get("iX");
							// A continuacion le sumo 1 ,porque me di cuenta en
							// los GAP que el error que me tomaba mal las cosas
							// era este
							Long cursorYInput = (Long) nextField.get("iY") + 1;
							String value = (String) nextField.get("text");
							String lenght = (String) nextField.get("length");
							String tipoDato = (String) nextField.get("tipoDato");
							// Generalmente es Input,salvo en los casos especiales de Fecha,campo
							// extra,porcentaje y tambien cuando el campo
							// a la derecha es un Label,esto quiere decir,que es un campo informativo
							String typeNextField = (String) nextField.get("controlType");
							// Convierto el String InputTex a Input,porque asi lo espera la vista
							if (typeNextField.equalsIgnoreCase(TipoControlEnum.Input.getMessage())) {
								typeNextField = TipoField.Input.getMessage();
							}

							if (hasSearch == true) {
								// Vuelvo a consultar el valor del F4 para saber si es un F4 con valor o un F4
								// normal

								String searchText = (String) fieldSearch.get("text");
								String descripcionF4 = "";
								String f4Code = "";
								boolean esF4Especial = false;
								// Si no es un F4 normal
								if (!searchText.equalsIgnoreCase(TipoControlEnum.F4Lista.getMessage())) {
									esF4Especial = true;

									f4Code = searchText.substring(searchText.lastIndexOf("=") + 1);

									String valorCodigo = new String(value);
									// Si el F4 es de tipo Numerico con Signo,para que machee con la base,tengo que
									// reemplazarlos espacios con 0 y borrar
									// el ultimo caracter que seria el del signo
									if (tipoDato.equalsIgnoreCase(TipoData.NumericoSigno.getMessage())) {
										// remuevo todos los espacios
										valorCodigo = valorCodigo.replaceAll("\\s+", "");
										// valorCodigo= valorCodigo.substring(0, valorCodigo.length() - 1);
										// Reemplazo con 0
										valorCodigo = StringUtils.leftPad(valorCodigo, 15, '0');

									}
									LookupForm lookup = lookupManager.getByCodigo(f4Code, valorCodigo);
									descripcionF4 = lookup.getDescripcion();

								}
								JSONObject lookupConBusqueda = interpreteFields.createNewField(labelValue, value,
										lenght, cursorYInput, cursorXInput, TipoField.InputWithSearch.getMessage(),
										tipoDato);
								lookupConBusqueda.put("descripcion", descripcionF4);
								lookupConBusqueda.put("esF4Especial", esF4Especial);
								lookupConBusqueda.put("codigoLookup", f4Code);

								parsedFields.add(lookupConBusqueda);

							} else {

								parsedFields.add(interpreteFields.createNewField(labelValue, value, lenght,
										cursorYInput, cursorXInput, typeNextField, tipoDato));

							}
							// Salteo una posicion mas
							i++;
						}

					} else {
						/*
						 * if (interpreteFields.isFieldPorcentaje(nextField)) {
						 * interpreteFields.doPorcentajeField(field, parsedFields); i++; } else { break;
						 * }
						 */
					}
				} else {
					break;
				}

			} else {
				break;
			}

		}
		boolean hasMore = getPaginationOption(fields, i);
		// parsedFields.add(hasMore);
		parsedFields.add(interpreteFields.createNewFieldPaginationForm(hasMore));

		return parsedFields;
	}

	public JSONObject setNombreYLegajo(JSONArray fields) {
		String apellido = null;
		String legajo = null;
		int i, size, j;
		for (j = 0, size = fields.size(); j < size; j++) {
			if (apellido != null && legajo != null) {
				break;
			}
			if (apellido == null) {

				String control = (String) ((JSONObject) fields.get(j)).get("controlType");
				if (control.equalsIgnoreCase(TipoControlEnum.Label.getMessage())) {
					String valor = ((String) ((JSONObject) fields.get(j)).get("text")).toUpperCase();

					if (valor.startsWith("APELLIDO") || valor.startsWith("APEL Y NOM")) {
						apellido = (String) ((JSONObject) fields.get(j + 1)).get("text");
					}

				}

			}
			if (legajo == null) {

				String control = (String) ((JSONObject) fields.get(j)).get("controlType");
				if (control.equalsIgnoreCase(TipoControlEnum.Label.getMessage())) {
					String valor = ((String) ((JSONObject) fields.get(j)).get("text")).toUpperCase();

					if (valor.startsWith("LEGAJO") || valor.startsWith("NÚMERO LEGAJO")) {
						legajo = (String) ((JSONObject) fields.get(j + 1)).get("text");
					}

				}

			}

		}
		JSONObject datos = new JSONObject();
		datos.put("apellido", apellido);
		datos.put("legajo", legajo);
		datos.put("type", "datos");
		datos.put("tipoDato", "datos");

		return datos;

	}

	public boolean isEndList(Long cursorY) {
		if (cursorY >= 22) {
			return true;
		}
		return false;

	}

	public boolean isSearchField(JSONObject fieldSearch) {
		String searchText = (String) fieldSearch.get("text");
		if (searchText.toUpperCase().startsWith(TipoControlEnum.F4Equals.getMessage())) {
			return true;
		}

		return false;
	}

	public Map<String, String> parseFields(JSONArray fields, int getFrom) {
		// JSONArray parsedFields=new JSONArray();
		Map<String, String> parsedFields = new HashMap();
		String value = " ";
		// myFruits.put("a", "soy a");
		// myFruits.put("b", "soy b");
		int start = 0;
		for (int j = 0, size = fields.size(); j < size; j++) {

			String control = (String) ((JSONObject) fields.get(j)).get("text");
			if (control.startsWith("Agente..")) {
				start = j;
				break;
			}

		}

		for (int i = start, size = fields.size(); i < size; i++) {
			// for (int i = getFrom, size = fields.size(); i < size; i++){
			JSONObject field = (JSONObject) fields.get(i);
			JSONObject newEntry = new JSONObject();
			String fieldValue = (String) field.get("text");
			if (!field.get("type").equals("UnlockKeyboard")) {
				// if (fieldValue.startsWith("Fecha")){
				// value =(((JSONObject)
				// fields.get(i+1)).get("text")+"-"+((JSONObject)
				// fields.get(i+2)).get("text")+"-"+((JSONObject)
				// fields.get(i+3)).get("text"));
				// Con esto removemos los .....(puntos)
				// parsedFields.put(getFormatedKey((String)field.get("text")),value
				// );
				// i=i+3;
				// parsedFields.add(newEntry);
				// }else{
				if (i + 1 < fields.size()) {
					value = (String) ((JSONObject) fields.get(i + 1)).get("text");
					parsedFields.put(getFormatedKey((String) field.get("text")), value);
					i++;
					// parsedFields.add(newEntry);
				}

				// }
			} else {
				// i++;
			}

		}
		return parsedFields;
	}

	public Map<String, String> getParsedFields(JSONArray fields, int getFrom) {
		return parseFields(fields, getFrom);

	}

	public Map<String, String> getParsedFields(String data, int getFrom) {
		JSONArray fields = getFields(data);
		return parseFields(fields, getFrom);
	}

	public JSONArray generateAltaNovedadFeedOLD(String data) {
		JSONArray fields = getFields(data);
		for (int i = 0, size = fields.size(); i < size; i++) {
			JSONObject field = (JSONObject) fields.get(i);
			System.out.println("YI" + field.get("iY"));

		}
		return fields;

	}

	// Remueve ....(Puntos) y : (Dos Puntos) de las Key que manda el Comunicador
	public String getFormatedKey(String key) {
		return stripAccents(key.replaceAll("\\.+", "").replaceAll("\\:+", ""));
	}

	public static String stripAccents(String s) {
		s = Normalizer.normalize(s, Normalizer.Form.NFD);
		s = s.replaceAll("[\\p{InCombiningDiacriticalMarks}]", "");
		return s;
	}

	protected void addField(JSONArray fields, String key, Integer value) {
		// TODO Auto-generated method stub
		JSONObject newEntry = new JSONObject();
		newEntry.put(key, value);
	}

	protected Map<String, String> getUniqueFields(JSONArray fields, String[] keys) {
		Map<String, String> parsedFields = new HashMap();
		for (int i = 0, size = fields.size(); i < size; i++) {
			JSONObject field = (JSONObject) fields.get(i);
			String fieldValue = getFormatedKey((String) field.get("text"));
			for (int j = 0; j < keys.length; j++) {
				if (fieldValue.equalsIgnoreCase(keys[j])) {
					// Se agrega la key con su valor,que viene en el campo
					// proximo,por lo cual tambien se incrementa I
					JSONObject nextField = (JSONObject) fields.get(i + 1);
					String nextFieldValue = (String) nextField.get("text");
					parsedFields.put(fieldValue, nextFieldValue);
					i++;

				}

			}

		}
		return parsedFields;
	}

	public boolean isActualAndNextEqual(JSONArray fields, int i, String key) {
		Long value = (Long) ((JSONObject) fields.get(i)).get(key);
		Long nextValue = (Long) ((JSONObject) fields.get(i + 1)).get(key);
		if (value == nextValue) {
			return true;
		}
		return false;
	}

	public boolean esOpcionDisponible(String value) {

		if ((value.startsWith("2=")) || (value.startsWith("4=")) || (value.startsWith("3=") || (value.startsWith("5=")))
				|| (value.startsWith("F10=")) || (value.startsWith("6=")) || (value.startsWith("7="))) {
			return true;
		}
		return false;
	}

	public JSONArray getOpcionesDisponibles(JSONArray fields) {
		JSONArray opciones = new JSONArray();

		for (int i = 0, size = fields.size(); i < size; i++) {
			String value = ((String) ((JSONObject) fields.get(i)).get("text")).toUpperCase();
			String control = (String) ((JSONObject) fields.get(i)).get("controlType");
			if (control.equalsIgnoreCase(TipoControlEnum.Label.getMessage())) {
				if (esOpcionDisponible(value)) {
					try {
						JSONObject opcion = new JSONObject();
						String descripcion = (String) ((JSONObject) fields.get(i)).get("text");

						String[] datos = descripcion.split("=");
						opcion.put("id", datos[0]);
						opcion.put("text", datos[1]);
						opciones.add(opcion);
					} catch (ArrayIndexOutOfBoundsException e) {
						System.out.println("No tiene Opciones Disponibles");
						break;
					}
				}

			}
		}
		return opciones;
	}

	public boolean puedeOmitir(JSONArray fields) {
		if (fields == null) {
			return false;
		}
		for (int j = fields.size() - 1; j >= 0; j--) {
			Long valueY = (Long) ((JSONObject) fields.get(j)).get("iY");
			if (valueY >= 22) {
				String text = (String) ((JSONObject) fields.get(j)).get("text");
				if (text.trim().equalsIgnoreCase(GeneralEnum.Omitir.getMessage())) {
					return true;
				}
			} else {
				break;
			}
		}
		return false;
	}

	public boolean tieneHistoria(JSONArray fields) {
		if (fields == null) {
			return false;
		}
		for (int j = fields.size() - 1; j >= 0; j--) {
			Long valueY = (Long) ((JSONObject) fields.get(j)).get("iY");
			if (valueY >= 22) {
				String text = (String) ((JSONObject) fields.get(j)).get("text");
				if (text.trim().equalsIgnoreCase(GeneralEnum.Historia.getMessage())) {
					return true;
				}
			} else {
				break;
			}
		}
		return false;
	}

	public JSONArray getOpcionesDisponiblesOld(JSONArray fields) {
		JSONArray opciones = new JSONArray();

		// Busco las opciones de Arriba
		for (int i = 0, size = fields.size(); i < size; i++) {
			Long valueY = (Long) ((JSONObject) fields.get(i)).get("iY");
			if (valueY == 8) {
				try {
					JSONObject opcion = new JSONObject();
					String descripcion = (String) ((JSONObject) fields.get(i)).get("text");

					String[] datos = descripcion.split("=");
					opcion.put("id", datos[0]);
					opcion.put("text", datos[1]);
					opciones.add(opcion);
				} catch (ArrayIndexOutOfBoundsException e) {
					System.out.println("No tiene Opciones Disponibles");
					break;
				}

			} else if (valueY > 8) {
				break;
			}
		}
		// Busco las opciones de abajo

		for (int i = fields.size() - 1, size = 0; i >= size; i--) {
			Long valueY = (Long) ((JSONObject) fields.get(i)).get("iY");
			if (valueY == 22) {
				try {
					JSONObject opcion = new JSONObject();
					String descripcion = (String) ((JSONObject) fields.get(i)).get("text");

					String[] datos = descripcion.split("=");
					opcion.put("id", datos[0]);
					opcion.put("text", datos[1]);
					opciones.add(opcion);
				} catch (ArrayIndexOutOfBoundsException e) {
					System.out.println("No tiene Opciones Disponibles");
					break;
				}

			} else if (valueY < 22) {
				break;
			}
		}
		return opciones;
	}

	public JSONObject getListado(JSONArray fields, boolean isLookup) {
		JSONArray listadoFinal = new JSONArray();
		JSONArray columnas = new JSONArray();
		List<Long> coordenadasXColumnas = new ArrayList();
		JSONObject data = new JSONObject();
		JSONObject newListElements = new JSONObject();
		int start = 0;
		Long actualYPos = null;
		Long valueCursorY = null;
		Long valueCursorX = null;
		Long currentYPos = null;
		boolean specialPagination = false;
		int column = 0;
		JSONObject newRow = null;
		String valueText = "";
		Long firstColumnYPosition = 0l;
		String tipoDatoColumna;
		String controlType;
		boolean hayDatos = false;
		boolean agregado = false;

		int finalLoopPosition = 0;
		// Obtengo la posicion de donde empiezan los datos.Ni bien sabemos que
		// una opcion comienzacon la opcion "OPC,OPT",sabemos que debemos
		// comenzar
		// por la posicion siguiente
		boolean listStartFound = false;
		for (int i = 0, size = fields.size(); i < size; i++) {
			String value = (String) ((JSONObject) fields.get(i)).get("text");
			String tipoDato = (String) ((JSONObject) fields.get(i)).get("tipoDato");
			Long valueY = (Long) ((JSONObject) fields.get(i)).get("iY");
			Long valueX = (Long) ((JSONObject) fields.get(i)).get("iX");

			Long nextValueY = (Long) ((JSONObject) fields.get(i)).get("iY");
			if (listStartFound == true) {
				String control = (String) ((JSONObject) fields.get(i)).get("controlType");

				if (control.equalsIgnoreCase(TipoControlEnum.Input.getMessage())) {
					start = i;
					break;
				} else if (control.equalsIgnoreCase(TipoControlEnum.Label.getMessage())) {
					if (!value.trim().isEmpty()) {
						// Algunas columnas vienen basura,por ejemplo espacios.O en algunos casos,cuando
						// el contenido es vacio y no hay un INPUT,para
						// tomar de referencia y saber donde hay que cortar,se sigue agregando como
						// nombre de columna hasta los F3 ,F12,etc.
						// Mientras la posicion de Y sea la misma,es dato de la columna.
						if (firstColumnYPosition == valueY) {
							coordenadasXColumnas.add(valueX + 1);
							columnas.add(value);
						}
					}
				}
			} else {
				if (!value.trim().toUpperCase().startsWith("OPCIONES")
						&& value.trim().toUpperCase().startsWith("OPC")) {
					listStartFound = true;
					// Seteo la primer posicion de X que deberian ser la misma para todas las
					// columnas
					firstColumnYPosition = valueY;
					// coordenadasXColumnas.add(valueX+1);

					/// start=i+1;
					// if (valueY!=nextValueY){
					// break;
					// }

				}
			}

		}
		// Hay paginaciones que solo me viene el contenido de la tabla,sin nada
		// mas alrededor,sin las columnas,sin las Filas del F12,etc.
		// Por eso mismo,pregunto donde empezar,en dependencias paasa esto.Y
		// antes de la tabla,me vienen 2 filas vacias que no se que son,
		// por eso mismo,hago una logica,que empieze en el indice cuando una
		// fila y la que le sigue son iguales las posiciones de Y
		if (start == 0) {
			specialPagination = true;
			for (int i = 0, size = fields.size(); i < size; i++) {
				Long positionY = (Long) ((JSONObject) fields.get(i)).get("iY");
				Long nextPositionY = (Long) ((JSONObject) fields.get(i + 1)).get("iY");
				if (positionY == nextPositionY) {
					start = i;
					hayDatos = true;
					break;
				}
			}
		}
		// Si esto es igual a 0,significa que no hay ningun dato
		if (start != 0 || hayDatos) {
			for (int i = start, size = fields.size(); i < size; i++) {

				currentYPos = (Long) ((JSONObject) fields.get(i)).get("iY") + 1;
				valueCursorY = currentYPos;
				valueText = (String) ((JSONObject) fields.get(i)).get("text");
				valueCursorX = (Long) ((JSONObject) fields.get(i)).get("iX") + 1;
				tipoDatoColumna = (String) ((JSONObject) fields.get(i)).get("tipoDato");
				controlType = (String) ((JSONObject) fields.get(i)).get("controlType");

				newRow = new JSONObject();

				if (actualYPos == null) {
					actualYPos = currentYPos;
					newListElements = new JSONObject();
					// Si el tipo de Dato es vacio,no hacer nada,porque es dato basura,salvo que sea
					// un input,que a veces el tipo de Dato viene vacio y en otras Alfanumerico
					if (controlType.equalsIgnoreCase(TipoField.Input_Text.getMessage())
							|| valorPertenceAColumna(coordenadasXColumnas, valueCursorX, isLookup)) {
						newListElements.put(column, createNewItem(newRow, valueText, valueCursorY, valueCursorX));
						column++;
					}
					/*
					 * if (valueText.trim().isEmpty()){ if (!tipoDatoColumna.isEmpty() ){
					 * newListElements.put(column, createNewItem(newRow, valueText, valueCursorY,
					 * valueCursorX)); column++; }else if
					 * (controlType.equalsIgnoreCase(TipoField.Input_Text.getMessage())){
					 * newListElements.put(column, createNewItem(newRow, valueText, valueCursorY,
					 * valueCursorX)); column++; } //Puede tener algo el Texto,pero puede ser
					 * basura,como los 0000 que vienen a veces,se deberia cumplir que el valor sea
					 * 0000 // y que el tipo de Dato sea vacio para no ponerlo.Porque puede venir un
					 * 0000 que sea valido }else if ((!tipoDatoColumna.isEmpty()) ||
					 * (tipoDatoColumna.isEmpty() && !valueText.equalsIgnoreCase("0000")) ){
					 * newListElements.put(column, createNewItem(newRow, valueText, valueCursorY,
					 * valueCursorX)); column++; }
					 */

				} else if (currentYPos == actualYPos) {
					actualYPos = currentYPos;
					if (valorPertenceAColumna(coordenadasXColumnas, valueCursorX, isLookup)) {
						newListElements.put(column, createNewItem(newRow, valueText, valueCursorY, valueCursorX));
						column++;
					}

					/*
					 * if (valueText.trim().isEmpty()){ if (!tipoDatoColumna.isEmpty()){
					 * newListElements.put(column, createNewItem(newRow, valueText, valueCursorY,
					 * valueCursorX)); column++; }else if
					 * (controlType.equalsIgnoreCase(TipoField.Input_Text.getMessage())){
					 * newListElements.put(column, createNewItem(newRow, valueText, valueCursorY,
					 * valueCursorX)); column++; } }else if ((!tipoDatoColumna.isEmpty()) ||
					 * (tipoDatoColumna.isEmpty() && !valueText.equalsIgnoreCase("0000")) ){
					 * newListElements.put(column, createNewItem(newRow, valueText, valueCursorY,
					 * valueCursorX)); column++; }
					 */

				}
				if (currentYPos != actualYPos) {
					// Guardo en el array el listado anterior de elementos
					listadoFinal.add(newListElements);
					agregado = true;
					// Pregunto si el siguiente es distinto,,si es asi,se hace el
					// break del loop,y se guarda la posicion actual,porque apartir
					// de esta
					// se puede obtener Si hay mas o no elemento en la lista
					if (isEndList(fields, i)) {
						finalLoopPosition = i;
						break;
					}
					actualYPos = currentYPos;
					column = 0;
					newListElements = new JSONObject();
					agregado = false;
					if (controlType.equalsIgnoreCase(TipoField.Input_Text.getMessage())
							|| valorPertenceAColumna(coordenadasXColumnas, valueCursorX, isLookup)) {
						newListElements.put(column, createNewItem(newRow, valueText, valueCursorY, valueCursorX));
						column++;
					}

					/*
					 * if (valueText.trim().isEmpty()){ if (!tipoDatoColumna.isEmpty()){
					 * newListElements.put(column, createNewItem(newRow, valueText, valueCursorY,
					 * valueCursorX)); column++; }else if
					 * (controlType.equalsIgnoreCase(TipoField.Input_Text.getMessage())){
					 * newListElements.put(column, createNewItem(newRow, valueText, valueCursorY,
					 * valueCursorX)); column++; } }else if ((!tipoDatoColumna.isEmpty()) ||
					 * (tipoDatoColumna.isEmpty() && !valueText.equalsIgnoreCase("0000")) ){
					 * newListElements.put(column, createNewItem(newRow, valueText, valueCursorY,
					 * valueCursorX)); column++; }
					 */

				}

				// if (!isActualAndNextEqual(fields,i,"iY")){
				// break;
				// }

			}
		} else {
			// Lo ponemos en Falso por si se puso en verdadero en la linea de mas arriba :if
			// (start == 0) {
			specialPagination = false;
		}
		// Puede ser que este sea el caso cuando el + viene en la misma ultima linea y
		// queda una linea sin agregar
		if (agregado == false) {
			Object element = newListElements.get(2);
			// Esto pasa porque a veces,queda para agregar un objecto con el F12 y el
			// CopyRight,generalmente queda nula la posicion 2 ,donde en
			// los objetos que necesitamos suele estar el campo descripcion
			if (element != null)
				listadoFinal.add(newListElements);

		}
		data.put("columnas", columnas);

		data.put("list", listadoFinal);

		// Envio con el listado,si hay mas info a mostrar o no.Para hacer
		// esto,sabemos que en unos de los ultimos campos (size-6),si hay
		// mas data,nos muestra un "More Data",sino "Bottom"
		//
		if (isLookup) {

			data.put("next", (getPaginationOptionLookup(fields, 0)));

		} else {
			data.put("next", (getPaginationOption(fields, finalLoopPosition)));
		}

		if (specialPagination) {
			data.put("searchFields", new JSONArray());

		} else {
			data.put("searchFields", getBusquedaFields(fields));

		}

		return data;
	}
	
	public JSONObject getListadoVacio(JSONArray fields, boolean isLookup) {
		JSONObject data = new JSONObject();
		
		data.put("columnas", getOnlyColumnas(fields));

		data.put("list", new JSONArray());
		
		data.put("searchFields", getBusquedaFields(fields));
		
		return data;
	}

	private boolean valorPertenceAColumna(List<Long> coordenadasXColumnas, Long valueCursorX, boolean isLookup) {
		// Alguna lista vino sin columnas,entonces mandamos todos los datos a que son
		// validos
		if (coordenadasXColumnas.isEmpty()) {
			return true;
		}
		if (isLookup) {
			return true;
		}
		for (int i = 0, size = coordenadasXColumnas.size(); i < coordenadasXColumnas.size(); i++) {
			if (coordenadasXColumnas.get(i).equals(valueCursorX)) {
				return true;
			}
		}
		return false;
	}

	public JSONArray getBusquedaFields(JSONArray fields) {
		String value = null, control, lastPositionValue, nextPositionValue = "";
		JSONArray listadoCamposBusqueda = new JSONArray();
		Long positionY, positionX;
		int i = 0;
		while (value == null || !value.trim().startsWith("Opc")) {

			// A veces los listados vienen sin las columnas,asi que para evitar
			// el Loop infinito,se pregunta esto
			if (fields.size() <= i) {
				break;
			}

			value = (String) ((JSONObject) fields.get(i)).get("text");
			control = (String) ((JSONObject) fields.get(i)).get("controlType");
			if (control.equalsIgnoreCase(TipoControlEnum.Input.getMessage())) {
				JSONObject searchField = new JSONObject();
				positionY = (Long) ((JSONObject) fields.get(i)).get("iY") + 1;
				positionX = (Long) ((JSONObject) fields.get(i)).get("iX") + 1;
				lastPositionValue = (String) ((JSONObject) fields.get(i - 1)).get("text");
				nextPositionValue = (String) ((JSONObject) fields.get(i + 1)).get("text");
				searchField.put("cursorY", positionY);
				searchField.put("cursorX", positionX);
				searchField.put("name", lastPositionValue);
				searchField.put("hasLook", false);
				searchField.put("value", value);
				if (nextPositionValue.equalsIgnoreCase(TipoControlEnum.F4Lista.getMessage())
						|| nextPositionValue.equalsIgnoreCase(TipoControlEnum.F4ListaV2.getMessage())) {
					searchField.put("hasLook", true);
				}
				listadoCamposBusqueda.add(searchField);
			}
			i++;
		}
		return listadoCamposBusqueda;
	}

	public JSONArray getOnlyColumnas(JSONArray fields) {
		int start = 0;
		boolean listStartFound = false;
		Long firstColumnYPosition = null;
		JSONArray columnas = new JSONArray();
		List<Long> coordenadasXColumnas = new ArrayList();

		for (int i = 0, size = fields.size(); i < size; i++) {
			String value = (String) ((JSONObject) fields.get(i)).get("text");
			String tipoDato = (String) ((JSONObject) fields.get(i)).get("tipoDato");
			Long valueY = (Long) ((JSONObject) fields.get(i)).get("iY");
			Long valueX = (Long) ((JSONObject) fields.get(i)).get("iX");

			Long nextValueY = (Long) ((JSONObject) fields.get(i)).get("iY");
			if (listStartFound == true) {
				String control = (String) ((JSONObject) fields.get(i)).get("controlType");

				if (control.equalsIgnoreCase(TipoControlEnum.Input.getMessage())) {
					start = i;
					break;
				} else if (control.equalsIgnoreCase(TipoControlEnum.Label.getMessage())) {
					if (!value.trim().isEmpty()) {
						// Algunas columnas vienen basura,por ejemplo espacios.O en algunos casos,cuando
						// el contenido es vacio y no hay un INPUT,para
						// tomar de referencia y saber donde hay que cortar,se sigue agregando como
						// nombre de columna hasta los F3 ,F12,etc.
						// Mientras la posicion de Y sea la misma,es dato de la columna.
						if (firstColumnYPosition == valueY) {
							coordenadasXColumnas.add(valueX + 1);
							columnas.add(value);
						}
					}
				}
			} else {
				if (!value.trim().toUpperCase().startsWith("OPCIONES")
						&& value.trim().toUpperCase().startsWith("OPC")) {
					listStartFound = true;
					// Seteo la primer posicion de X que deberian ser la misma para todas las
					// columnas
					firstColumnYPosition = valueY;
					// coordenadasXColumnas.add(valueX+1);

					/// start=i+1;
					// if (valueY!=nextValueY){
					// break;
					// }

				}
			}

		}
		return columnas;
	}

	public JSONObject createNewItem(JSONObject node, String valueText, Long valueCursorY, Long valueCursorX) {
		node.put("text", valueText);
		node.put("cursorY", valueCursorY);
		node.put("cursorX", valueCursorX);
		return node;
	}

	public JSONObject createNewItemWithLenght(JSONObject node, String valueText, Long valueCursorY, Long valueCursorX,
			String length) {
		node.put("text", valueText);
		node.put("cursorY", valueCursorY);
		node.put("cursorX", valueCursorX);
		node.put("length", length);

		return node;
	}

	public JSONObject createItemWithControlType(JSONObject node, String valueText, Long valueCursorY, Long valueCursorX,
			String controlType) {
		node.put("text", valueText);
		node.put("cursorY", valueCursorY);
		node.put("cursorX", valueCursorX);
		node.put("controlType", controlType);
		return node;
	}

	public boolean isEndList(JSONArray fields, int i) {
		// Si el proximo es el ultimo elemento(A veces no manda nada mas despues
		// del "More" o el Bottom)
		if (fields.size() == i + 1)
			return true;
		Long value = (Long) ((JSONObject) fields.get(i)).get("iY");
		Long nextValue = (Long) ((JSONObject) fields.get(i + 1)).get("iY");

		// Si la posicion a evaluar esta en la linea del error (Manda 22,pero es
		// 23),es el fin de la lista
		if (value == 22) {
			return true;
		}

		// Si la posicion del siguiente es distintinta,es el fin de la lista
		if (value == nextValue) {
			return false;
		}
		//
		return true;
	}

	public String getFieldValue(JSONArray fields, int index) {
		String valueField = (String) ((JSONObject) fields.get(index)).get("text");
		return valueField;

	}

	public boolean getPaginationOptionLookup(JSONArray fields, int index) {
		String value;
		for (int i = index, size = fields.size(); i < size; i++) {
			value = getFieldValue(fields, i);
			if (isEqualToPaginationMarker(value)) {
				// Si el proximo esta en la linea 22 0 23 ,significa que el marcador,es un
				// marcador verdadero,porque puede ser justo una palabra
				// que se este usando como texto en el medio de algun dato
				if (i + 1 == fields.size()) {
					return isListFinal(value) ? false : true;
				}
				Long valueYNext = (Long) ((JSONObject) fields.get(i + 1)).get("iY");
				if (valueYNext == 22 || valueYNext == 23) {
					return isListFinal(value) ? false : true;
				}

			}
		}
		return false;
	}

	public boolean getPaginationOption(JSONArray fields, int index) {
		String value;
		for (int i = index, size = fields.size(); i < size; i++) {
			value = getFieldValue(fields, i);
			if (isEqualToPaginationMarker(value)) {

				return isListFinal(value) ? false : true;

			}
		}
		return false;
	}

	public boolean isListHasMore(String value) {
		String valueToUpper = value.toUpperCase();
		if ((valueToUpper.startsWith(GeneralEnum.Pagination_Mas.getMessage()))
				|| (valueToUpper.startsWith(GeneralEnum.Pagination_More.getMessage()))
				|| (valueToUpper.startsWith(GeneralEnum.Pagination_More_char.getMessage()))
				|| (valueToUpper.startsWith(GeneralEnum.Pagination_More_Sign.getMessage()))
				|| (valueToUpper.startsWith(GeneralEnum.Pagination_Mas_SPA_ACENTO.getMessage()))) {
			return true;
		}
		// Este caso por ahora pasa con el Listado prin de Gap
		if ((valueToUpper.startsWith(GeneralEnum.F3.getMessage().toUpperCase()))) {
			return true;
		}
		return false;
	}

	public boolean isListFinal(String value) {
		String valueToUpper = value.toUpperCase();
		if ((valueToUpper.startsWith(GeneralEnum.Pagination_Bottom.getMessage()))
				|| (valueToUpper.startsWith(GeneralEnum.Pagination_Final.getMessage()))
				|| (valueToUpper.startsWith(GeneralEnum.Pagination_Final_Sign.getMessage()))) {
			return true;
		}
		return false;
	}

	public boolean isEqualToPaginationMarker(String value) {
		if (isListFinal(value) || isListHasMore(value)) {
			return true;
		}

		return false;
	}
}