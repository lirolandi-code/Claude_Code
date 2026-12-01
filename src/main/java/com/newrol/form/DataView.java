package com.newrol.form;

import java.util.List;
import java.util.Map;

import org.codehaus.jackson.annotate.JsonIgnore;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

public class DataView {

	String error ;
	JSONObject response=new JSONObject();
	JSONObject datosUser=new JSONObject();
	JSONArray responseArray=new JSONArray();
	String responseString;
	Integer responseInteger;
	String typeResponse="";
	String sessionId="";
	JSONArray opcionesDisponibles=new JSONArray();

	List listaDatos;
	public String getError() {
		return error;
	}
	public void setError(String error) {
		this.error = error;
	}
	public void addResponseMap(Map<String, String> values){
		response.put("values", values);
		
	}
	public void addResponseWithKey(Map<String, String> values,String key){
		response.put(key, values);
		
	}
	public void addResponse(JSONObject values){
		response.put("values", values);
		
	}
	
	public Integer getResponseInteger() {
		return responseInteger;
	}
	public void setResponseInteger(Integer responseInteger) {
		this.responseInteger = responseInteger;
	}
	@JsonIgnore
	public JSONArray getList(){
		return (JSONArray) ((JSONObject) this.getResponse().get("values")).get("list");
	}
	@JsonIgnore
	public JSONArray setListValue(JSONArray list){
		return (JSONArray) ((JSONObject) this.getResponse().get("values")).put("list", list);
	}
	@JsonIgnore
	public boolean isListHasMore(){
		if ((boolean) ((JSONObject) this.getResponse().get("values")).get("next")==true){
			return true;
		}
		return false;
	}
	public String getTypeResponse() {
		return typeResponse;
	}
	public void setTypeResponse(String typeResponse) {
		this.typeResponse = typeResponse;
	}
	public JSONObject getResponse() {
		return response;
	}
	public void setResponse(JSONObject response) {
		this.response = response;
	}

	public String getResponseString() {
		return responseString;
	}
	public void setResponseString(String responseString) {
		this.responseString = responseString;
	}
	public void addValueToResponse(String key, Integer value) {
		//response.put(key, value);
		Map<String, String> values=(Map<String, String>) response.get("values");
		values.put(key, value.toString());
	}
	public void addResponse(List list) {
		response.put("menu", list);
	}
	public void addResponse(String key, List list) {
		response.put(key, list);
	}
	public void addResponse(String key, Integer value) {
		response.put(key, value);
	}
	public JSONArray getResponseArray() {
		return responseArray;
	}
	public void setResponseArray(JSONArray responseArray) {
		this.responseArray = responseArray;
	}
	public List getListaDatos() {
		return listaDatos;
	}
	public void setListaDatos(List listaDatos) {
		this.listaDatos = listaDatos;
	}
	public JSONObject getDatosUser() {
		return datosUser;
	}
	public void setDatosUser(JSONObject datosUser) {
		this.datosUser = datosUser;
	}
	public JSONArray getOpcionesDisponibles() {
		return opcionesDisponibles;
	}
	public void setOpcionesDisponibles(JSONArray opcionesDisponibles) {
		this.opcionesDisponibles = opcionesDisponibles;
	}
	public String getSessionId() {
		return sessionId;
	}
	public void setSessionId(String sessionId) {
		this.sessionId = sessionId;
	}
	@Override
	public String toString() {
		try{
		return "DataView [error=" + error + ", response=" + response + ", datosUser=" + datosUser + ", responseArray="
				+ responseArray + ", responseString=" + responseString + ", typeResponse=" + typeResponse
				+ ", sessionId=" + sessionId + ", opcionesDisponibles=" + opcionesDisponibles + ", listaDatos="
				+ listaDatos + "]";
		}catch (Exception e){
			return "ERROR " + e.getMessage();
	}
	}
	public String toStringOld() {
		// TODO Auto-generated method stub
		try{
			return "Error : " +getError() + " -" + "Response Array :" +getResponseString() + "Response :" +getResponse() + "List :" +getList() + "Datos User :" +getDatosUser()+ "Lista Datos :"+ getListaDatos()+ "Type :"+ getTypeResponse()  ;

		}catch (Exception e){
				return "ERROR " + e.getMessage();
		}
	}
}
