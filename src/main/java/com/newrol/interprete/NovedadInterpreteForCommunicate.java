package com.newrol.interprete;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import com.newrol.form.RowSelected;
import com.newrol.form.Seccion;
import com.newrol.form.TipoSeccionEnum;
import com.newrol.utils.DateUtil;

public class NovedadInterpreteForCommunicate extends InterpreteForCommunicate{

	
	public String getDataSeccion(Seccion dataSeccion,String sessionId) throws ParseException {
		// TODO Auto-generated method stub
		if (dataSeccion.getSeccionActual().equals(TipoSeccionEnum.Principal.getValue().toString())){
			return getDataSeccionPrincipal(dataSeccion,sessionId);
		}
		if (dataSeccion.getSeccionActual().equals(TipoSeccionEnum.Periodo.getValue().toString())){
			return getDataSeccionPeriodo(dataSeccion,sessionId);
		}
		if (dataSeccion.getSeccionActual().equals(TipoSeccionEnum.Licencia.getValue().toString())){
			return getDataSeccionLicencia(dataSeccion,sessionId);
		}
		if (dataSeccion.getSeccionActual().equals(TipoSeccionEnum.PeriodoJustificado.getValue().toString())){
			return getDataSeccionPeriodoJustificado(dataSeccion,sessionId);
		}
		if (dataSeccion.getSeccionActual().equals(TipoSeccionEnum.PeriodoFull.getValue().toString())){
			return getDataSeccionPeriodoFull(dataSeccion,sessionId);
		}
		if (dataSeccion.getSeccionActual().equals(TipoSeccionEnum.ConfirmacionDomicilio.getValue().toString())){
			return getDataSeccionDomicilio(dataSeccion,sessionId);
		}
		
		
		return null;
	}
	public String getDataSeccionPeriodoFull(Seccion dataSeccion, String sessionId) throws ParseException {
		String periodoFull="{'fields':[{'attributes':'HostField|52429092|2|19|19','cursorX':20,'cursorY':20,'length':'2','data':'"+DateUtil.getHora(dataSeccion.getHoraDesde())+"'},"
				+ "{'attributes':'HostField|52429092|2|19|24','cursorX':25,'cursorY':20,'length':'2','data':'"+DateUtil.getMinuto(dataSeccion.getHoraDesde())+"'},"
				+ "{'attributes':'HostField|52429092|2|20|19','cursorX':20,'cursorY':21,'length':'2','data':'"+DateUtil.getHora(dataSeccion.getHoraHasta())+"'},"
				+ "{'attributes':'HostField|52429092|2|20|24','cursorX':25,'cursorY':21,'length':'2','data':'"+DateUtil.getMinuto(dataSeccion.getHoraHasta())+"'}],"
				+ "'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'20','cursorX':'24','value':'33554432'}}";
		return periodoFull;
	}
	public String getDataSeccionDomicilio(Seccion seccion, String sessionId){
		String domicilio="{'fields':[{'attributes':'HostField|2097444|60|13|18','cursorX':19,'cursorY':14,'length':'60','data':'"+seccion.getCalle()+"'},"
				+ "{'attributes':'HostField|52822308|6|14|18','cursorX':19,'cursorY':15,'length':'6','data':'"+seccion.getNumero()+"'},"
				+ "{'attributes':'HostField|2097444|2|14|32','cursorX':33,'cursorY':15,'length':'2','data':'"+seccion.getPiso()+"'},"
				+ "{'attributes':'HostField|2097444|2|14|42','cursorX':43,'cursorY':15,'length':'2','data':'"+seccion.getDepto()+"'}"
				+ "{'attributes':'HostField|2097444|60|15|18','cursorX':19,'cursorY':16,'length':'60','data':'"+seccion.getEntreCalle()+"'},"
				+ "{'attributes':'HostField|2097444|60|16|18','cursorX':19,'cursorY':17,'length':'60','data':'"+seccion.getEntreCalleCruza()+"'},"
				+ "{'attributes':'HostField|2097444|24|17|18','cursorX':19,'cursorY':18,'length':'24','data':'"+seccion.getLocalidad()+"'},"
				+ "{'attributes':'HostField|2097444|25|18|18','cursorX':19,'cursorY':19,'length':'25','data':'"+seccion.getProvincia()+"'},"
				+ "{'attributes':'HostField|2097444|56|19|18','cursorX':19,'cursorY':20,'length':'56','data':'"+seccion.getObservacionDomicilio()+"'},"
				+ "{'attributes':'HostField|2097444|1|21|18','cursorX':19,'cursorY':22,'length':'1','data':'N'}],"
				+ "'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'13','cursorX':'18','value':'33554432'}}";
		return domicilio;
	}
    public String getDataSeccionLicencia(Seccion dataSeccion ,String sessionId){
    	String seccionLicencia="{'fields':[{'attributes':'HostField|52429092|1|11|3','cursorX':"+dataSeccion.getCursorX()+",'cursorY':"+dataSeccion.getCursorY()+",'length':'1','data':'1'}],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'11','cursorX':'3','value':'33554432'}}";
    	return seccionLicencia;
	}
    public String getDataSeccionFamiliar(Seccion dataSeccion ,String sessionId){
    	String seccionLicencia="{'fields':[{'attributes':'HostField|52429092|1|11|3','cursorX':"+dataSeccion.getCursorX()+",'cursorY':"+dataSeccion.getCursorY()+",'length':'1','data':'1'}],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'11','cursorX':'3','value':'33554432'}}";
    	return seccionLicencia;
	}
    public String getDataSeccionPeriodo(Seccion dataSeccion,String sessionId) throws ParseException{
    	String seccionPeriodo="{'fields':[{'attributes':'HostField|52429092|2|13|17','cursorX':18,'cursorY':14,'length':'2',"
    			+ "'data':'"+DateUtil.getDay(dataSeccion.getFechaDesde())+"'},{'attributes':'HostField|52429092|2|13|20','cursorX':21,"
    			+ "'cursorY':14,'length':'2','data':'"+DateUtil.getMonth(dataSeccion.getFechaDesde())+"'},"
    			+ "{'attributes':'HostField|52429092|4|13|23','cursorX':24,'cursorY':14,'length':'4',"
    			+ "'data':'"+DateUtil.getYear(dataSeccion.getFechaDesde())+"'},{'attributes':'HostField|52429092|2|14|17',"
    			+ "'cursorX':18,'cursorY':15,'length':'2','data':'"+DateUtil.getDay(dataSeccion.getFechaHasta())+"'},"
    			+ "{'attributes':'HostField|52429092|2|14|20','cursorX':21,'cursorY':15,'length':'2','data':'"+DateUtil.getMonth(dataSeccion.getFechaHasta())+"'},"
    			+ "{'attributes':'HostField|52429092|4|14|23','cursorX':24,'cursorY':15,'length':'4','data':'"+DateUtil.getYear(dataSeccion.getFechaHasta())+"'}],"
    			+ "'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'13','cursorX':'17','value':'33554432'}}";
    	//seccionPeriodo="{'fields':[{'attributes':'HostField|52429092|2|13|17','cursorX':18,'cursorY':14,'length':'2','data':'02'},{'attributes':'HostField|52429092|2|13|20','cursorX':21,'cursorY':14,'length':'2','data':'05'},{'attributes':'HostField|52429092|4|13|23','cursorX':24,'cursorY':14,'length':'4','data':'2017'},{'attributes':'HostField|52429092|2|14|17','cursorX':18,'cursorY':15,'length':'2','data':'02'},{'attributes':'HostField|52429092|2|14|20','cursorX':21,'cursorY':15,'length':'2','data':'04'},{'attributes':'HostField|52429092|4|14|23','cursorX':24,'cursorY':15,'length':'4','data':'2017'}],'sessionId':'session00002','i36Session':'','aidKey':{'cursorY':'15','cursorX':'27','value':'33554432'}}";
    	return seccionPeriodo; 
    			
    }
    public String getDataSeccionPeriodoJustificado(Seccion dataSeccion,String sessionId) throws ParseException{
    	
    	String seccionPeriodoJustificado="{'fields':[{'attributes':'HostField|52429092|2|16|17','cursorX':18,'cursorY':14,'length':'2','data':'"+DateUtil.getDay(dataSeccion.getFechaDesde())+"'},{'attributes':'HostField|52429092|2|16|20','cursorX':21,'cursorY':14,'length':'2','data':'"+DateUtil.getMonth(dataSeccion.getFechaDesde())+"'},{'attributes':'HostField|52429092|4|16|23',"
    			+ "'cursorX':24,'cursorY':14,'length':'4','data':'"+DateUtil.getYear(dataSeccion.getFechaDesde())+"'},"
    			+ "{'attributes':'HostField|52429092|2|17|17','cursorX':18,'cursorY':15,'length':'2',"
    			+ "'data':'"+DateUtil.getDay(dataSeccion.getFechaHasta())+"'},{'attributes':'HostField|52429092|2|17|20',"
    			+ "'cursorX':21,'cursorY':15,'length':'2','data':'"+DateUtil.getMonth(dataSeccion.getFechaHasta())+"'},"
    			+ "{'attributes':'HostField|52429092|4|17|23','cursorX':24,'cursorY':15,'length':'4',"
    			+ "'data':'"+DateUtil.getYear(dataSeccion.getFechaHasta())+"'},{'attributes':'HostField|292|1|20|17',"
    			+ "'cursorX':18,'cursorY':18,'length':'1','data':'"+dataSeccion.getJustificado()+"'}],'sessionId':'"+sessionId+"','i36Session':''"
    			+ ",'aidKey':{'cursorY':'13','cursorX':'17','value':'33554432'}}";
    	return seccionPeriodoJustificado;
    	
    }
public String getDataSeccionPeriodoJustificadoConLeyenda(Seccion dataSeccion,String sessionId) throws ParseException{
    	
    	String seccionPeriodoJustificadoConLeyenda="{'fields':[{'attributes':'HostField|52429092|2|16|17','cursorX':18,'cursorY':17,'length':'2','data':'"+DateUtil.getDay(dataSeccion.getFechaDesde())+"'},{'attributes':'HostField|52429092|2|16|20','cursorX':21,'cursorY':17,'length':'2','data':'"+DateUtil.getMonth(dataSeccion.getFechaDesde())+"'},{'attributes':'HostField|52429092|4|16|23',"
    			+ "'cursorX':24,'cursorY':17,'length':'4','data':'"+DateUtil.getYear(dataSeccion.getFechaDesde())+"'},"
    			+ "{'attributes':'HostField|52429092|2|17|17','cursorX':18,'cursorY':18,'length':'2',"
    			+ "'data':'"+DateUtil.getDay(dataSeccion.getFechaHasta())+"'},{'attributes':'HostField|52429092|2|17|20',"
    			+ "'cursorX':21,'cursorY':18,'length':'2','data':'"+DateUtil.getMonth(dataSeccion.getFechaHasta())+"'},"
    			+ "{'attributes':'HostField|52429092|4|17|23','cursorX':24,'cursorY':18,'length':'4',"
    			+ "'data':'"+DateUtil.getYear(dataSeccion.getFechaHasta())+"'},{'attributes':'HostField|292|1|20|17',"
    			+ "'cursorX':18,'cursorY':21,'length':'1','data':'"+dataSeccion.getJustificado()+"'}],'sessionId':'"+sessionId+"','i36Session':''"
    			+ ",'aidKey':{'cursorY':'13','cursorX':'17','value':'33554432'}}";
    	return seccionPeriodoJustificadoConLeyenda;
    	
    }
    public String getDataSeccionPrincipal(Seccion dataSeccion,String sessionId) throws ParseException{
    
    	String seccionPrincipal="{'fields':[{'attributes':'HostField|52429092|2|9|11','cursorX':12,'cursorY':10,'length':'2',"
    			+ "'data':'"+DateUtil.getDay(dataSeccion.getFecha())+"'},{'attributes':'HostField|52429092|2|9|14','cursorX':15,"
    		    + "'cursorY':10,'length':'2','data':'"+DateUtil.getMonth(dataSeccion.getFecha())+"'},"
    			+ "{'attributes':'HostField|52429092|4|9|17','cursorX':18,'cursorY':10,'length':'4',"
    			+ "'data':'"+DateUtil.getYear(dataSeccion.getFecha())+"'},{'attributes':'HostField|292|10|13|11',"
    			+ "'cursorX':12,'cursorY':14,'length':'10','data':'"+dataSeccion.getCodigoNovedad().trim()+"'},"
    			+ "{'attributes':'HostField|2097444|60|15|11','cursorX':12,'cursorY':16,'length':'60',"
    			+ "'data':'"+dataSeccion.getObservacion()+"'}],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'9','cursorX':'11','value':'33554432'}}";
    	return seccionPrincipal;
	}
	public String getAltaNovedad(String sessionId) {
		// TODO Auto-generated method stub
    	String altaNovedad="{'fields':[{'attributes':'HostField|52429092|1|5|2','cursorX':3,'cursorY':6,'length':'1','data':' '},"
    			+ "{'attributes':'HostField|52429092|1|6|2','cursorX':3,'cursorY':7,'length':'1','data':' '},{'attributes':'HostField|52429092|1|7|2',"
    			+ "'cursorX':3,'cursorY':8,'length':'1','data':' '}],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'5','cursorX':'2',"
    			+ "'value':'512'}}";
		return altaNovedad;
	}
	public String getAgenteSeleccionado(String sessionId,RowSelected row) {
		// TODO Auto-generated method stub
    	String novedadSinFirmar="{'fields':[{'attributes':'HostField|52429092|1|6|2','cursorX':"+row.getCursorX()+",'cursorY':"+row.getCursorY()+",'length':'1','data':'1'}],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'5','cursorX':'2','value':'33554432'}}";
		return novedadSinFirmar;
	}
	public String getNovedadSinFirmar(String sessionId,RowSelected row) {
		// TODO Auto-generated method stub
    	String novedadSinFirmar="{'fields':[{'attributes':'HostField|52429092|1|6|2','cursorX':"+row.getCursorX()+",'cursorY':"+row.getCursorY()+",'length':'1','data':'1'}],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'5','cursorX':'2','value':'33554432'}}";
		return novedadSinFirmar;
	}
	public String getFirmaNovedad(String sessionId,RowSelected row) {
		// TODO Auto-generated method stub
    	String novedadSinFirmar="{'fields':[{'attributes':'HostField|52429092|1|6|2','cursorX':"+row.getCursorX()+",'cursorY':"+row.getCursorY()+",'length':'1','data':'1'}],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'5','cursorX':'2','value':'33554432'}}";
		return novedadSinFirmar;
	}
	public String getDeleteNovedadSinFirmar(String sessionId,RowSelected row) {
		// TODO Auto-generated method stub
    	String novedadSinFirmar="{'fields':[{'attributes':'HostField|52429092|1|6|2','cursorX':"+row.getCursorX()+",'cursorY':"+row.getCursorY()+",'length':'1','data':'4'}],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'5','cursorX':'2','value':'33554432'}}";
		return novedadSinFirmar;
	}
	public String getDeleteFirmaNovedad(String sessionId,RowSelected row) {
		// TODO Auto-generated method stub
    	String novedadSinFirmar="{'fields':[{'attributes':'HostField|52429092|1|6|2','cursorX':"+row.getCursorX()+",'cursorY':"+row.getCursorY()+",'length':'1','data':'4'}],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'5','cursorX':'2','value':'33554432'}}";
		return novedadSinFirmar;
	}
	public String getDeleteMultiple(String sessionId,List <RowSelected> list){
		
		String fields = "";
		for (int i = 0, size = list.size(); i < size; i++){
		//Salvo la primera vez que entra,le agrega la coma,para separar los campos
		if (!fields.equalsIgnoreCase("")){
			fields+=",";
		}
		fields+="{'attributes':'HostField|292|10|5|52','cursorX':"+list.get(i).getCursorX()+",'cursorY':"+list.get(i).getCursorY()+",'length':'1','data':'4'}";
		}
		String delete="{'fields':["+fields+"],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'6','cursorX':'52','value':'33554432'}}";
		return delete;
	}
	public String getDataSeleccionAgenteNovedad(String sessionId) {
		String agenteSeleccionado="{'fields':[{'attributes':'HostField|2097444|30|2|47','cursorX':48,'cursorY':3,'length':'30',"
				+ "'data':'                              '},{'attributes':'HostField|52429092|1|5|2','cursorX':3,'cursorY':6,'length':'1',"
				+ "'data':'1'},{'attributes':'HostField|52429092|1|6|2','cursorX':3,'cursorY':7,'length':'1','data':' '},"
				+ "{'attributes':'HostField|52429092|1|7|2','cursorX':3,'cursorY':8,'length':'1','data':' '}],"
				+ "'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'6','cursorX':'2','value':'33554432'}}";
		return agenteSeleccionado;
	}
	 public String getCallNovedades(String sessionId){
			String callNovedades="{'fields':[{'attributes':'HostField|292|73|22|6','cursorX':7,'cursorY':23,'length':'73',"
					+ "'data':'CALL NOVE003CL                                                           '}],'sessionId':'"+sessionId+"',"
							+ "'i36Session':'','aidKey':{'cursorY':'22','cursorX':'6','value':'33554432'}}";
			return callNovedades;
	    }
	 public String getExit(String sessionId){
			String callExit="{'fields':[{'attributes':'HostField|292|73|22|6','cursorX':7,'cursorY':23,'length':'73',"
					+ "'data':'CALL SIGNOFFCL                                                           '}],'sessionId':'"+sessionId+"',"
							+ "'i36Session':'','aidKey':{'cursorY':'22','cursorX':'6','value':'33554432'}}";
			return callExit;
	    }
	 public String getCallFirmaNovedades(String sessionId){
			String callNovedades="{'fields':[{'attributes':'HostField|292|73|22|6','cursorX':7,'cursorY':23,'length':'73',"
					+ "'data':'CALL NOVE002CL                                                           '}],'sessionId':'"+sessionId+"',"
							+ "'i36Session':'','aidKey':{'cursorY':'22','cursorX':'6','value':'33554432'}}";
			return callNovedades;
	    }
	 public String getFamiliarSeleccionado(String sessionId){
		 String familiarSeleccionado="{'fields':[{'attributes':'HostField|52429092|1|11|3','cursorX':4,'cursorY':12,'length':'1','data':'1'}],"
		 		+ "'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'11','cursorX':'3','value':'33554432'}}";
		 return familiarSeleccionado;
	 }

	public String getEnableEditorFamiliar(String sessionId) {
		// TODO Auto-generated method stub
		String enableFamiliarEditor="{'fields':[{'attributes':'HostField|2097444|1|21|18','cursorX':19,'cursorY':22,'length':'1','data':'S'}],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'21','cursorX':'18','value':'33554432'}}";
		return enableFamiliarEditor;
	}
	public String getLicenciaSeleccionado(String sessionId) {
	  	String seccionLicencia="{'fields':[{'attributes':'HostField|52429092|1|11|3','cursorX':4,'cursorY':12,'length':'1','data':'1'}],'sessionId':'"+sessionId+"','i36Session':'','aidKey':{'cursorY':'11','cursorX':'3','value':'33554432'}}";
    	return seccionLicencia;
	}
	
}
