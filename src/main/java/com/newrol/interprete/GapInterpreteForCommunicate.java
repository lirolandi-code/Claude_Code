package com.newrol.interprete;

import java.math.BigInteger;
import java.text.Normalizer;
import java.util.List;

import org.apache.commons.lang.math.NumberUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.form.DocumentoForm;
import com.newrol.form.GapFormField;
import com.newrol.form.MemoForm;
import com.newrol.form.RowSelected;
import com.newrol.form.RowSelectedWithFields;
import com.newrol.form.TipoData;
import com.newrol.form.TipoField;
import com.newrol.manager.DocumentoManager;
import com.newrol.manager.MemoManager;

@Service("gapInterpreteForCommunicate")
public class GapInterpreteForCommunicate {

	@Autowired
	private MemoManager memoManager;

	@Autowired
	private DocumentoManager documentoManager;

	public boolean test = false;

	public String getCallPantallaPrincipal(String sessionId) {
		String call = "{'fields':[{'attributes':'HostField|292|73|22|6','cursorX':7,'cursorY':23,'length':'73',"
				+ "'data':'CALL CAO1000                                                           '}],'sessionId':'"
				+ sessionId + "'," + "'i36Session':'','aidKey':{'cursorY':'22','cursorX':'6','value':'33554432'}}";
		return call;
	}

	public String getCallDinamico(String sessionId, String callField) {
		String call = "{'fields':[{'attributes':'HostField|292|73|22|6','cursorX':7,'cursorY':23,'length':'73',"
				+ "'data':'" + callField + "'}],'sessionId':'" + sessionId + "',"
				+ "'i36Session':'','aidKey':{'cursorY':'22','cursorX':'6','value':'33554432'}}";
		return call;
	}

	public String getSituar(String sessionId, String searchValue) {

		String call = "{'fields':[{'attributes':'HostField|52429092|6|4|73','cursorX':74,'cursorY':5,'length':'6','data':'"
				+ searchValue + "'}]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'4','cursorX':'73','value':'33554432'}}";
		return call;
	}

	public String getDeletePrincipal(String sessionId, RowSelected row) {
		// TODO Auto-generated method stub
		String novedadSinFirmar = "{'fields':[{'attributes':'HostField|52429092|1|6|2','cursorX':" + row.getCursorX()
				+ ",'cursorY':" + row.getCursorY() + ",'length':'1','data':'4'}],'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'5','cursorX':'2','value':'33554432'}}";
		return novedadSinFirmar;
	}

	public String getAnularPrincipal(String sessionId, RowSelected row) {
		// TODO Auto-generated method stub
		String anular = "{'fields':[{'attributes':'HostField|52429092|1|6|2','cursorX':" + row.getCursorX()
				+ ",'cursorY':" + row.getCursorY() + ",'length':'1','data':'4'}],'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'5','cursorX':'4','value':'33554432'}}";
		return anular;
	}

	public String getJustificarPrincipal(String sessionId, RowSelected row) {
		// TODO Auto-generated method stub
		String justificar = "{'fields':[{'attributes':'HostField|52429092|1|6|2','cursorX':" + row.getCursorX()
				+ ",'cursorY':" + row.getCursorY() + ",'length':'1','data':'6'}],'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'5','cursorX':'4','value':'33554432'}}";
		return justificar;
	}

	public String getInjustificarPrincipal(String sessionId, RowSelected row) {
		// TODO Auto-generated method stub
		String justificar = "{'fields':[{'attributes':'HostField|52429092|1|6|2','cursorX':" + row.getCursorX()
				+ ",'cursorY':" + row.getCursorY() + ",'length':'1','data':'7'}],'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'5','cursorX':'4','value':'33554432'}}";
		return justificar;
	}

	public String getPrincipalLookUp(String sessionId, RowSelected row) {

		String call = "{'fields':[]," + "'sessionId':'" + sessionId + "','i36Session':'','aidKey':{'cursorY':"
				+ row.getCursorY() + ",'cursorX':" + row.getCursorX() + ",'value':'8'}}";
		return call;
	}

	public String getPrincipalPaginateNext(String sessionId) {
		String call = "{'fields':[]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'3','cursorX':'47','value':'268435456'}}";
		return call;
	}

	public String getPrincipalPaginatePrev(String sessionId) {
		String call = "{'fields':[]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'3','cursorX':'47','value':'134217728'}}";
		return call;
	}

	public String getPrincipalLookUpNext(String sessionId) {
		String call = "{'fields':[]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'3','cursorX':'47','value':'268435456'}}";
		return call;
	}

	public String getPrincipalLookUpPrev(String sessionId) {
		String call = "{'fields':[]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'3','cursorX':'47','value':'134217728'}}";
		return call;
	}

	public String getPrincipalLookup(String sessionId, String searchValue) {
		String call = "{'fields':[{'attributes':'HostField|52429092|6|4|73','cursorX':48,'cursorY':4,'length':'30','data':'"
				+ searchValue + "'}]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'3','cursorX':'47','value':'33554432'}}";
		return call;
	}

	public String getPrincipalLookupSeleccion(String sessionId, RowSelected row) {
		String call = "{'fields':[{'attributes':'HostField|52429092|6|4|73','cursorX':" + row.getCursorX()
				+ ",'cursorY':" + row.getCursorY() + ",'length':'30','data':'1'}]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'0','cursorX':'0','value':'33554432'}}";
		return call;
	}

	public String getEnterSeleccionLookupPrincipal(String sessionId) {
		String enter = "{'fields':[],'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'4','cursorX':'2','value':'33554432'}}";
		return enter;
	}

	public String getPrincipalSeleccion(String sessionId, RowSelected row) {
		String call = "{'fields':[{'attributes':'HostField|52429092|6|4|73','cursorX':" + row.getCursorX()
				+ ",'cursorY':" + row.getCursorY() + ",'length':'30','data':'2'}]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'0','cursorX':'0','value':'33554432'}}";
		return call;
	}

	public String getFormListSeleccion(String sessionId, RowSelected row) {
		String call = "{'fields':[{'attributes':'HostField|52429092|6|4|73','cursorX':" + row.getCursorX()
				+ ",'cursorY':" + row.getCursorY() + ",'length':'30','data':'2'}]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'0','cursorX':'0','value':'33554432'}}";
		return call;
	}

	public String getExit(String sessionId) {
		String callNovedades = "{'fields':[{'attributes':'HostField|292|73|22|6','cursorX':7,'cursorY':23,'length':'73',"
				+ "'data':'06                                                           '}],'sessionId':'" + sessionId
				+ "'," + "'i36Session':'','aidKey':{'cursorY':'22','cursorX':'6','value':'33554432'}}";
		return callNovedades;
	}

	public String getTestForm(String sessionId) {
		// 24 19 porcentaje 24 20 X
		// 'cursorX':24,'cursorY':17,'length':'1','data':'999' dias
		// 24 12 Segund apantalla
		// 24 17 3 pantalla X
		String call = "{'fields':[{'attributes':'HostField|119537956|3|16|23','cursorX':24,'cursorY':11,'length':'1','data':'02'}],"
				+ "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'10','cursorX':'23','value':'33554432'}}";
		// String
		// call="{'fields':[{'attributes':'HostField|119537956|3|10|23','cursorX':24,'cursorY':11,'length':'3','data':'
		// 1
		// '},{'attributes':'HostField|119537956|2|11|23','cursorX':24,'cursorY':12,'length':'2','data':'1
		// '},{'attributes':'HostField|119537956|5|12|23','cursorX':24,'cursorY':13,'length':'5','data':'
		// 305
		// '},{'attributes':'HostField|119537956|5|13|23','cursorX':24,'cursorY':14,'length':'5','data':'
		// '},{'attributes':'HostField|119537956|2|14|23','cursorX':24,'cursorY':15,'length':'2','data':'
		// '},{'attributes':'HostField|119537956|2|15|23','cursorX':24,'cursorY':16,'length':'2','data':'
		// '},{'attributes':'HostField|119537956|3|16|23','cursorX':24,'cursorY':17,'length':'3','data':'
		// '},{'attributes':'HostField|52429092|3|17|23','cursorX':24,'cursorY':18,'length':'3','data':'
		// '},{'attributes':'HostField|35651876|2|17|29','cursorX':30,'cursorY':18,'length':'2','data':'00'},{'attributes':'HostField|2097444|1|17|32','cursorX':33,'cursorY':18,'length':'1','data':'+'},{'attributes':'HostField|52429092|3|18|23','cursorX':24,'cursorY':19,'length':'3','data':'
		// 60'},{'attributes':'HostField|35651876|2|18|29','cursorX':30,'cursorY':19,'length':'2','data':'00'},{'attributes':'HostField|2097444|1|18|32','cursorX':33,'cursorY':19,'length':'1','data':'+'},{'attributes':'HostField|2097444|1|19|23','cursorX':24,'cursorY':20,'length':'1','data':'
		// '}],"
		// +
		// "'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'10','cursorX':'23','value':'33554432'}}";
		return call;

	}

	public String addInputWithSearch(GapFormField field) {

		if ((NumberUtils.isNumber(field.getValue().trim()))) {
			String length = field.getLength();
			int convertedVal = Integer.parseInt(field.getValue().trim());
			// String formattedValue = String.format("%0"+length+"d",
			// convertedVal);
			String formattedValue = String.format("%1$" + length + "s", convertedVal).replace(' ', '0');
			return "{'attributes':'HostField|292|10|5|52','cursorX':" + (Integer.parseInt(field.getCursorX()) + 1)
					+ ",'cursorY':" + field.getCursorY() + ",'length':'1','data':'" + formattedValue + "'}";
		} else {
			String length = field.getLength();
			// int convertedVal =Integer.parseInt(field.getValue().trim());
			// String formattedValue = String.format("%1$"+length+ "s",
			// field.getValue().trim());
			String formattedValue = String.format("%1$-" + length + "s", field.getValue().trim()).replace(' ', ' ');

			return "{'attributes':'HostField|292|10|5|52','cursorX':" + (Integer.parseInt(field.getCursorX()) + 1)
					+ ",'cursorY':" + field.getCursorY() + ",'length':'1','data':'" + formattedValue + "'}";
		}

	}

	public String addInput(GapFormField field) {
		String length = field.getLength();
		String formattedValue = "";

		String value = field.getValue().trim();
		String tipoDato;
		if (value.equalsIgnoreCase("111111")) {
			test = true;
		}
		if (field.getTipoDato().equalsIgnoreCase(TipoData.NumericoSigno.getMessage())) {
			// formattedValue=String.format("%1$-" + length + "s",
			// field.getValue()).replace(' ', ' ');

			value = field.getValue().trim();

			formattedValue = String.format("%1$" + length + "s", value).replace(' ', ' ');
			tipoDato = "NumericoSigno";

			// formattedValue = String.format("%0"+length+ "d", value);

		} else {
			if (field.getType().equals(TipoField.InputWithSearch.getMessage())) {
				value = field.getValue();
				formattedValue = value;
			} else {
				value = field.getValue().trim();
				formattedValue = String.format("%1$-" + length + "s", field.getValue().trim()).replace(' ', ' ');
				//De esta manera le borro todos los caracteres raros como acentoss
				formattedValue=Normalizer.normalize(formattedValue, Normalizer.Form.NFD);
				formattedValue = formattedValue.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
				//Le saca todo lo que no tenga que ver con numeros y lestras
				formattedValue=formattedValue.replaceAll("[^a-zA-Z0-9]", " ");



			}
			tipoDato = "AlfaNumerico";
		}

		// formattedValue=String.format("%1$" + length + "s",
		// field.getValue()).replace(' ', ' ');
		// int convertedVal =Integer.parseInt(field.getValue().trim());
		// String formattedValue = String.format("%1$"+length+ "s",
		// field.getValue().trim());

		return "{'tipoDato':'" + tipoDato + "','attributes':'HostField|292|10|5|52','cursorX':"
				+ (Integer.parseInt(field.getCursorX()) + 1) + ",'cursorY':" + field.getCursorY()
				+ ",'length':'1','data':'" + formattedValue + "'}";
	}

	public String addMemo(GapFormField field) {
		String length = field.getLength();
		String formattedValue = "";
		String value = field.getValue().trim();
		int id = field.getId();
		String tipoDato = "";

		if (id == 0) {
			MemoForm memo = new MemoForm();
			memo.setTexto(value);
			id = memoManager.saveOrUpdate(memo);
		} else {
			// hago el insert con value, despues recupero el id
			MemoForm memo = memoManager.getById(id);
			if (memo == null) {
				id = 0;
			} else if (memo != null && memo.getTexto() != null && !memo.getTexto().equals(value)) {
				memo.setTexto(value);
				memoManager.saveOrUpdate(memo);
			} else if (memo != null && memo.getTexto() == null) {
				memo.setId(id);
				memo.setTexto(value);
				memoManager.saveManual(memo);
			}
		}

		formattedValue = String.format("%1$" + length + "s", id).replace(' ', ' ');
		tipoDato = "NumericoSigno";

		return "{'tipoDato':'" + tipoDato + "','attributes':'HostField|292|10|5|52','cursorX':"
				+ (Integer.parseInt(field.getCursorX()) + 1) + ",'cursorY':" + field.getCursorY()
				+ ",'length':'1','data':'" + formattedValue + "'}";
	}

	public String addDocumento(GapFormField field) {
		String length = field.getLength();
		String formattedValue = "";
		String value = field.getValue().trim();
		int id = field.getId();
		String descripcion = field.getDescripcion();

		// //hago el insert con value, despues recupero el id
		DocumentoForm documento = documentoManager.getById(id);

		if (documento != null && documento.getId() != 0) {
			documento.setNombre(value);
			documento.setDescripcion(descripcion);
			documentoManager.saveOrUpdate(documento);
		} else if(documento == null || documento.getId() == 0) {
			//cuando se elimina el documento puede quedar en el sistema el id asociado, 
			//si no enconto documento le fuerzo el id = 0 para evitar eso
			id = 0;
		}


		formattedValue = String.format("%1$" + length + "s", id).replace(' ', ' ');
		//formattedValue = String.format("%1$" + length + "s", id).replace(' ', '0');
		//formattedValue = " " + String.valueOf(id) + " ";

		String tipoDato = "NumericoSigno";

		return "{'tipoDato':'" + tipoDato + "','attributes':'HostField|292|10|5|52','cursorX':"
				+ (Integer.parseInt(field.getCursorX()) + 1) + ",'cursorY':" + field.getCursorY()
				+ ",'length':'1','data':'" + formattedValue + "'}";
	}

	public String addPorcentaje(GapFormField field, List<GapFormField> list, int i) {
		String lenght = field.getLength();
		String value = field.getValue().trim();
		String formattedValue;
		String fields = "";
		BigInteger convertedVal;

		if (value.equalsIgnoreCase("")) {
			//asi se asigna 0
			convertedVal = BigInteger.valueOf(0);;
		} else {
			//convertedVal = Integer.parseInt(field.getValue().trim());
			//Se hace asi porque pueden ser numeros grandes
			convertedVal = new BigInteger(field.getValue().trim());

		}
		
		/// Inserto el primer campo
		formattedValue = String.format("%0" + lenght + "d", convertedVal);
		fields += "{'attributes':'HostField|292|10|5|52','cursorX':" + (Integer.parseInt(list.get(i).getCursorX()) + 1)
				+ ",'cursorY':" + list.get(i).getCursorY() + ",'length':'1','data':'" + formattedValue + "'},";

		// Inserto el segundo campo
		field = list.get(i + 1);
		value = field.getValue().trim();
		lenght = field.getLength();

		if (value.equalsIgnoreCase("")) {
			convertedVal = BigInteger.valueOf(0);
		} else {
			//convertedVal = Integer.parseInt(field.getValue().trim());
			convertedVal = new BigInteger(field.getValue().trim());

		}
		// No me sirve usar convertedValue,porque al hacer esa conversion si
		// mando un 01,lo convierte a 1
		formattedValue = String.format("%-" + lenght + "s", field.getValue().trim()).replace(' ', '0');
		fields += "{'attributes':'HostField|292|10|5|52','cursorX':" + (Integer.parseInt(field.getCursorX()) + 1)
				+ ",'cursorY':" + field.getCursorY() + ",'length':'1','data':'" + formattedValue + "'},";

		// Inserto el tercer valor (-+)

		field = list.get(i + 2);
		fields += "{'attributes':'HostField|292|10|5|52','cursorX':" + (Integer.parseInt(field.getCursorX()) + 1)
				+ ",'cursorY':" + field.getCursorY() + ",'length':'1','data':'" + field.getValue() + "'}";
		i = i + 2;

		return fields;
	}

	public String addFecha(GapFormField field, List<GapFormField> list, int i) {
		String lenght = field.getLength();
		String value = "  ";
		if (field.getValue() != null && !field.getValue().equalsIgnoreCase(" ")) {
			value = field.getValue().trim();
		}
		String fields = "";

		/// Inserto el primer campo
		fields += "{'attributes':'HostField|292|10|5|52','cursorX':" + (Integer.parseInt(list.get(i).getCursorX()) + 1)
				+ ",'cursorY':" + list.get(i).getCursorY() + ",'length':'1','data':'" + value + "'},";

		// Inserto el segundo campo
		field = list.get(i + 1);
		if (field.getValue() != null && !field.getValue().equalsIgnoreCase(" ")) {
			value = field.getValue().trim();
		} else {
			value = "  ";
		}
		lenght = field.getLength();

		fields += "{'attributes':'HostField|292|10|5|52','cursorX':" + (Integer.parseInt(field.getCursorX()) + 1)
				+ ",'cursorY':" + field.getCursorY() + ",'length':'1','data':'" + value + "'},";

		// Inserto el tercer valor (-+)

		field = list.get(i + 2);
		if (field.getValue() != null && !field.getValue().equalsIgnoreCase(" ")) {
			value = field.getValue().trim();
		} else {
			value = "  ";
		}
		fields += "{'attributes':'HostField|292|10|5|52','cursorX':" + (Integer.parseInt(field.getCursorX()) + 1)
				+ ",'cursorY':" + field.getCursorY() + ",'length':'1','data':'" + value + "'}";
		i = i + 2;

		return fields;
	}

	public String getTestSaveFormOmitir(String sessionId, List<GapFormField> list) {
		// 24 19 porcentaje 24 20 X
		// 'cursorX':24,'cursorY':17,'length':'1','data':'999' dias
		// 24 12 Segund apantalla
		// 24 17 3 pantalla X
		// String
		// call="{'fields':[{'attributes':'HostField|119537956|3|16|23','cursorX':24,'cursorY':11,'length':'1','data':'02'}],"
		// +
		// "'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'10','cursorX':'23','value':'33554432'}}";
		// String
		// call="{'fields':[{'attributes':'HostField|119537956|3|10|23','cursorX':24,'cursorY':11,'length':'3','data':'
		// 1
		// '},{'attributes':'HostField|119537956|2|11|23','cursorX':24,'cursorY':12,'length':'2','data':'1
		// '},{'attributes':'HostField|119537956|5|12|23','cursorX':24,'cursorY':13,'length':'5','data':'
		// 305
		// '},{'attributes':'HostField|119537956|5|13|23','cursorX':24,'cursorY':14,'length':'5','data':'
		// '},{'attributes':'HostField|119537956|2|14|23','cursorX':24,'cursorY':15,'length':'2','data':'
		// '},{'attributes':'HostField|119537956|2|15|23','cursorX':24,'cursorY':16,'length':'2','data':'
		// '},{'attributes':'HostField|119537956|3|16|23','cursorX':24,'cursorY':17,'length':'3','data':'
		// '},{'attributes':'HostField|52429092|3|17|23','cursorX':24,'cursorY':18,'length':'3','data':'
		// '},{'attributes':'HostField|35651876|2|17|29','cursorX':30,'cursorY':18,'length':'2','data':'00'},{'attributes':'HostField|2097444|1|17|32','cursorX':33,'cursorY':18,'length':'1','data':'+'},{'attributes':'HostField|52429092|3|18|23','cursorX':24,'cursorY':19,'length':'3','data':'
		// 60'},{'attributes':'HostField|35651876|2|18|29','cursorX':30,'cursorY':19,'length':'2','data':'00'},{'attributes':'HostField|2097444|1|18|32','cursorX':33,'cursorY':19,'length':'1','data':'+'},{'attributes':'HostField|2097444|1|19|23','cursorX':24,'cursorY':20,'length':'1','data':'
		// '}],"
		// +
		// "'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'10','cursorX':'23','value':'33554432'}}";
		// return call;

		// System.out.println(" ");
		// boolean tieneFecha = false;

		String fields = "";
		for (int i = 0, size = list.size(); i < size; i++) {
			// Salvo la primera vez que entra,le agrega la coma,para separar los
			// campos

			GapFormField field = list.get(i);
			// Si no es un campo que contenga posicion,faltearlo (Paginador
			// viene veces a)
			// if (field.getText() ==null || (!field.getText().startsWith("COD")
			// )){
			if ((field.getText() != null) && !field.getType().toUpperCase().startsWith("FECHA")) {
				if (field.getCursorX() != null) {
					if (field.getType().equals(TipoField.InputWithSearch.getMessage())
							|| field.getType().equals(TipoField.Input.getMessage())) {
						if (!fields.equalsIgnoreCase("")) {
							fields += ",";
						}
						if (field.getTipoDato().equalsIgnoreCase(TipoField.Memo.getMessage())) {
							fields += addMemo(field);
						} else if (field.getTipoDato().equalsIgnoreCase(TipoField.Documento.getMessage())) {
							fields += addDocumento(field);
						} else {
							fields += addInput(field);
						}
					} else if (field.getType().equals(TipoField.Porcentaje.getMessage())) {
						if (!fields.equalsIgnoreCase("")) {
							fields += ",";
						}
						fields += addPorcentaje(field, list, i);

					}
				}
			} else if (field.getText() != null && field.getType().toUpperCase().equalsIgnoreCase("FECHA")) {
				// tieneFecha=true;
				// if (!fields.equalsIgnoreCase("")){
				// fields+=",";
				// }
				// fields+="{'tipoDato':'Fecha','attributes':'HostField|292|10|5|52','cursorX':'4','cursorY':'4','length':'1','data':'0'}";
				//
				// i=i+3;
				fields += addFecha(field, list, i);
			}

			// }

		}
		String call = "{'fields':[" + fields + "],'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'16384'}}";
		// call
		// ="{'fields':[{'attributes':'HostField|292|10|5|52','cursorX':24,'cursorY':12,'length':'1','data':'3'}],'sessionId':'session00002','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";
		// call="{'fields':[{'attributes':'HostField|119537956|3|16|23','cursorX':24,'cursorY':17,'length':'1','data':'03'}],"
		// +
		// "'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'10','cursorX':'23','value':'33554432'}}";

		// call="{'fields':[{'tipoDato':'NumericoSigno','attributes':'HostField|292|10|5|52','cursorX':24,'cursorY':17,'length':'3','data':'99'}],'sessionId':'session00002','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";

		// if (test==true){
		// call="{'fields':[{'tipoDato':'NumericoSigno','attributes':'HostField|292|10|5|52','cursorX':24,'cursorY':12,'length':'1','data':'
		// 111111'}],'sessionId':'session00002','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";

		// call="{'fields':[{'tipoDato':'NumericoSigno','attributes':'HostField|292|10|5|52','cursorX':24,'cursorY':18,'length':'1','data':'
		// 5'}],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";
		// }else{
		// call="{'fields':[],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";

		// }
		return call;
	}

	public String getTestSaveForm(String sessionId, List<GapFormField> list) {
		// 24 19 porcentaje 24 20 X
		// 'cursorX':24,'cursorY':17,'length':'1','data':'999' dias
		// 24 12 Segund apantalla
		// 24 17 3 pantalla X
		// String
		// call="{'fields':[{'attributes':'HostField|119537956|3|16|23','cursorX':24,'cursorY':11,'length':'1','data':'02'}],"
		// +
		// "'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'10','cursorX':'23','value':'33554432'}}";
		// String
		// call="{'fields':[{'attributes':'HostField|119537956|3|10|23','cursorX':24,'cursorY':11,'length':'3','data':'
		// 1
		// '},{'attributes':'HostField|119537956|2|11|23','cursorX':24,'cursorY':12,'length':'2','data':'1
		// '},{'attributes':'HostField|119537956|5|12|23','cursorX':24,'cursorY':13,'length':'5','data':'
		// 305
		// '},{'attributes':'HostField|119537956|5|13|23','cursorX':24,'cursorY':14,'length':'5','data':'
		// '},{'attributes':'HostField|119537956|2|14|23','cursorX':24,'cursorY':15,'length':'2','data':'
		// '},{'attributes':'HostField|119537956|2|15|23','cursorX':24,'cursorY':16,'length':'2','data':'
		// '},{'attributes':'HostField|119537956|3|16|23','cursorX':24,'cursorY':17,'length':'3','data':'
		// '},{'attributes':'HostField|52429092|3|17|23','cursorX':24,'cursorY':18,'length':'3','data':'
		// '},{'attributes':'HostField|35651876|2|17|29','cursorX':30,'cursorY':18,'length':'2','data':'00'},{'attributes':'HostField|2097444|1|17|32','cursorX':33,'cursorY':18,'length':'1','data':'+'},{'attributes':'HostField|52429092|3|18|23','cursorX':24,'cursorY':19,'length':'3','data':'
		// 60'},{'attributes':'HostField|35651876|2|18|29','cursorX':30,'cursorY':19,'length':'2','data':'00'},{'attributes':'HostField|2097444|1|18|32','cursorX':33,'cursorY':19,'length':'1','data':'+'},{'attributes':'HostField|2097444|1|19|23','cursorX':24,'cursorY':20,'length':'1','data':'
		// '}],"
		// +
		// "'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'10','cursorX':'23','value':'33554432'}}";
		// return call;

		// System.out.println(" ");
		// boolean tieneFecha = false;

		String fields = "";
		for (int i = 0, size = list.size(); i < size; i++) {
			// Salvo la primera vez que entra,le agrega la coma,para separar los
			// campos

			GapFormField field = list.get(i);
			// Si no es un campo que contenga posicion,faltearlo (Paginador
			// viene veces a)
			// if (field.getText() ==null || (!field.getText().startsWith("COD")
			// )){
			if ((field.getText() != null) && !field.getType().toUpperCase().startsWith("FECHA")) {
				if (field.getCursorX() != null) {
					if (field.getType().equals(TipoField.InputWithSearch.getMessage())
							|| field.getType().equals(TipoField.Input.getMessage())) {
						if (!fields.equalsIgnoreCase("")) {
							fields += ",";
						}
						if (field.getTipoDato().equalsIgnoreCase(TipoField.Memo.getMessage())) {
							fields += addMemo(field);
						} else if (field.getTipoDato().equalsIgnoreCase(TipoField.Documento.getMessage())) {
							fields += addDocumento(field);
						} else {
							fields += addInput(field);
						}
					} else if (field.getType().equals(TipoField.Porcentaje.getMessage())) {
						if (!fields.equalsIgnoreCase("")) {
							fields += ",";
						}
						fields += addPorcentaje(field, list, i);

					}
				}
			} else if (field.getText() != null && field.getType().toUpperCase().equalsIgnoreCase("FECHA")) {
				// tieneFecha=true;
				// if (!fields.equalsIgnoreCase("")){
				// fields+=",";
				// }
				// fields+="{'tipoDato':'Fecha','attributes':'HostField|292|10|5|52','cursorX':'4','cursorY':'4','length':'1','data':'0'}";
				//
				// i=i+3;
				fields += addFecha(field, list, i);
			}

			// }

		}
		String call = "{'fields':[" + fields + "],'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";
		// call
		// ="{'fields':[{'attributes':'HostField|292|10|5|52','cursorX':24,'cursorY':12,'length':'1','data':'3'}],'sessionId':'session00002','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";
		// call="{'fields':[{'attributes':'HostField|119537956|3|16|23','cursorX':24,'cursorY':17,'length':'1','data':'03'}],"
		// +
		// "'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'10','cursorX':'23','value':'33554432'}}";

		// call="{'fields':[{'tipoDato':'NumericoSigno','attributes':'HostField|292|10|5|52','cursorX':24,'cursorY':17,'length':'3','data':'99'}],'sessionId':'session00002','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";

		// if (test==true){
		// call="{'fields':[{'tipoDato':'NumericoSigno','attributes':'HostField|292|10|5|52','cursorX':24,'cursorY':12,'length':'1','data':'
		// 111111'}],'sessionId':'session00002','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";

		// call="{'fields':[{'tipoDato':'NumericoSigno','attributes':'HostField|292|10|5|52','cursorX':24,'cursorY':18,'length':'1','data':'
		// 5'}],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";
		// }else{
		// call="{'fields':[],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";

		// }
		return call;
	}

	public String getDeleteMultiple(String sessionId, List<RowSelected> list) {

		String fields = "";
		for (int i = 0, size = list.size(); i < size; i++) {
			// Salvo la primera vez que entra,le agrega la coma,para separar los
			// campos
			if (!fields.equalsIgnoreCase("")) {
				fields += ",";
			}
			fields += "{'attributes':'HostField|292|10|5|52','cursorX':" + list.get(i).getCursorX() + ",'cursorY':"
					+ list.get(i).getCursorY() + ",'length':'1','data':'4'}";
		}
		String delete = "{'fields':[" + fields + "],'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";
		return delete;
	}

	public MemoManager getMemoManager() {
		return memoManager;
	}

	public void setMemoManager(MemoManager memoManager) {
		this.memoManager = memoManager;
	}

	public String getTestSaveFormHistoria(String sessionId, List<GapFormField> list) {
		// 24 19 porcentaje 24 20 X
		// 'cursorX':24,'cursorY':17,'length':'1','data':'999' dias
		// 24 12 Segund apantalla
		// 24 17 3 pantalla X
		// String
		// call="{'fields':[{'attributes':'HostField|119537956|3|16|23','cursorX':24,'cursorY':11,'length':'1','data':'02'}],"
		// +
		// "'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'10','cursorX':'23','value':'33554432'}}";
		// String
		// call="{'fields':[{'attributes':'HostField|119537956|3|10|23','cursorX':24,'cursorY':11,'length':'3','data':'
		// 1
		// '},{'attributes':'HostField|119537956|2|11|23','cursorX':24,'cursorY':12,'length':'2','data':'1
		// '},{'attributes':'HostField|119537956|5|12|23','cursorX':24,'cursorY':13,'length':'5','data':'
		// 305
		// '},{'attributes':'HostField|119537956|5|13|23','cursorX':24,'cursorY':14,'length':'5','data':'
		// '},{'attributes':'HostField|119537956|2|14|23','cursorX':24,'cursorY':15,'length':'2','data':'
		// '},{'attributes':'HostField|119537956|2|15|23','cursorX':24,'cursorY':16,'length':'2','data':'
		// '},{'attributes':'HostField|119537956|3|16|23','cursorX':24,'cursorY':17,'length':'3','data':'
		// '},{'attributes':'HostField|52429092|3|17|23','cursorX':24,'cursorY':18,'length':'3','data':'
		// '},{'attributes':'HostField|35651876|2|17|29','cursorX':30,'cursorY':18,'length':'2','data':'00'},{'attributes':'HostField|2097444|1|17|32','cursorX':33,'cursorY':18,'length':'1','data':'+'},{'attributes':'HostField|52429092|3|18|23','cursorX':24,'cursorY':19,'length':'3','data':'
		// 60'},{'attributes':'HostField|35651876|2|18|29','cursorX':30,'cursorY':19,'length':'2','data':'00'},{'attributes':'HostField|2097444|1|18|32','cursorX':33,'cursorY':19,'length':'1','data':'+'},{'attributes':'HostField|2097444|1|19|23','cursorX':24,'cursorY':20,'length':'1','data':'
		// '}],"
		// +
		// "'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'10','cursorX':'23','value':'33554432'}}";
		// return call;

		// System.out.println(" ");
		// boolean tieneFecha = false;

		String fields = "";
		for (int i = 0, size = list.size(); i < size; i++) {
			// Salvo la primera vez que entra,le agrega la coma,para separar los
			// campos

			GapFormField field = list.get(i);
			// Si no es un campo que contenga posicion,faltearlo (Paginador
			// viene veces a)
			// if (field.getText() ==null || (!field.getText().startsWith("COD")
			// )){
			if ((field.getText() != null) && !field.getType().toUpperCase().startsWith("FECHA")) {
				if (field.getCursorX() != null) {
					if (field.getType().equals(TipoField.InputWithSearch.getMessage())
							|| field.getType().equals(TipoField.Input.getMessage())) {
						if (!fields.equalsIgnoreCase("")) {
							fields += ",";
						}
						if (field.getTipoDato().equalsIgnoreCase(TipoField.Memo.getMessage())) {
							fields += addMemo(field);
						} else if (field.getTipoDato().equalsIgnoreCase(TipoField.Documento.getMessage())) {
							fields += addDocumento(field);
						} else {
							fields += addInput(field);
						}
					} else if (field.getType().equals(TipoField.Porcentaje.getMessage())) {
						if (!fields.equalsIgnoreCase("")) {
							fields += ",";
						}
						fields += addPorcentaje(field, list, i);

					}
				}
			} else if (field.getText() != null && field.getType().toUpperCase().equalsIgnoreCase("FECHA")) {
				// tieneFecha=true;
				// if (!fields.equalsIgnoreCase("")){
				// fields+=",";
				// }
				// fields+="{'tipoDato':'Fecha','attributes':'HostField|292|10|5|52','cursorX':'4','cursorY':'4','length':'1','data':'0'}";
				//
				// i=i+3;
				fields += addFecha(field, list, i);
			}

			// }

		}
		String call = "{'fields':[" + fields + "],'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'128'}}";
		// call
		// ="{'fields':[{'attributes':'HostField|292|10|5|52','cursorX':24,'cursorY':12,'length':'1','data':'3'}],'sessionId':'session00002','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";
		// call="{'fields':[{'attributes':'HostField|119537956|3|16|23','cursorX':24,'cursorY':17,'length':'1','data':'03'}],"
		// +
		// "'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'10','cursorX':'23','value':'33554432'}}";

		// call="{'fields':[{'tipoDato':'NumericoSigno','attributes':'HostField|292|10|5|52','cursorX':24,'cursorY':17,'length':'3','data':'99'}],'sessionId':'session00002','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";

		// if (test==true){
		// call="{'fields':[{'tipoDato':'NumericoSigno','attributes':'HostField|292|10|5|52','cursorX':24,'cursorY':12,'length':'1','data':'
		// 111111'}],'sessionId':'session00002','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";

		// call="{'fields':[{'tipoDato':'NumericoSigno','attributes':'HostField|292|10|5|52','cursorX':24,'cursorY':18,'length':'1','data':'
		// 5'}],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";
		// }else{
		// call="{'fields':[],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";

		// }
		return call;
	}

	public String getVisualizar(String sessionId, RowSelected row) {
		// TODO Auto-generated method stub
		String novedadSinFirmar = "{'fields':[{'attributes':'HostField|52429092|1|6|2','cursorX':" + row.getCursorX()
				+ ",'cursorY':" + row.getCursorY() + ",'length':'1','data':'5'}],'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'5','cursorX':'2','value':'33554432'}}";
		return novedadSinFirmar;
	}

	public String getEnter(String sessionId) {
		String enter = "{'fields':[],'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'4','cursorX':'2','value':'33554432'}}";
		return enter;
	}

	public String getF12(String sessionId) {
		String f12 = "{'fields':[],'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'4','cursorX':'2','value':'2048'}}";
		return f12;
	}


	public String doSearchWithFields(String sessionId, RowSelectedWithFields row) {
		String sectorField = "";

		for (int i = 0, size = row.getFields().size(); i < size; i++) {
			GapFormField field = row.getFields().get(i);
			sectorField += "{'tipoDato':'Alfanumerico','attributes':'HostField|292|10|5|52','cursorX':"
					+ Integer.parseInt(field.getCursorX()) + ",'cursorY':" + field.getCursorY()
					+ ",'length':'1','data':'" + field.getValue() + "'}";
		}

		String call = "{'fields':[" + sectorField + "],'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";

		return call;
	}

}
