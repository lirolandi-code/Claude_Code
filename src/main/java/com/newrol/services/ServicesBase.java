package com.newrol.services;

import java.util.List;

import org.springframework.web.client.RestTemplate;

import com.newrol.exceptions.ConnectorException;
import com.newrol.form.Login;
import com.newrol.form.RowSelected;
import com.newrol.form.Search;
import com.newrol.interprete.InterpreteForCommunicate;

public class ServicesBase implements AbstractService  {

	private InterpreteForCommunicate interpreteCom=new InterpreteForCommunicate();

	

	public String doEnviar(String data) throws ConnectorException{
		String dataToSend=data;
		RestTemplate restTemplate = new RestTemplate();

		String result = restTemplate.postForObject("http://localhost:8080/sv/enviar" ,dataToSend, String.class);
			if (result.toUpperCase().startsWith("Error")){
				throw new ConnectorException("Error");
			}
		
		return result;
	}
	public String doConectar(){
		RestTemplate restTemplate = new RestTemplate();
		String resultConectar=restTemplate.getForObject("http://localhost:8080/sv/conectar" , String.class);
		return resultConectar;
	}
	public String doLogin(String sessionId,Login credentials) throws ConnectorException{
		String login =interpreteCom.getLogin(sessionId,credentials);
		//Si quisiera mandar por URL
	    //String url="http://localhost:8080/sv/enviar?info=" +URLEncoder.encode(login);
		//String array = restTemplate.getForObject(url, String.class);	
		return doEnviar(login);
	} 
	public String doLogout(String sessionId) throws ConnectorException{
		
		RestTemplate restTemplate = new RestTemplate();

		String result = restTemplate.getForObject("http://localhost:8080/sv/cerrarSesion?sessionId="+sessionId , String.class);
			if (result.toUpperCase().startsWith("Error")){
				throw new ConnectorException("Error");
			}
		
		return result;
	} 
	public String doEnter (String sessionId) throws ConnectorException{
		String enter =interpreteCom.getEnter(sessionId);
		return doEnviar(enter);
	}
	public String doEnvioDataMenu (String sessionId,String data) throws ConnectorException{
		String envioData =interpreteCom.doEnvioDataMenu(sessionId,data);
		return doEnviar(envioData);
	}
	public String doF23 (String sessionId) throws ConnectorException{
		String enter =interpreteCom.getF23(sessionId);
		return doEnviar(enter);
	}
	public String doSearch(String sessionId,List<Search> search) throws ConnectorException{
		String enter =interpreteCom.getSearch(sessionId,search);
		return doEnviar(enter);
	}
	public String doLookup(String sessionId,RowSelected row) throws ConnectorException{
		String enter =interpreteCom.getLookup(sessionId,row); 
		return doEnviar(enter);
	}
	public String doF4(String sessionId) throws ConnectorException{
		String enter =interpreteCom.getF4(sessionId); 
		return doEnviar(enter);
	}
	public String doExit(String sessionId)throws ConnectorException{
		String exit =interpreteCom.getSalir(sessionId);
		return doEnviar(exit);
	}
	public String doBackF12(String sessionId) throws ConnectorException{
		String back =interpreteCom.getBack(sessionId);
		return doEnviar(back);
	}
	public String doF15(String sessionId) throws ConnectorException{
		String F15 =interpreteCom.getF15(sessionId);
		return doEnviar(F15);
	}
	public String doF10(String sessionId) throws ConnectorException{
		String back =interpreteCom.getF10(sessionId);
		return doEnviar(back);
	}
	public String doF1(String sessionId) throws ConnectorException{
		String back =interpreteCom.getF1(sessionId);
		return doEnviar(back);
	}
	public String doF2(String sessionId) throws ConnectorException{
		String back =interpreteCom.getF2(sessionId);
		return doEnviar(back);
	}
	public String doF5(String sessionId) throws ConnectorException{
		String F5 =interpreteCom.getF5(sessionId);
		return doEnviar(F5);
	}
	public String doRefresh(String sessionId) throws ConnectorException{
		RestTemplate restTemplate = new RestTemplate();
		String resultRefresh=restTemplate.getForObject("http://localhost:8080/sv/refrescar?sessionId="+sessionId , String.class);
		if (resultRefresh.toUpperCase().startsWith("Error")){
			throw new ConnectorException("Error");
		}
	
		return resultRefresh;
	}
	public String doBack(String sessionId) throws ConnectorException{
		String enter =interpreteCom.getPageUp(sessionId);
		return doEnviar(enter);
	}
	
	public String doMoreData(String sessionId)throws ConnectorException{
		String enter =interpreteCom.getPageDown(sessionId);
		return doEnviar(enter);
	}
	

}
