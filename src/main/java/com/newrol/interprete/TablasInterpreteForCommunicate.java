package com.newrol.interprete;

import java.util.List;

import org.apache.commons.lang.math.NumberUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.form.DocumentoForm;
import com.newrol.form.GapFormField;
import com.newrol.form.LiquidacionFormField;
import com.newrol.form.MemoForm;
import com.newrol.form.RowSelected;
import com.newrol.form.Search;
import com.newrol.form.TipoData;
import com.newrol.form.TipoField;
import com.newrol.manager.DocumentoManager;
import com.newrol.manager.MemoManager;

@Service("tablasInterpreteForCommunicate")
public class TablasInterpreteForCommunicate {

	public String getTablas(String sessionId) {
		String call = "";
		return call;
	}

	public String getSaveF10(String sessionId) {
		String call = "{'fields':[],'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'512'}}";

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

	public String getSaveEnter(String sessionId, List<LiquidacionFormField> fields) {
		String sectorField = "";
		for (int i = 0, size = fields.size(); i < size; i++) {
			LiquidacionFormField field = fields.get(i);
			if (!sectorField.isEmpty()) {
				sectorField += ",";
			}

			// if(field.getText().substring(0,1).equals("'")){
			// se agrega * para luego desde el conector identificar la comilla
			// simple
			String textModificado = field.getText().replace("'", "*'");
			field.setText(textModificado);
			// }

			sectorField += "{'tipoDato':'Alfanumerico','attributes':'HostField|292|10|5|52','cursorX':"
					+ field.getCursorX() + ",'cursorY':" + field.getCursorY() + ",'length':'1','data':'"
					+ field.getText() + "'}";
		}
		String call = "{'fields':[" + sectorField + "],'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";

		return call;
	}

	public String getTablaSuprimir(String sessionId, RowSelected row) {
		String call = "{'fields':[{'attributes':'HostField|52429092|6|4|73','cursorX':" + row.getCursorX()
				+ ",'cursorY':" + row.getCursorY() + ",'length':'30','data':'4'}]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'" + row.getCursorY() + "','cursorX':'" + row.getCursorX()
				+ "','value':'33554432'}}";
		return call;
	}

	public String getTablaVisualizar(String sessionId, RowSelected row) {
		String call = "{'fields':[{'attributes':'HostField|52429092|6|4|73','cursorX':" + row.getCursorX()
				+ ",'cursorY':" + row.getCursorY() + ",'length':'30','data':'5'}]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'" + row.getCursorY() + "','cursorX':'" + row.getCursorX()
				+ "','value':'33554432'}}";
		return call;
	}

	public String getTablaEditar(String sessionId, RowSelected row) {
		String call = "{'fields':[{'attributes':'HostField|52429092|6|4|73','cursorX':" + row.getCursorX()
				+ ",'cursorY':" + row.getCursorY() + ",'length':'30','data':'2'}]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'" + row.getCursorY() + "','cursorX':'" + row.getCursorX()
				+ "','value':'33554432'}}";
		return call;
	}

	public String getFormCambiarArgumento(String sessionId, RowSelected row) {
		String call = "{'fields':[{'attributes':'HostField|52429092|6|4|73','cursorX':" + row.getCursorX()
				+ ",'cursorY':" + row.getCursorY() + ",'length':'30','data':'2'}]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'" + row.getCursorY() + "','cursorX':'" + row.getCursorX()
				+ "','value':'33554432'}}";
		return call;
	}

	public String doNewArgumento(String sessionId, List<Search> newArgumento) {
		String fields = "";
		for (int i = 0, size = newArgumento.size(); i < size; i++) {
			// Salvo la primera vez que entra,le agrega la coma,para separar los
			// campos
			if (!fields.equalsIgnoreCase("")) {
				fields += ",";
			}
			fields += "{'attributes':'HostField|292|10|5|52','cursorX':" + newArgumento.get(i).getCursorX()
					+ ",'cursorY':" + newArgumento.get(i).getCursorY() + ",'length':'30','data':'"
					+ newArgumento.get(i).getValue().toUpperCase() + "'}";
		}
		String search = "{'fields':[" + fields + "],'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";
		return search;
	}

}