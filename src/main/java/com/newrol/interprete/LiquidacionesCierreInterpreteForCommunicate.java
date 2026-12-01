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

@Service("liquidacionesCierreInterpreteForCommunicate")
public class LiquidacionesCierreInterpreteForCommunicate {
	
	
	
	 /*public String getLiquidacionesCierreListado(String sessionId){
			String call="{'fields':[{'attributes':'HostField|292|73|22|6','cursorX':7,'cursorY':23,'length':'73',"
					+ "'data':'CALL CLHAB003'}],'sessionId':'"+sessionId+"',"
							+ "'i36Session':'','aidKey':{'cursorY':'22','cursorX':'6','value':'33554432'}}";
			return call;
	    }*/

	public String getLiquidacionesCierreDefinirListado(String sessionId, RowSelected row) {
		String call="{'fields':[{'attributes':'HostField|52429092|6|4|73','cursorX':"+row.getCursorX()+",'cursorY':"+row.getCursorY()+",'length':'30','data':'1'}],"
		 		+ "'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'0','cursorX':'0','value':'33554432'}}";
		 return call;
	}
	
	public String getLiquidacionesCierreSuprimirListado(String sessionId, RowSelected row) {
		String call="{'fields':[{'attributes':'HostField|52429092|6|4|73','cursorX':"+row.getCursorX()+",'cursorY':"+row.getCursorY()+",'length':'30','data':'4'}],"
		 		+ "'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'0','cursorX':'0','value':'33554432'}}";
		 return call;
	}

}