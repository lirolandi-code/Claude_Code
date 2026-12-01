package com.newrol.interprete;

import java.util.List;

import org.springframework.stereotype.Service;

import com.newrol.form.GapFormField;
import com.newrol.form.LiquidacionFormField;
import com.newrol.form.RowSelected;
import com.newrol.form.RowSelectedWithFields;
import com.newrol.form.TipoField;

@Service("liquidacionesMovInterpreteForCommunicate")
public class LiquidacionesMovInterpreteForCommunicate {

	public String getLiquidacionSeleccionar(String sessionId, RowSelected row) {
		String call = "{'fields':[{'attributes':'HostField|52429092|6|4|73','cursorX':" + row.getCursorX()
				+ ",'cursorY':" + row.getCursorY() + ",'length':'30','data':'1'}]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'0','cursorX':'0','value':'33554432'}}";
		return call;
	}

	public String getConceptos(String sessionId, RowSelected row) {
		String call = "{'fields':[{'attributes':'HostField|52429092|6|4|73','cursorX':" + row.getCursorX()
				+ ",'cursorY':" + row.getCursorY() + ",'length':'30','data':'1'}]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'0','cursorX':'0','value':'33554432'}}";
		return call;
	}

	public String getEdicionConcepto(String sessionId, RowSelected row) {
		String call = "{'fields':[{'attributes':'HostField|52429092|6|4|73','cursorX':" + row.getCursorX()
				+ ",'cursorY':" + row.getCursorY() + ",'length':'30','data':'2'}]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'0','cursorX':'0','value':'33554432'}}";
		return call;
	}

	public String getCallDinamico(String sessionId, String callField) {
		String call = "{'fields':[{'attributes':'HostField|292|73|22|6','cursorX':7,'cursorY':23,'length':'73',"
				+ "'data':'" + callField + "'}],'sessionId':'" + sessionId + "',"
				+ "'i36Session':'','aidKey':{'cursorY':'22','cursorX':'6','value':'33554432'}}";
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

	public String getPrincipalLookUp(String sessionId, RowSelected row) {

		String call = "{'fields':[]," + "'sessionId':'" + sessionId + "','i36Session':'','aidKey':{'cursorY':"
				+ row.getCursorY() + ",'cursorX':" + row.getCursorX() + ",'value':'8'}}";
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

	public String getEditConceptoSave(String sessionId, List<GapFormField> fields) {
		String sectorField = "";
		for (int i = 0, size = fields.size(); i < size; i++) {
			GapFormField field = fields.get(i);
			if (!sectorField.isEmpty()) {
				sectorField += ",";
			}
			if (field.getType().equals(TipoField.Porcentaje.getMessage())) {
				sectorField += addPorcentaje(field, fields, i);
				i = i + 2;

			} else {
				sectorField += "{'tipoDato':'Alfanumerico','attributes':'HostField|292|10|5|52','cursorX':"
						+ (Integer.parseInt(field.getCursorX()) + 1) + ",'cursorY':" + field.getCursorY()
						+ ",'length':'1','data':'" + field.getValue() + "'}";
			}

		}
		String call = "{'fields':[" + sectorField + "],'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";

		// call="{'fields':[{'tipoDato':'Alfanumerico','attributes':'HostField|292|10|5|52','cursorX':36,'cursorY':8,'length':'1','data':'Q'}],'sessionId':'session00002','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";
		return call;
	}

	public String getConceptoSuprimir(String sessionId, RowSelected row) {
		String call = "{'fields':[{'attributes':'HostField|52429092|6|4|73','cursorX':" + row.getCursorX()
				+ ",'cursorY':" + row.getCursorY() + ",'length':'30','data':'4'}]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'0','cursorX':'0','value':'33554432'}}";
		return call;
	}

	public String getAltaLookup(String sessionId, RowSelectedWithFields row) {
		String sectorField = "";
		
		for (int i = 0, size = row.getFields().size(); i < size; i++) {
			GapFormField field = row.getFields().get(i);
			sectorField += "{'tipoDato':'Alfanumerico','attributes':'HostField|292|10|5|52','cursorX':"
					+ (Integer.parseInt(field.getCursorX()) + 1) + ",'cursorY':" + field.getCursorY()
					+ ",'length':'1','data':'" + field.getValue() + "'}";
		}
		
		String call = "{'fields':[" + sectorField + "],'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':" + row.getCursorY() +
				",'cursorX':" + row.getCursorX() + ",'value':'8'}}";

		
		return call;
	}

	public String getPaginateNext(String sessionId) {
		String call = "{'fields':[]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'3','cursorX':'47','value':'268435456'}}";
		return call;
	}

	public String getAltaConceptoSave(String sessionId, List<GapFormField> fields) {
		String sectorField = "";
		for (int i = 0, size = fields.size(); i < size; i++) {
			GapFormField field = fields.get(i);
			if (!sectorField.isEmpty()) {
				sectorField += ",";
			}
			if (field.getType().equals(TipoField.Porcentaje.getMessage())) {
				sectorField += addPorcentaje(field, fields, i);
				i = i + 2;

			} else {
				sectorField += "{'tipoDato':'Alfanumerico','attributes':'HostField|292|10|5|52','cursorX':"
						+ (Integer.parseInt(field.getCursorX()) + 1) + ",'cursorY':" + field.getCursorY()
						+ ",'length':'1','data':'" + field.getValue() + "'}";
			}

		}
		String call = "{'fields':[" + sectorField + "],'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";

		// call="{'fields':[{'tipoDato':'Alfanumerico','attributes':'HostField|292|10|5|52','cursorX':36,'cursorY':8,'length':'1','data':'Q'}],'sessionId':'session00002','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";
		return call;
	}

	public String addPorcentaje(GapFormField field, List<GapFormField> list, int i) {
		String lenght = field.getLength();
		String value = field.getValue().trim();
		String formattedValue;
		String fields = "";
		long convertedVal;

		if (value.equalsIgnoreCase("")) {
			convertedVal = 0;
		} else {
			convertedVal = Long.parseLong(field.getValue().trim());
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
			convertedVal = 0;
		} else {
			convertedVal = Integer.parseInt(field.getValue().trim());
		}
		formattedValue = String.format("%0" + lenght + "d", convertedVal);
		fields += "{'attributes':'HostField|292|10|5|52','cursorX':" + (Integer.parseInt(field.getCursorX()) + 1)
				+ ",'cursorY':" + field.getCursorY() + ",'length':'1','data':'" + formattedValue + "'},";

		// Inserto el tercer valor (-+)

		field = list.get(i + 2);
		fields += "{'attributes':'HostField|292|10|5|52','cursorX':" + (Integer.parseInt(field.getCursorX()) + 1)
				+ ",'cursorY':" + field.getCursorY() + ",'length':'1','data':'" + field.getValue() + "'}";

		return fields;
	}
}
