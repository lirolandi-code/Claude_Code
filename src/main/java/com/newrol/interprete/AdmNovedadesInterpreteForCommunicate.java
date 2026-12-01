package com.newrol.interprete;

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

@Service("admNovedadesInterpreteForCommunicate")
public class AdmNovedadesInterpreteForCommunicate {

	@Autowired
	private MemoManager memoManager;

	@Autowired
	private DocumentoManager documentoManager;

	public boolean test = false;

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

	public String getVisualizar(String sessionId, RowSelected row) {
		// TODO Auto-generated method stub
		String novedadSinFirmar = "{'fields':[{'attributes':'HostField|52429092|1|6|2','cursorX':" + row.getCursorX()
				+ ",'cursorY':" + row.getCursorY() + ",'length':'1','data':'5'}],'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'5','cursorX':'2','value':'33554432'}}";
		return novedadSinFirmar;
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

	public String getAdmNovedadesLookUp(String sessionId, RowSelectedWithFields row) {
		String sectorField = "";

		for (int i = 0, size = row.getFields().size(); i < size; i++) {
			GapFormField field = row.getFields().get(i);
			sectorField += "{'tipoDato':'Alfanumerico','attributes':'HostField|292|10|5|52','cursorX':"
					+ Integer.parseInt(field.getCursorX()) + ",'cursorY':" + field.getCursorY()
					+ ",'length':'1','data':'" + field.getValue() + "'}";
		}

		String call = "{'fields':[" + sectorField + "],'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':" + row.getCursorY() + ",'cursorX':" + row.getCursorX()
				+ ",'value':'8'}}";

		return call;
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

}

