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

@Service("liquidacionesInterpreteForCommunicate")
public class LiquidacionesInterpreteForCommunicate {

	public String getLiquidacionesListado(String sessionId) {
		String call = "{'fields':[{'attributes':'HostField|292|73|22|6','cursorX':7,'cursorY':23,'length':'73',"
				+ "'data':'CALL CLMN3300'}],'sessionId':'" + sessionId + "',"
				+ "'i36Session':'','aidKey':{'cursorY':'22','cursorX':'6','value':'33554432'}}";
		return call;
	}

//	public String getLiquidacionSeleccionadaEdicion(String sessionId, RowSelected row) {
//		String call = "{'fields':[{'attributes':'HostField|52429092|6|4|73','cursorX':" + row.getCursorX()
//				+ ",'cursorY':" + row.getCursorY() + ",'length':'30','data':'2'}]," + "'sessionId':'" + sessionId
//				+ "','i36Session':'','aidKey':{'cursorY':'0','cursorX':'0','value':'33554432'}}";
//		return call;
//	}
	
	public String getLiquidacionSeleccionadaEdicion(String sessionId, String codLiquidacion) {
		String call = "{'fields':[{'attributes':'HostField|292|73|22|6','cursorX':7,'cursorY':23,'length':'73',"
				+ "'data':'CALL HAB200CL PARM('" + codLiquidacion + "')'}],'sessionId':'" + sessionId + "',"
				+ "'i36Session':'','aidKey':{'cursorY':'22','cursorX':'6','value':'33554432'}}";
		return call;
	}

	public String getLiquidacionInfoAdicional(String sessionId, RowSelected row) {
		String call = "{'fields':[{'attributes':'HostField|52429092|6|4|73','cursorX':" + row.getCursorX()
				+ ",'cursorY':" + row.getCursorY() + ",'length':'30','data':'8'}]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'0','cursorX':'0','value':'33554432'}}";
		return call;
	}

	public String getLiquidacionSeleccionadaVisualizar(String sessionId, RowSelected row) {
		String call = "{'fields':[{'attributes':'HostField|52429092|6|4|73','cursorX':" + row.getCursorX()
				+ ",'cursorY':" + row.getCursorY() + ",'length':'30','data':'5'}]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'0','cursorX':'0','value':'33554432'}}";
		return call;
	}

	public String getSave(String sessionId, List<LiquidacionFormField> fields) {
		String sectorField = "";
		for (int i = 0, size = fields.size(); i < size; i++) {
			LiquidacionFormField field = fields.get(i);
			if (!sectorField.isEmpty()) {
				sectorField += ",";
			}
			sectorField += "{'tipoDato':'Alfanumerico','attributes':'HostField|292|10|5|52','cursorX':"
					+ (Integer.parseInt(field.getCursorX()) + 1) + ",'cursorY':" + field.getCursorY()
					+ ",'length':'1','data':'" + field.getText() + "'}";
		}
		String call = "{'fields':[" + sectorField + "],'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";

		// call="{'fields':[{'tipoDato':'Alfanumerico','attributes':'HostField|292|10|5|52','cursorX':36,'cursorY':8,'length':'1','data':'Q'}],'sessionId':'session00002','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";
		return call;
	}
	
	public String getSaveValorizar(String sessionId, List<LiquidacionFormField> fields) {
		String sectorField = "";
		for (int i = 0, size = fields.size(); i < size; i++) {
			LiquidacionFormField field = fields.get(i);
			if (!sectorField.isEmpty()) {
				sectorField += ",";
			}
			sectorField += "{'tipoDato':'Alfanumerico','attributes':'HostField|292|10|5|52','cursorX':"
					+ (Integer.parseInt(field.getCursorX()) + 1) + ",'cursorY':" + field.getCursorY()
					+ ",'length':'1','data':'" + field.getText() + "'}";
		}
		String call = "{'fields':[" + sectorField + "],'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'1'}}";

		// call="{'fields':[{'tipoDato':'Alfanumerico','attributes':'HostField|292|10|5|52','cursorX':36,'cursorY':8,'length':'1','data':'Q'}],'sessionId':'session00002','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";
		return call;
	}

	public String getPrincipalLookUp(String sessionId, RowSelected row) {

		String call = "{'fields':[]," + "'sessionId':'" + sessionId + "','i36Session':'','aidKey':{'cursorY':"
				+ row.getCursorY() + ",'cursorX':" + row.getCursorX() + ",'value':'8'}}";
		return call;
	}
	public String getValorizarLookUp(String sessionId, RowSelected row) {

		String call = "{'fields':[]," + "'sessionId':'" + sessionId + "','i36Session':'','aidKey':{'cursorY':"
				+ row.getCursorY() + ",'cursorX':" + row.getCursorX() + ",'value':'8'}}";
		return call;
	}
	
	public String getPrincipalLookupSeleccion(String sessionId, Search search) {
		String call = "{'fields':[{'attributes':'HostField|52429092|6|4|73','cursorX':" + search.getCursorX()
				+ ",'cursorY':" + search.getCursorY() + ",'length':'30','data':'" + search.getValue() + "' }]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'0','cursorX':'0','value':'33554432'}}";
		return call;
	}
	
	public String getPrincipalLookupSeleccionConsulta(String sessionId, RowSelected row) {
		String call = "{'fields':[{'attributes':'HostField|52429092|6|4|73','cursorX':" + row.getCursorX()
				+ ",'cursorY':" + row.getCursorY() + ",'length':'30','data':'1'}]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'0','cursorX':'0','value':'33554432'}}";
		return call;
	}
	
	
	//En este caso particular,no se manda un Enter en la seleccion
	public String getAltaLookupSeleccion(String sessionId, RowSelected row) {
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
	public String getLiquidacionSeleccionar(String sessionId, RowSelected row) {
		String call = "{'fields':[{'attributes':'HostField|52429092|6|4|73','cursorX':" + row.getCursorX()
				+ ",'cursorY':" + row.getCursorY() + ",'length':'30','data':'1'}]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'0','cursorX':'0','value':'33554432'}}";
		return call;
	}
	
	public String getLiquidacionesCierreListado(String sessionId) {
		String call = "{'fields':[{'attributes':'HostField|292|73|22|6','cursorX':7,'cursorY':23,'length':'73',"
				+ "'data':'CALL CLHAB003'}],'sessionId':'" + sessionId + "',"
				+ "'i36Session':'','aidKey':{'cursorY':'22','cursorX':'6','value':'33554432'}}";
		return call;
	}

	public String getLiquidacionesValorizar(String sessionId) {
		String call = "{'fields':[{'attributes':'HostField|292|73|22|6','cursorX':7,'cursorY':23,'length':'73',"
				+ "'data':'CALL CLLIQ001'}],'sessionId':'" + sessionId + "',"
				+ "'i36Session':'','aidKey':{'cursorY':'22','cursorX':'6','value':'33554432'}}";
		return call;
	}
	public String getPrincipalConsultaLookUpNext(String sessionId) {
		String call = "{'fields':[]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'3','cursorX':'47','value':'268435456'}}";
		return call;
	}

	public String getPrincipalConsultaLookUpPrev(String sessionId) {
		String call = "{'fields':[]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'3','cursorX':'47','value':'134217728'}}";
		return call;
	}
}
