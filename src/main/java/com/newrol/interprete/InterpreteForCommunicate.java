package com.newrol.interprete;

import java.util.List;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

import com.newrol.form.Login;
import com.newrol.form.RowSelected;
import com.newrol.form.Search;

public class InterpreteForCommunicate {
	
	public String getLogin(String sessionId,Login credentials){
		String login="{'fields':[{'attributes':'HostField|292|10|5|52','cursorX':53,'cursorY':6,'length':'10','data':'"+credentials.getUser()+"'},{'attributes':'HostField|295|10|6|52','cursorX':53,'cursorY':7,'length':'10','data':'"+credentials.getPass()+"'},{'attributes':'HostField|2097444|10|9|52','cursorX':53,'cursorY':10,'length':'10','data':'          '}],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";
		return login;
	}
	
	public String getEnter(String sessionId){ 
		String enter="{'fields':[],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";
		return enter;
	}
	public String doEnvioDataMenu(String sessionId,String data){ 
		String envioData="{'fields':[{'attributes':'HostField|292|73|22|6','cursorX':7,'cursorY':23,'length':'73',"
				+ "'data':'"+data+"'}],'sessionId':'"+sessionId+"',"
						+ "'i36Session':'','aidKey':{'cursorY':'22','cursorX':'6','value':'33554432'}}";
		return envioData;
	}
	
	public String getF23(String sessionId){ 
		String enter="{'fields':[],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'4194304'}}";
		return enter;
	}
	public String getLookup(String sessionId,RowSelected row){
		String enter="{'fields':[],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':"+row.getCursorY()+",'cursorX':"+row.getCursorX()+",'value':'8'}}";
		return enter;
	}
	
	public String getF4(String sessionId){
		String f4="{'fields':[],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'0','cursorX':'0','value':'8'}}";
		return f4;
	}
	public String getSearch(String sessionId,List<Search> searchList){
		String fields = "";
		for (int i = 0, size = searchList.size(); i < size; i++){
		//Salvo la primera vez que entra,le agrega la coma,para separar los campos
		if (!fields.equalsIgnoreCase("")){
			fields+=",";
		}
		fields+="{'attributes':'HostField|292|10|5|52','cursorX':"+searchList.get(i).getCursorX()+",'cursorY':"+searchList.get(i).getCursorY()+",'length':'30','data':'"+searchList.get(i).getValue().toUpperCase()+"'}";
		}
		String search="{'fields':["+fields+"],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";
		return search;
	}
	public String getSalir(String sessionId){
		String salir="{'fields':[],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'2','cursorX':'47','value':'4'}}";
		return salir;
	}
	public String getBack(String sessionId){
		String salir="{'fields':[],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'3','cursorX':'13','value':'2048'}}";
		return salir;
	}
	public String getF15(String sessionId){
		String salir="{'fields':[],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'3','cursorX':'13','value':'16384'}}";
		return salir;
	}
	public String getF10(String sessionId){
		String f10="{'fields':[],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'3','cursorX':'13','value':'512'}}";
		return f10;
	}
	public String getF1(String sessionId){
		String f1="{'fields':[],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'3','cursorX':'13','value':'1'}}";
		return f1;
	}
	public String getF2(String sessionId){
		String f2="{'fields':[],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'3','cursorX':'13','value':'2'}}";
		return f2;
	}
	public String getF5(String sessionId){
		String f5="{'fields':[],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'3','cursorX':'13','value':'16'}}";
		return f5;
	}
	public String getPageDown(String sessionId) {
		String salir="{'fields':[],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'5','cursorX':'2','value':'268435456'}}";
		return salir;
	}
	public String getPageUp(String sessionId) {
		String salir="{'fields':[],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'5','cursorX':'2','value':'134217728'}}";
		return salir;
	}
	
}
