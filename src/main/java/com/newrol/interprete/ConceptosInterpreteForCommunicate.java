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
import com.newrol.form.TipoData;
import com.newrol.form.TipoField;
import com.newrol.manager.DocumentoManager;
import com.newrol.manager.MemoManager;

@Service("conceptosInterpreteForCommunicate")
public class ConceptosInterpreteForCommunicate {

	public String getConceptos(String sessionId) {
		String call = "{'fields':[{'attributes':'HostField|292|73|22|6','cursorX':7,'cursorY':23,'length':'73',"
				+ "'data':'CALL CLCON001'}],'sessionId':'" + sessionId + "',"
				+ "'i36Session':'','aidKey':{'cursorY':'22','cursorX':'6','value':'33554432'}}";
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

	public String getConceptoCopiar(String sessionId, RowSelected row) {
		String call = "{'fields':[{'attributes':'HostField|52429092|6|4|73','cursorX':" + row.getCursorX()
				+ ",'cursorY':" + row.getCursorY() + ",'length':'30','data':'3'}]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'0','cursorX':'0','value':'33554432'}}";
		return call;
	}

	public String getConceptoEditar(String sessionId, RowSelected row) {
		String call = "{'fields':[{'attributes':'HostField|52429092|6|4|73','cursorX':" + row.getCursorX()
				+ ",'cursorY':" + row.getCursorY() + ",'length':'30','data':'2'}]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'0','cursorX':'0','value':'33554432'}}";
		return call;
	}

	public String getConceptosSuprimir(String sessionId, RowSelected row) {
		String call = "{'fields':[{'attributes':'HostField|52429092|6|4|73','cursorX':" + row.getCursorX()
				+ ",'cursorY':" + row.getCursorY() + ",'length':'30','data':'4'}]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'0','cursorX':'0','value':'33554432'}}";
		return call;
	}

	public String getSave(String sessionId, List<LiquidacionFormField> fields) {
		String sectorField = "";
		String actualLenght="";
				
		for (int i = 0, size = fields.size(); i < size; i++) {
			LiquidacionFormField field = fields.get(i);
			if (!sectorField.isEmpty()) {
				sectorField += ",";
			}
			//Esto es por si algunos aun mandan el lenght en nulo,ya que esta en el medio de un fix para eliminar los harcodeos en 1 del lenght
			//Si aun quedo algo por arreglar,al menos que le ponga el leght en 1 para que no pinche
			if (field.getLength()!=null){
				actualLenght=field.getLength();
			}else{
				actualLenght="1";
			}
			// if(field.getText().substring(0,1).equals("'")){
			// se agrega * para luego desde el conector identificar la comilla
			// simple
			String textModificado = field.getText().replace("'", "*'");
			field.setText(textModificado);
			// }

			sectorField += "{'tipoDato':'Alfanumerico','attributes':'HostField|292|10|5|52','cursorX':"
					+ (Integer.parseInt(field.getCursorX()) + 1) + ",'cursorY':" + field.getCursorY()
					+ ",'length':"+actualLenght+",'data':'" + field.getText() + "'}";
		}
		String call = "{'fields':[" + sectorField + "],'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";

		// call="{'fields':[{'tipoDato':'Alfanumerico','attributes':'HostField|292|10|5|52','cursorX':36,'cursorY':8,'length':'1','data':'Q'}],'sessionId':'session00002','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";
		return call;
	}

	public String getSaveF4WithFields(String sessionId, List<LiquidacionFormField> fields, List<LiquidacionFormField> selected) {
		String sectorField = "";
		LiquidacionFormField fieldSelected = selected.get(0);
		String actualLenght="";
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
			//Esto es por si algunos aun mandan el lenght en nulo,ya que esta en el medio de un fix para eliminar los harcodeos en 1 del lenght
			//Si aun quedo algo por arreglar,al menos que le ponga el leght en 1 para que no pinche
			if (field.getLength()!=null){
				actualLenght=field.getLength();
			}else{
				actualLenght="1";
			}
			sectorField += "{'tipoDato':'Alfanumerico','attributes':'HostField|292|10|5|52','cursorX':"
					+ (Integer.parseInt(field.getCursorX()) + 1) + ",'cursorY':" + field.getCursorY()
					+ ",'length':"+actualLenght+",'data':'" + field.getText() + "'}";
		}
		String call = "{'fields':[" + sectorField + "],'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':" + fieldSelected.getCursorY() + ",'cursorX':" + (Integer.parseInt(fieldSelected.getCursorX()) + 1) + ",'value':'8'}}";

		// call="{'fields':[{'tipoDato':'Alfanumerico','attributes':'HostField|292|10|5|52','cursorX':36,'cursorY':8,'length':'1','data':'Q'}],'sessionId':'session00002','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";
		return call;
	}

	public String getSaveF1(String sessionId, List<LiquidacionFormField> fields) {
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
					+ (Integer.parseInt(field.getCursorX()) + 1) + ",'cursorY':" + field.getCursorY()
					+ ",'length':"+field.getLength()+",'data':'" + field.getText() + "'}";
		}
		String call = "{'fields':[" + sectorField + "],'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'1'}}";

		return call;
	}
	public String getValidar(String sessionId, List<LiquidacionFormField> fields) {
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
					+ (Integer.parseInt(field.getCursorX()) + 1) + ",'cursorY':" + field.getCursorY()
					+ ",'length':"+field.getLength()+",'data':'" + field.getText() + "'}";
		}
		String call = "{'fields':[" + sectorField + "],'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";

		return call;
	}
	public String getSaveF10(String sessionId, List<LiquidacionFormField> fields) {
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
				+ "','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'512'}}";

		// call="{'fields':[{'tipoDato':'Alfanumerico','attributes':'HostField|292|10|5|52','cursorX':36,'cursorY':8,'length':'1','data':'Q'}],'sessionId':'session00002','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";
		return call;
	}

	public String getSaveF4(String sessionId, List<LiquidacionFormField> fields) {
		LiquidacionFormField field = fields.get(0);
		String call = "{'fields':[]," + "'sessionId':'" + sessionId + "','i36Session':'','aidKey':{'cursorY':"
				+ field.getCursorY() + ",'cursorX':" + (Integer.parseInt(field.getCursorX()) + 1) + ",'value':'8'}}";
		return call;

	}

	public String getSaveTipoOperador(String sessionId, String opcion) {
		String call = "{'fields':[{'attributes':'HostField|52429092|6|4|73','cursorX':'16','cursorY':'20','length':'30','data':"
				+ opcion + "}]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'20','cursorX':'16','value':'33554432'}}";
		return call;
	}

	public String getSaveGrupoValores(String sessionId, String grupo) {
		String call = "{'fields':[{'attributes':'HostField|52429092|6|4|73','cursorX':'65','cursorY':'3','length':'30','data':"
				+ grupo + "}]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'3','cursorX':'65','value':'33554432'}}";
		return call;
	}

	public String getSaveOperadorGrupoValores(String sessionId, String opcion) {
		String call = "{'fields':[{'attributes':'HostField|52429092|6|4|73','cursorX':'21','cursorY':'21','length':'30','data':"
				+ opcion + "}]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'21','cursorX':'21','value':'33554432'}}";
		return call;
	}

	public String getSaveOpcionTransferir(String sessionId, List<LiquidacionFormField> fields) {
		LiquidacionFormField field = fields.get(0);
		String call = "{'fields':[{'attributes':'HostField|52429092|6|4|73','cursorX':" + field.getCursorX()
				+ ",'cursorY':" + field.getCursorY() + ",'length':'30','data':'1'}]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'0','cursorX':'0','value':'33554432'}}";
		return call;
	}

	public String getPrincipalLookUp(String sessionId, RowSelected row) {
		String call = "{'fields':[]," + "'sessionId':'" + sessionId + "','i36Session':'','aidKey':{'cursorY':"
				+ row.getCursorY() + ",'cursorX':" + row.getCursorX() + ",'value':'8'}}";
		return call;
	}

	public String getPrincipalLookupSeleccion(String sessionId, RowSelected row) {
		String call = "{'fields':[{'attributes':'HostField|52429092|6|4|73','cursorX':" + row.getCursorX()
				+ ",'cursorY':" + row.getCursorY() + ",'length':'30','data':'1'}]," + "'sessionId':'" + sessionId
				+ "','i36Session':'','aidKey':{'cursorY':'0','cursorX':'0','value':'33554432'}}";
		return call;
	}

	public String getSaveF21(String sessionId, List<LiquidacionFormField> selected, List<LiquidacionFormField> fields) {
		String sectorField = "";
		LiquidacionFormField fieldSelected = selected.get(0);
		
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
					+ (Integer.parseInt(field.getCursorX()) + 1) + ",'cursorY':" + field.getCursorY()
					+ ",'length':'1','data':'" + field.getText() + "'}";
		}
		
		String call = "{'fields':[" + sectorField + "]," + "'sessionId':'" + sessionId + "','i36Session':'','aidKey':{'cursorY':"
				+ fieldSelected.getCursorY() + ",'cursorX':" + (Integer.parseInt(fieldSelected.getCursorX()) + 1)
				+ ",'value':'1048576'}}";
		return call;
	}

}