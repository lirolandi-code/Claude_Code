package com.newrol.services;

import java.text.ParseException;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import com.newrol.form.*;
import com.newrol.manager.*;
import com.newrol.model.Conexion;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.newrol.dao.SeccionesNovedadDao;
import com.newrol.exceptions.ConnectorException;
import com.newrol.interprete.NovedadInterprete;
import com.newrol.model.SeccionesNovedad;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

@Service("serviceNovedades")
@EnableScheduling
public class ServiceNovedades extends ServicesBase {
	private NovedadInterprete interprete = new NovedadInterprete();

	@Autowired()
	@Qualifier("seccionesNovedadDao")
	private SeccionesNovedadDao seccionesNovedadDao;
	@Autowired()
	private PerfilMenuPortalManager perfillMenuPortalManager;
	@Autowired()
	private MenuPortalManager menuPortalManager;
	@Autowired()
	private UsuarioManager usuarioManager;
	@Autowired()
	private ConexionManager conexionManager;
	@Autowired
	private VariablesManager variablesManager;

	public DataView getPantallaPrincipal(Login credentials) {
		UsuarioForm usuario = null;
		DataView modelView = new DataView();
		String sessionId = "null";
		modelView.setResponseString(sessionId);

		//REQUIERE LOGIN INFINITE
		if (credentials.getInfinite().equals("S")) {
			String enterSafeError = "";
			String resultConectar = doConectar();
			sessionId = interprete.getInterpreteView().getSessionId(resultConectar);

			try {
				String login = doLogin(sessionId, credentials);
				String primerEnter=doEnter(sessionId);
				String enter = doEnter(sessionId);
				String tercerEnter=doEnter(sessionId);
				// A veces el sistema devuelve mensajes de error y hay que presionar
				// Enter nuevamente
				enterSafeError = doEnter(sessionId);

			} catch (ConnectorException ex) {
				return getError(ex.getMessage());
			}

			modelView = interprete.getInterpreteView().getConnectionStatus(enterSafeError);
			if (modelView.getTypeResponse()==TipoRespuestaEnum.Error.getMessage()) {
				return getError("El microservicio de haberes no está disponible, pruebe nuevamente. En caso de persistir, contacte a soporte.");
			}

			// Inserto el detalle de la session en la tabla de conexiones
			ConexionForm conexion = new ConexionForm();
			conexion.setIdSesionSV(sessionId);
			conexion.setFechaHoraUltimaActividad(new Date());
			conexionManager.save(conexion);
			modelView.addResponse("conexionId", conexionManager.getLastId());
		}

		//SOLO LOGIN BASE
		if(!credentials.getInfinite().equals("S")) {
			try {
				usuario = usuarioManager.getUserByAlias(credentials.getUser());

				//validar clave
				String urlValidatePass = variablesManager.getByCodigo("URL_API_VALIDA_PASSWORD").getValor();
				RestTemplate restTemplate = new RestTemplate();
				JSONObject payload = new JSONObject();
				payload.put("password", credentials.getPass());
				payload.put("hashed_password", usuario.getClaveEncriptada());
				JSONObject response = restTemplate.postForObject(urlValidatePass, payload, JSONObject.class);

				Boolean is_valid = (Boolean) response.get("is_valid");

				if (!is_valid) {
					return getError("Las credenciales ingresadas son incorrectas.");
				}

				//	if (!usuario.getClaveEncriptada().equals(credentials.getPass())) {
				//		return getError("Las credenciales ingresadas son incorrectas.");
				//	}

			} catch (Exception e) {
				System.out.println("*** Error en login base ***");
				return getError("Hubo un error al ejecutar el login.");
			}

			List listaPortales =perfillMenuPortalManager.getPortalesByPerfilId(usuario.getIdPerfil());
			modelView.setListaDatos(listaPortales);
			JSONObject usuarioDatos=new JSONObject();
			usuarioDatos.put("nombreCompleto", usuario.getNombre());
			usuarioDatos.put("legajo", usuario.getLegajo());
			usuarioDatos.put("id", usuario.getId());
			usuarioDatos.put("admin", usuario.getAdmin());
			usuarioDatos.put("esCoordinador",usuario.getEsCoordinador());
			modelView.setDatosUser(usuarioDatos);
		}

		return modelView;
	}

	public void logSesion(String sessionId, String conexionId) {
		ConexionForm conexion = new ConexionForm();
		conexion.setId(Integer.parseInt(conexionId));
		conexion.setIdSesionSV(sessionId);
		conexion.setFechaHoraUltimaActividad(new Date());
		conexionManager.save(conexion);
	}

	public DataView cleanSesionesInactivas(Integer conexionId) {
		DataView modelView = new DataView();
		Conexion currentConexion = conexionManager.getById(conexionId);

		int timeoutSession = Integer.parseInt(variablesManager.getByCodigo("TIEMPO_TIMEOUT_SESION").getValor()) * 1000;

		//cierro la sesion si esta inactiva por mas de timeoutSession (antes 15min (900000))
		if((new Date().getTime() - currentConexion.getFechaHoraUltimaActividad().getTime()) > timeoutSession) {
			modelView.addResponse("cerroSession", 1);
			exit(currentConexion.getIdSesionSV());
		}else {
			modelView.addResponse("cerroSession", 0);
		}

		return modelView;
	}

	public DataView getNovedadesSinFirmar(String sessionId, String currentScreen) {
		// TODO Auto-generated method stub

		DataView modelView = null;
		String screen = null;
		String call;
		DataView session=null;

		// Si es el primer ingreso,se ejecuta el CALL para acceder a la pantalla
		// de Novedades Sin Firma
		// Si no esta en esa pantalla y esta en Firma de Novedades,se simula un
		// F12 hasta llegar al menu general,y una vez ahi,se ejecuta el CALL
		// hacia Novedades Sin Firma
		// Si esta en la pantalla de Nueva novedad(Puede estar en alguna seccion
		// dentro de nueva novedad o ya haber terminado una seccion y
		// estar posicionado nuevamente en el listado sin que sepamos,por eso
		// primero se ejecuta un refresh para
		// consultar el estado actual),se va hacia atras y ya llegamos al
		// listado

		try {
			//if (currentScreen == null) {

				//Aca hago esto porque puede venir de un Gap,asi que me tengo que posicionar
				screen = doRefresh(sessionId);
				//if (!interprete.getInterpreteView().haveErrorFromConnector(screen)){
				while (interprete.getInterpreteView().isPantallaForCall(screen) == false) {
					if (!interprete.getInterpreteView().isKeyAllowed(screen)){
						screen = doBackF12(sessionId);

					}else{
						screen = doExit(sessionId);
					}
					session=isOkSession(screen);
					if (session!=null){
						return session;
					}
				}
				call = getCallNovedadesSinFirmar(sessionId);
				screen = doEnviar(call);
				//}
			//} 
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}
		modelView = interprete.getInterpreteView().getListado(screen);
		return modelView;
	}
	
	public DataView exit(String sessionId) {
		DataView respuesta=new DataView();
		String screen;
		try {
			 screen =doRefresh(sessionId);;

			if (!interprete.getInterpreteView().haveErrorFromConnector(screen)){
				while (interprete.getInterpreteView().isPantallaForCall(screen) == false) {
					if (!interprete.getInterpreteView().isKeyAllowed(screen)){
						screen = doBackF12(sessionId);

					}else{
						screen = doExit(sessionId);
					}
					
				}

			
			} 
			String callTestForm=interprete.getInterpreteCom().getExit(sessionId);
			screen = doEnviar(callTestForm);
			doLogout(sessionId);
			conexionManager.deleteBySessionId((sessionId));
			} catch (ConnectorException e) {
				// TODO Auto-generated catch block
				return getError(e.getMessage());
			}
			
		respuesta=interprete.getInterpreteView().getListado(screen);
		return respuesta;
	}
	
	
	
	public DataView getFirmaNovedades(String sessionId, String currentScreen) {
		// TODO Auto-generated method stub
		/*
		 * DataView modelView=null; String
		 * call=getCallFirmaNovedades(sessionId); String
		 * responseCall=doEnviar(call);
		 * modelView=interprete.getInterpreteView().getFirmaNovedades(
		 * responseCall);
		 * 
		 * return modelView;
		 */

		DataView modelView = null;
		String call = "";
		String screen = null;
		DataView session=null;

		// Si es el primer ingreso,se ejecuta el CALL para acceder a la pantalla
		// de Firma de Novedades
		// Si no esta en esa (Osea,el usuario esta en Nueva Novedad o Novedades
		// Sin Firma),se simula un F12 hasta estar en la pantalla de Menu
		// General
		// Y ejecutamos el Call
		try {
			//if (currentScreen == null) {
				//Aca hago esto porque puede venir de un Gap,asi que me tengo que posicionar
				screen = doRefresh(sessionId);
				if (!interprete.getInterpreteView().haveErrorFromConnector(screen)){
				while (interprete.getInterpreteView().isPantallaForCall(screen) == false) {
					if (!interprete.getInterpreteView().isKeyAllowed(screen)){
						screen = doBackF12(sessionId);

					}else{
						screen = doExit(sessionId);
					}
					session=isOkSession(screen);
					if (session!=null){
						return session;
					}
				}
				call = getCallFirmaNovedades(sessionId);
				screen = doEnviar(call);
				}
			//} 
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}
		modelView = interprete.getInterpreteView().getListado(screen);
		return modelView;

	}

	public String getCallFirmaNovedades(String sessionId) {

		return interprete.getInterpreteCom().getCallFirmaNovedades(sessionId);

	}

	public String getCallNovedadesSinFirmar(String sessionId) {

		return interprete.getInterpreteCom().getCallNovedades(sessionId);

	}

	public DataView getContinueWithEnter(String sessionId) {
		// TODO Auto-generated method stub
		// Ejecuto un enter
		DataView modelView = null;
		String enter = "";
		try {
			enter = doEnter(sessionId);
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}
		modelView = interprete.getInterpreteView().getNovedadesSinFirma(enter);

		return modelView;
	}

	public DataView getSearch(String sessionId, List<Search> search) {
		// TODO Auto-generated method stub
		// Ejecuto un enter
		DataView modelView = null;
		String result = "";
		try {
			result = doSearch(sessionId, search);
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}
		modelView = interprete.getInterpreteView().getListado(result);

		return modelView;
	}

	public DataView getLookup(String sessionId, RowSelected row) {
		// TODO Auto-generated method stub
		// Ejecuto un enter
		DataView modelView = null;
		JSONArray listTotalElements = new JSONArray();
		try {
			String result = doLookup(sessionId, row);
			modelView = interprete.getInterpreteView().getListadoLookup(result);
			listTotalElements.addAll(modelView.getList());
			// String resultExit=doBackF12(sessionId);
			int countMoreData = 1;
			while (modelView.isListHasMore()) {
				
				result = doMoreData(sessionId);
				modelView = interprete.getInterpreteView().getListadoLookup(result);
				listTotalElements.addAll(modelView.getList());
				// screen=doExit(sessionId);
				countMoreData++;
			}
			// for (int i = 0, size = countMoreData; i < size; i++){
			doBackF12(sessionId);
			// }
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}
		modelView.setListValue(listTotalElements);
		return modelView;
	}

	public DataView getContinueWithEnterFirmaNovedades(String sessionId) {
		// TODO Auto-generated method stub
		// Ejecuto un enter

		DataView modelView = null;
		String enter = "";
		try {
			enter = doEnter(sessionId);
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}
		modelView = interprete.getInterpreteView().getFirmaNovedades(enter);

		return modelView;
	}

	public DataView getReturnWithF12(String sessionId) {
		// TODO Auto-generated method stub
		DataView modelView = null;
		String exit = "";
		try {
			exit = doExit(sessionId);
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());
		}
		modelView = interprete.getInterpreteView().getFirmaNovedades(exit);

		return modelView;
	}
	public DataView doBackNuevaNovedad(String sessionId) {
		// TODO Auto-generated method stub
		DataView modelView = null;
		String back = "";
		try {
			back = doBackF12(sessionId);
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());
		}
		modelView = interprete.getInterpreteView().getDataSeleccionAgenteNovedad(back);

		return modelView;
	}
	public DataView getReturnWithF12Seccion(String sessionId,String seccionId) throws ParseException {
		// TODO Auto-generated method stub
		DataView modelView = null;
		String exit = "";
		try {
			exit = doBackF12(sessionId);
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());
		}
		if (Integer.parseInt(seccionId)==0){
			modelView = interprete.getInterpreteView().getDataSeleccionAgenteNovedad(exit);
			modelView.setTypeResponse(TipoRespuestaEnum.SeleccionNovedad.getMessage());

		}else{
			modelView = interprete.getInterpreteView().getDataSeccion(exit,seccionId);

		}

		return modelView;
	}
	public DataView getError(String ex){
		DataView modelView = new DataView();
		modelView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
		modelView.setError(ex);

		return modelView;
	}
	public DataView getDeleteNovedadSinFirmar(String sessionId, RowSelected row) {

		String delteNovedadSinFirmar = interprete.getInterpreteCom().getDeleteNovedadSinFirmar(sessionId, row);

		DataView modelView = null;
		try {
			String response = doEnviar(delteNovedadSinFirmar);
			modelView = getContinueWithEnter(sessionId);
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}
		return modelView;
	}

	public DataView getDeleteFirmaNovedad(String sessionId, RowSelected row) {

		String delteNovedadSinFirmar = interprete.getInterpreteCom().getDeleteFirmaNovedad(sessionId, row);
		DataView modelView = null;

		try {
			String response = doEnviar(delteNovedadSinFirmar);

			modelView = getContinueWithEnterFirmaNovedades(sessionId);
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}
		return modelView;
	}

	public DataView getDeleteMultiple(String sessionId, List<RowSelected> list) {

		String responseEnter = "";
		String delteNovedadSinFirmar = interprete.getInterpreteCom().getDeleteMultiple(sessionId, list);
		try {
			String response = doEnviar(delteNovedadSinFirmar);

			// Mando Enters por cada element que quiere borrar.Porque en el
			// sistema original,muestra cada elemento a borrar y pide
			// confirmacion
			// Ahora lo simulamos por aca
			for (int i = 0, size = list.size(); i < size; i++) {
				responseEnter = doEnter(sessionId);
			}
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}
		DataView modelView = interprete.getInterpreteView().getListado(responseEnter);
		return modelView;
	}

	public DataView getNovedadSinFirmar(String sessionId, RowSelected row) {
		String response = "";
		String novedadSinFirmar = interprete.getInterpreteCom().getNovedadSinFirmar(sessionId, row);
		try {
			response = doEnviar(novedadSinFirmar);
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}
		// Se obtiene respuesta y se interpreta
		DataView modelView = interprete.getInterpreteView().getNovedadSinFirmar(response);
		return modelView;
	}

	public DataView getFirmaNovedad(String sessionId, RowSelected row) {
		String response = "";
		String firmaNovedad = interprete.getInterpreteCom().getFirmaNovedad(sessionId, row);
		try {
			response = doEnviar(firmaNovedad);
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}
		// Se obtiene respuesta y se interpreta
		DataView modelView = interprete.getInterpreteView().getFirmaNovedad(response);
		return modelView;
	}

	public DataView getAgenteSeleccionado(String sessionId, RowSelected row) {
		// TODO Auto-generated method stub
		String agenteSeleccionado = interprete.getInterpreteCom().getAgenteSeleccionado(sessionId, row);
		String response = "";
		// Se obtiene respuesta y se itnerpreta
		try {
			response = doEnviar(agenteSeleccionado);
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}
		DataView modelView = interprete.getInterpreteView().getDataSeleccionAgenteNovedad(response);
		return modelView;
	}

	public DataView getFamiliarSeleccionado(String sessionId) {
		// TODO Auto-generated method stub
		// Mando un enter para analizar en que pantalla estoy
		DataView modelView = null;
		// String screen=doEnter(sessionId);
		// while
		// (interprete.getInterpreteView().isPantallaPrincipalNovedades(screen)==false){
		// screen=doExit(sessionId);
		// }
		// modelView=interprete.getInterpreteView().getNovedadesSinFirma(screen);

		return modelView;
	}

	/* Se dispara el proceso de Alta de Novedad */
	public DataView getAltaNovedad(String sessionId, String currentScreen) {
		// TODO Auto-generated method stub
		// String call=getCallNovedadesSinFirmar(sessionId);
		// String responseCall=doEnviar(call);
		String simularAltaNovedad = "";
		String responseSimularAltaNovedad = "";
		String call;
		String screen = null;
		DataView session=null;

		try {
			// Nos posicionamos dependiendo en que pantalla este,en la pantalla
			// de Novedades sin Firma,luego del posicionamiento,podemos
			// transmitir el F10(Alta Novedad)
			////if (currentScreen == null) {
				//call = getCallNovedadesSinFirmar(sessionId);
				//screen = doEnviar(call);
				//Aca hago esto porque puede venir de un Gap,asi que me tengo que posicionar
				screen = doRefresh(sessionId);
				if (!interprete.getInterpreteView().haveErrorFromConnector(screen)){
				while (interprete.getInterpreteView().isPantallaForCall(screen) == false) {
					if (!interprete.getInterpreteView().isKeyAllowed(screen)){
						screen = doBackF12(sessionId);

					}else{
						screen = doExit(sessionId);
					}
					session=isOkSession(screen);
					if (session!=null){
						return session;
					}
				}
				call = getCallNovedadesSinFirmar(sessionId);
				screen = doEnviar(call);
				}
			//}

			simularAltaNovedad = interprete.getInterpreteCom().getAltaNovedad(sessionId);
			responseSimularAltaNovedad = doEnviar(simularAltaNovedad);

			return getAgentes(responseSimularAltaNovedad);
			
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}


	}

	public DataView getAgentes(String dataToInterprete) {
		DataView modelView = interprete.getInterpreteView().getListado(dataToInterprete);
		return modelView;
	}

	public DataView getProximaSeccion(Seccion seccion, String sessionId) throws ParseException {
		String novedadSeccion = interprete.getInterpreteCom().getDataSeccion(seccion, sessionId);
		String response = "";
		// Se envia sendData
		try {
			response = doEnviar(novedadSeccion);
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}
		DataView modelView = interprete.getInterpreteView().getDataSeccion(response, seccion.getSeccionProxima());
		// Se obtiene respuesta y se itnerpreta
		// String fakeResponse="";
		// interprete.getInterpreteView().getDataSeccion(fakeResponse);
		// TODO Auto-generated method stub
		return modelView;
	}

	public DataView saveNovedad(Seccion seccion, String sessionId) throws ParseException {
		String response = "";
		String novedadSeccion = interprete.getInterpreteCom().getDataSeccionPrincipal(seccion, sessionId);
		try {
			response = doEnviar(novedadSeccion);
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}
		// Me fijo si hay Errores en la data que ingreso el usuario.Si no hay
		// errores,parseo la respuesta dependiendo la seccion
		DataView modelViewErrores = interprete.getInterpreteView().checkErrores(response);
		if (!(modelViewErrores).getTypeResponse().equalsIgnoreCase(TipoRespuestaEnum.Error.getMessage()) && !(modelViewErrores).getTypeResponse().equalsIgnoreCase(TipoRespuestaEnum.Sesion_Invalida.getMessage())) {
			List list = seccionesNovedadDao.getPasosNovedadByCodNovedad(seccion.getCodigoNovedad().trim());
			SeccionesNovedad seccionNovedad = (SeccionesNovedad) list.get(0);
			if(seccionNovedad.getIdSeccion() == 0 || seccionNovedad.getPaso() == 0) {
				DataView dataForView=new DataView();
				dataForView.setError("El tipo de Novedad seleccionado no esta configurado");
				dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
				try {
					String result = doBackF12(sessionId);
				} catch (ConnectorException ex){
					return getError(ex.getMessage());
				}
				
				return dataForView;
			}else {
				// DataView menu=interprete.getInterpreteView().getMenu(list);
				DataView modelViewSeccion = interprete.getInterpreteView().getDataSeccion(response,
						Integer.toString(seccionNovedad.getIdSeccion()));
				modelViewSeccion.addResponseWithKey(interprete.getInterpreteView().getHeaderData(response), "header");
				modelViewSeccion.addResponse("menu", list);
				return modelViewSeccion;
			}
			
		} else {
			return modelViewErrores;
		}

	}

	public DataView saveRangoHoras(Seccion seccion, String sessionId) throws ParseException {
		String novedadSeccion = interprete.getInterpreteCom().getDataSeccionPeriodoFull(seccion, sessionId);
		try {
			String response = doEnviar(novedadSeccion);

			DataView modelView = interprete.getInterpreteView().getDataGeneric(response);
			// En esta pantalla,hay que saltear la pantalla de Fechas,por eso
			// mismo,enviamos un enter.Si hay error,se envia el modelview que
			// contiene el error
			// Sino,se envia el Enter
			if (!(modelView).getTypeResponse().equalsIgnoreCase(TipoRespuestaEnum.Error.getMessage()) && !(modelView).getTypeResponse().equalsIgnoreCase(TipoRespuestaEnum.Error.getMessage())) {
				String enterResponse = doEnter(sessionId);
				DataView modelViewEnter = interprete.getInterpreteView().getDataSeccion(response,
						seccion.getSeccionProxima());
				return modelViewEnter;

			} else {
				return modelView;
			}
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}

	}

	public DataView savePeriodo(Seccion seccion, String sessionId) throws ParseException {
		String response = "";

		String novedadSeccion = interprete.getInterpreteCom().getDataSeccionPeriodo(seccion, sessionId);
		try {
			response = doEnviar(novedadSeccion);
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}

		DataView modelView = interprete.getInterpreteView().getDataSeccion(response, seccion.getSeccionProxima());

		return modelView;
	}

	public DataView saveLicencia(Seccion seccion, String sessionId) throws ParseException {
		String response = "";

		String novedadSeccion = interprete.getInterpreteCom().getDataSeccionLicencia(seccion, sessionId);
		try {
			response = doEnviar(novedadSeccion);
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}

		DataView modelView = interprete.getInterpreteView().getDataSeccion(response, seccion.getSeccionProxima());

		return modelView;
	}

	public DataView saveFamiliar(Seccion seccion, String sessionId) throws ParseException {
		String response = "";
		String novedadSeccion = interprete.getInterpreteCom().getDataSeccionFamiliar(seccion, sessionId);
		try {
			response = doEnviar(novedadSeccion);
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}

		DataView modelView = interprete.getInterpreteView().getDataSeccion(response, seccion.getSeccionProxima());

		return modelView;
	}

	public DataView savePeriodoJustificado(Seccion seccion, String sessionId) throws ParseException {
		String response = "";
		String novedadSeccion = interprete.getInterpreteCom().getDataSeccionPeriodoJustificado(seccion, sessionId);
		try {
			response = doEnviar(novedadSeccion);
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}

		DataView modelView = interprete.getInterpreteView().getDataSeccion(response, seccion.getSeccionProxima());

		return modelView;
	}

	public DataView savePeriodoJustificadoConLeyenda(Seccion seccion, String sessionId) throws ParseException {
		String response = "";
		try {
			String novedadSeccion = interprete.getInterpreteCom().getDataSeccionPeriodoJustificadoConLeyenda(seccion,
					sessionId);
			response = doEnviar(novedadSeccion);
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}

		DataView modelView = interprete.getInterpreteView().getDataSeccion(response, seccion.getSeccionProxima());

		return modelView;
	}

	public DataView saveDomicilio(Seccion seccion, String sessionId) throws ParseException {
		String response = "";

		String novedadSeccion = interprete.getInterpreteCom().getDataSeccionDomicilio(seccion, sessionId);
		try {
			enableEditor(sessionId);
			response = doEnviar(novedadSeccion);
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}

		DataView modelView = interprete.getInterpreteView().getDataSeccion(response, seccion.getSeccionProxima());

		return modelView;
	}

	public void enableEditor(String sessionId) {
		String enableEditor = interprete.getInterpreteCom().getEnableEditorFamiliar(sessionId);
		// Se obtiene respuesta y se itnerpreta
		try {
			String response = doEnviar(enableEditor);
		} catch (ConnectorException ex) {

		}
	}

	public DataView getNovedadesSinFirmarPaginate(String sessionId, String paginateType) {
		DataView modelView = null;
		String result = "";
		try {
			if (paginateType.equals(PaginateType.Next.getMessage())) {
				result = doMoreData(sessionId);
			} else {
				result = doBack(sessionId);
			}
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}
		modelView = interprete.getInterpreteView().getNovedadesSinFirma(result);
		return modelView;
	}

	public DataView getAgentesPaginate(String sessionId, String paginateType) {
		DataView modelView = null;
		String result = "";
		try {
			if (paginateType.equals(PaginateType.Next.getMessage())) {
				result = doMoreData(sessionId);
			} else {
				result = doBack(sessionId);
			}
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}
		modelView = interprete.getInterpreteView().getAgentes(result);
		return modelView;
	}
	public DataView isOkSession (String screen){
		DataView hasError=interprete.getInterpreteView().hasSesionError(screen);
		if (hasError!=null){
			return hasError;
		}
		return null;
	}
	public SeccionesNovedadDao getSeccionesNovedadDao() {
		return seccionesNovedadDao;
	}

	public void setSeccionesNovedadDao(SeccionesNovedadDao seccionesNovedadDao) {
		this.seccionesNovedadDao = seccionesNovedadDao;
	}

	public PerfilMenuPortalManager getPerfillMenuPortalManager() {
		return perfillMenuPortalManager;
	}

	public void setPerfillMenuPortalManager(PerfilMenuPortalManager perfillMenuPortalManager) {
		this.perfillMenuPortalManager = perfillMenuPortalManager;
	}

	public UsuarioManager getUsuarioManager() {
		return usuarioManager;
	}

	public void setUsuarioManager(UsuarioManager usuarioManager) {
		this.usuarioManager = usuarioManager;
	}

	public MenuPortalManager getMenuPortalManager() {
		return menuPortalManager;
	}

	public void setMenuPortalManager(MenuPortalManager menuPortalManager) {
		this.menuPortalManager = menuPortalManager;
	}

	public DataView doConfirmarYsalir(String sessionId) {
		DataView respuesta=new DataView();
		String screen;
		try {
			screen = doExit(sessionId); //F3

			if (interprete.getInterpreteView().isPantallaConfirmar(screen)){
				screen = doF1(sessionId);
			} 
			
			
		} catch (ConnectorException e) {
			// TODO Auto-generated catch block
			return getError(e.getMessage());
		}
			
		return respuesta;
	}

}
