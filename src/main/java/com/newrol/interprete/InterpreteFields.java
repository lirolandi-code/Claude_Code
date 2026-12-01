package com.newrol.interprete;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.form.DocumentoForm;
import com.newrol.form.MemoForm;
import com.newrol.form.TipoControlEnum;
import com.newrol.form.TipoField;
import com.newrol.manager.DocumentoManager;
import com.newrol.manager.MemoManager;

@Service("interpreteService")
public class InterpreteFields {
	
	@Autowired
	MemoManager memoManager;
	
	@Autowired
	DocumentoManager documentoManager;
	
	public void doPorcentajeField(JSONObject field, JSONArray parsedFields) {

		String labelValue = "-";
		Long cursorX = (Long) field.get("iX");
		Long cursorY = (Long) field.get("iY") + 1;
		String value = (String) field.get("text");
		String lenght = (String) field.get("length");
		String tipoDato = (String) field.get("tipoDato");

		// Agrego el nuevo input
		parsedFields.add(createNewField(labelValue, value, lenght, cursorY, cursorX, "", tipoDato));
		JSONObject firstPorcentajeField = (JSONObject) parsedFields.get(parsedFields.size() - 3);

		// Como ya se que lo que fui agregando es de tipo Porcentaje ,seteo en 4
		// posisiones atras,que el tipo de campo es de Porcentaje
		firstPorcentajeField.put("type", TipoField.Porcentaje.getMessage());
		// Le cambio el tipo a los 2 valores anteriores indicando que son hijos
		// de Porcentaje
		((JSONObject) parsedFields.get(parsedFields.size() - 2)).put("type", TipoField.PorcentajeHijo.getMessage());
		((JSONObject) parsedFields.get(parsedFields.size() - 1)).put("type", TipoField.PorcentajeHijo.getMessage());
	}

	public void doPorcentajeTest(JSONArray parsedFields, JSONArray fields, int i) {
		JSONObject label = (JSONObject) fields.get(i);
		JSONObject primer = (JSONObject) fields.get(i + 1);
		String lenghtPrimer = (String) primer.get("length");

		JSONObject segundo = (JSONObject) fields.get(i + 3);
		String lenghtSegundo = (String) segundo.get("length");

		JSONObject tercer = (JSONObject) fields.get(i + 4);
		String lenghtTercer = (String) tercer.get("length");

		String primerValue = (String) primer.get("text");
		String segundoValue = (String) segundo.get("text");
		String terceroValue = (String) tercer.get("text");
		String tipoDato = (String) primer.get("tipoDato");

		String labelText = (String) label.get("text");

		parsedFields.add(createNewField(labelText, primerValue, lenghtPrimer, getCursorY(primer) + 1,
				getCursorX(primer), TipoField.Porcentaje.getMessage(), tipoDato));
		parsedFields.add(createNewField(labelText, segundoValue, lenghtSegundo, getCursorY(segundo) + 1,
				getCursorX(segundo), TipoField.PorcentajeHijo.getMessage(), tipoDato));
		parsedFields.add(createNewField(labelText, terceroValue, lenghtTercer, getCursorY(tercer) + 1,
				getCursorX(tercer), TipoField.PorcentajeHijo.getMessage(), tipoDato));

	}
	
	public void doMemo(JSONArray parsedFields, JSONArray fields, int i) {
		JSONObject label = (JSONObject) fields.get(i);
		JSONObject input = (JSONObject) fields.get(i + 1);
		
		String textoLabel = (String) label.get("text");
		String textoInput = (String) input.get("text");
		//textoInput voy a buscar el Id y se 
		
		int id = 0;
		if (textoInput != null && !"".equals(textoInput)) {
			if (!"".equals(textoInput.trim())) {
				id = Integer.parseInt(textoInput.trim());
			
				/*
				 * Aca se busca por id el memo que esta en la base mysql
				 * */
				MemoForm memo = memoManager.getById(id);
				if (memo != null && memo.getTexto()!=null) {
					textoInput = memo.getTexto();
				}else{
					textoInput="";
				}
			}
		}
		
		String lenghtInput = (String) input.get("length");

		JSONObject memoObject = createNewField(textoLabel, textoInput, lenghtInput, getCursorY(input) + 1,
				getCursorX(input), TipoField.Input.getMessage(), TipoField.Memo.getMessage());
		memoObject.put("id", id);
		
		parsedFields.add(memoObject);
	}
	
	public void doDocumento(JSONArray parsedFields, JSONArray fields, int i) {
		JSONObject label = (JSONObject) fields.get(i);
		JSONObject input = (JSONObject) fields.get(i + 1);
		
		String textoLabel = (String) label.get("text");
		String textoInput = (String) input.get("text");
		//textoInput voy a buscar el Id y se 
		
		int id = 0;
		String descripcion = "";
		if (textoInput != null && !"".equals(textoInput)) {
			if (!"".equals(textoInput.trim())) {
				id = Integer.parseInt(textoInput.trim());
				/*
				 * Aca se busca por id el memo que esta en la base mysql
				 * */
				DocumentoForm documento = documentoManager.getById(id);
				if (documento != null && documento.getNombre()!=null ) {
					textoInput = documento.getNombre();
					descripcion = documento.getDescripcion();
				}else{
					textoInput="";
				}
			}
		}
		
		String lenghtInput = (String) input.get("length");

		JSONObject documentoObject = createNewField(textoLabel, textoInput, lenghtInput, getCursorY(input) + 1,
				getCursorX(input), TipoField.Input.getMessage(), TipoField.Documento.getMessage());
		documentoObject.put("id", id);
		documentoObject.put("descripcion", descripcion);
		
		parsedFields.add(documentoObject);
	}

	public boolean isFieldPorcentaje(JSONObject fieldSearch) {
		String searchText = (String) fieldSearch.get("text");
		if (searchText.equalsIgnoreCase(TipoControlEnum.SignoPorcentaje.getMessage())) {
			return true;
		}
		return false;
	}

	public boolean isFieldPorcentajeTest(JSONArray fields, int i) {
		// String searchText =(String) fieldSearch.get("text");
		
		if ((i+5) < fields.size()){
			String nextFieldPorcentaje = (String) ((JSONObject) fields.get(i + 5)).get("text");

			if (nextFieldPorcentaje.equalsIgnoreCase(TipoControlEnum.SignoPorcentaje.getMessage())) {
				return true;
			}
			return false;
		}else{
			return false;
		}
	
	}
	
	public boolean isFieldMemo(JSONObject field) {
		String texto = (String) field.get("text");
		if (texto.toUpperCase().startsWith(TipoControlEnum.Memo.getMessage())) {
			return true;
		}
		return false;
	}
	
	public boolean isFieldDocumento(JSONObject field) {
		String texto = (String) field.get("text");
		if (texto.toUpperCase().startsWith(TipoControlEnum.Documento.getMessage())) {
			return true;
		}
		return false;
	}

	public boolean isFieldFecha(JSONArray fields, int i) {
		// TODO Auto-generated method stub
		if ((i + 2) > (fields.size() - 1) || (i + 4) > (fields.size() - 1)) {
			return false;
		}
		String labelIndicatorOne = (String) ((JSONObject) fields.get(i + 2)).get("text");
		String labelIndicatorTwo = (String) ((JSONObject) fields.get(i + 4)).get("text");

		if (labelIndicatorOne.equalsIgnoreCase(TipoField.fechaIndicator.getMessage())
				&& labelIndicatorTwo.equalsIgnoreCase(TipoField.fechaIndicator.getMessage())) {
			return true;

		}
		return false;

	}

	public boolean isFieldFechaCompleta(JSONArray fields, int i) {
		// Si es fechaCompleta especial,me viene 2 campos despues,el lable
		// ddmmaaaa
		String labelFecha = ((String) ((JSONObject) fields.get(i + 2)).get("text")).toUpperCase();
		if (labelFecha.equalsIgnoreCase(TipoField.Fecha_Completa_Indicador.getMessage())) {
			return true;
		}
		return false;

	}

	public JSONObject createNewField(String valueText, String value, String length, Long valueCursorY,
			Long valueCursorX, String type, String tipoDato) {
		JSONObject node = new JSONObject();
		//	Remuevo los .(puntos) ,del 5250 vienen puntos que no nos sirven
		valueText=valueText.replaceAll("\\.", "");
		node.put("text", valueText);
		node.put("value", value.trim());
		/*if (type!=null && tipoDato!=null){
			if (type.equalsIgnoreCase(TipoField.InputWithSearch.getMessage()) && tipoDato.equalsIgnoreCase("alfanumerico")){
			 //Solo en esta ocasion no hacemos Trim	
				node.put("value", value);
			}
		}*/
		
		node.put("cursorY", valueCursorY);
		node.put("cursorX", valueCursorX);
		node.put("type", type);
		node.put("length", length);
		node.put("tipoDato", tipoDato);

		return node;
	}
	
	public JSONObject createNewFieldSinTrim(String valueText, String value, String length, Long valueCursorY,
			Long valueCursorX, String type, String tipoDato) {
		JSONObject node = new JSONObject();
		//	Remuevo los .(puntos) ,del 5250 vienen puntos que no nos sirven
		valueText=valueText.replaceAll("\\.", "");
		node.put("text", valueText);
		node.put("value", value);
		/*if (type!=null && tipoDato!=null){
			if (type.equalsIgnoreCase(TipoField.InputWithSearch.getMessage()) && tipoDato.equalsIgnoreCase("alfanumerico")){
			 //Solo en esta ocasion no hacemos Trim	
				node.put("value", value);
			}
		}*/
		
		node.put("cursorY", valueCursorY);
		node.put("cursorX", valueCursorX);
		node.put("type", type);
		node.put("length", length);
		node.put("tipoDato", tipoDato);

		return node;
	}

	public JSONObject createNewFieldPaginationForm(boolean value) {
		JSONObject node = new JSONObject();
		node.put("value", value);
		node.put("type", TipoField.hasNext);
		return node;
	}

	public void doFecha(JSONArray parsedFields, JSONArray fields, int i) {
		String labelFecha = (String) ((JSONObject) fields.get(i)).get("text");
		String tipoDato = (String) ((JSONObject) fields.get(i)).get("tipoDato");

		JSONObject dia = (JSONObject) fields.get(i + 1);
		JSONObject mes = (JSONObject) fields.get(i + 3);
		JSONObject anio = (JSONObject) fields.get(i + 5);
		parsedFields.add(createNewField(labelFecha, getValue(dia), "", getCursorY(dia) + 1, getCursorX(dia),
				TipoField.fecha.getMessage(), tipoDato));
		parsedFields.add(createNewField("", getValue(mes), "", getCursorY(mes) + 1, getCursorX(mes), "", tipoDato));
		parsedFields.add(createNewField("", getValue(anio), "", getCursorY(anio) + 1, getCursorX(anio), "", tipoDato));
		//Aca ,hay que hacer algo raro por un requerimiento de Rol IT.A Ellos el anio 2000 ,le viene vacio,por lo que 
		//hay que preguntar si la fecha no es vacia y el anio si,mandar un 00 como anio
		String valorAnio=getValue(anio);
		if (getValue(dia)!="" && valorAnio.trim().isEmpty()){
			parsedFields.add(createNewField("fechaCompleta",
					getValueTotalFecha(getValue(dia), getValue(mes), "00"), "", 0L, 0L, "", tipoDato));
		}else{
			parsedFields.add(createNewField("fechaCompleta",
					getValueTotalFecha(getValue(dia), getValue(mes), getValue(anio)), "", 0L, 0L, "", tipoDato));
		}


	}

	private String getValueTotalFecha(String dia, String mes, String anio) {
		if (dia.equalsIgnoreCase("") || dia.equalsIgnoreCase("") || anio.equalsIgnoreCase("")) {
			return "";
		}
		SimpleDateFormat input = new SimpleDateFormat("MM/dd/yy");
		SimpleDateFormat output = new SimpleDateFormat("MM/dd/yyyy");

		Date fechaCompleta = null;
		try {
			fechaCompleta = input.parse(mes + "/" + dia + "/" + anio);
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			return "";
		}

		return output.format(fechaCompleta);
	}

	public Long getCursorX(JSONObject field) {
		return (Long) field.get("iX");
	}

	public Long getCursorY(JSONObject field) {
		return (Long) field.get("iY");

	}

	public String getValue(JSONObject field) {
		return (String) field.get("text");

	}

	public boolean havaExtraLabel(JSONArray fields, int i) {
		JSONObject fieldActual = (JSONObject) fields.get(i);
		JSONObject nextField = (JSONObject) fields.get(i + 2);
		Long posicionFieldActual = (Long) fieldActual.get("iY");
		Long posicionNextField = (Long) nextField.get("iY");

		String controlNext = (String) nextField.get("controlType");

	
			if (controlNext.equalsIgnoreCase(TipoControlEnum.Label.getMessage())) {

				if (posicionFieldActual == posicionNextField) {
					return true;
				}

			}
		return false;

	}
	
}
