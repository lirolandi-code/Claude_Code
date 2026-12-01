package com.newrol.aspects;

import java.io.IOException;
import java.text.ParseException;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import com.newrol.controller.GeneralOperationsController;
import com.newrol.form.DataView;
import com.newrol.form.GapDinamico;
import com.newrol.form.GapFormField;
import com.newrol.form.Login;
import com.newrol.form.RowSelected;
import com.newrol.form.Search;
import com.newrol.form.Seccion;

@Aspect
public class LoggingAspect {
	
	//private static final Logger logger = Logger.getLogger(LoggingAspect.class);

	/*@Pointcut("within(@org.springframework.stereotype.Controller *)")
    public void controllerBean() {
        System.out.println("Ale advice..");

		
	}*/
	/*---------------------------------NovedadesController---------------------------------------------------*/
	@Around("within(@org.springframework.stereotype.Controller *) && args(field,sessionId)")
    public DataView typeCallDinamico(ProceedingJoinPoint joinpoint,GapDinamico field,String sessionId) {
		DataView returnvalue=null;
        try {
          	GeneralOperationsController controller =(GeneralOperationsController) joinpoint.getThis();
            System.out.println("Usuario ---" +controller.getHttpSession().getAttribute("user")+" Session :" +sessionId);
            System.out.println("Ejecutando.." + joinpoint.toString() +" Session :" +sessionId);
            System.out.println("Con parametros.." + field.getCall() +" Session :" +sessionId);


			returnvalue=(DataView) joinpoint.proceed();
            System.out.println("Devolviendo.." + returnvalue.toString() +" Session :" +sessionId);

		} catch (Throwable e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        return returnvalue;
	}

	@Around("within(@org.springframework.stereotype.Controller *) && args(request,credentials)")
    public DataView typeCredentials(ProceedingJoinPoint joinpoint,HttpServletRequest  request,Login credentials) {
		DataView returnvalue=null;
        try {
            System.out.println("Ejecutando.." + joinpoint.toString() );
            System.out.println("Con parametros.." + credentials.toString() );

			returnvalue=(DataView) joinpoint.proceed();
            System.out.println("Devolviendo.." + returnvalue.toString() );

		} catch (Throwable e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        return returnvalue;
	}
	
	@Around("within(@org.springframework.stereotype.Controller *) && args(request,sessionId) ")
    public Object typeRequestSessionId(ProceedingJoinPoint joinpoint,HttpServletRequest  request,String sessionId) {
		Object returnvalue=null;
        try {
          	GeneralOperationsController controller =(GeneralOperationsController) joinpoint.getThis();
            System.out.println("Usuario ---" +controller.getHttpSession().getAttribute("user") +" Session :" +sessionId);
            System.out.println("Ejecutando.." + joinpoint.toString() +" Session :" +sessionId);
            System.out.println("Con parametros.. Session ID" +  sessionId +" Session :" +sessionId);

			returnvalue= joinpoint.proceed();
            System.out.println("Devolviendo.." + returnvalue.toString() +" Session :" +sessionId);

		} catch (Throwable e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        return returnvalue;
	}
	
	@Around("within(@org.springframework.stereotype.Controller *) && args(row,sessionId)")
    public DataView typeRowSelected(ProceedingJoinPoint joinpoint,RowSelected row,String sessionId) {
		DataView returnvalue=null;
        try {
          	GeneralOperationsController controller =(GeneralOperationsController) joinpoint.getThis();
            System.out.println("Usuario ---" +controller.getHttpSession().getAttribute("user")+" Session :" +sessionId);
            System.out.println("Ejecutando.." + joinpoint.toString() +" Session :" +sessionId);
            System.out.println("Con parametros.. " +  row.toString() +" Session :" +sessionId);


			returnvalue=(DataView) joinpoint.proceed();
            System.out.println("Devolviendo.." + returnvalue.toString() +" Session :" +sessionId);

		} catch (Throwable e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        return returnvalue;
	}

	@Around("within(@org.springframework.stereotype.Controller *) && args(list,sessionId)")
    public DataView typeListRow(ProceedingJoinPoint joinpoint,List list,String sessionId) {
		DataView returnvalue=null;
        try {
        	GeneralOperationsController controller =(GeneralOperationsController) joinpoint.getThis();
            System.out.println("Usuario ---" +controller.getHttpSession().getAttribute("user")+" Session :" +sessionId);
            System.out.println("Ejecutando.." + joinpoint.toString() +" Session :" +sessionId);
            

            if (list!=null){
            	 for (Object row: list){
                     System.out.println("Con parametros.. " +  row.toString()+" Session :" +sessionId );

                 }
            }else{
            	System.out.println("Lista Row Vacia Session :" +sessionId);
            }
           


			returnvalue=(DataView) joinpoint.proceed();
            System.out.println("Devolviendo.." + returnvalue.toString() +" Session :" +sessionId);

		} catch (Throwable e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        return returnvalue;
	}

	@Around("within(@org.springframework.stereotype.Controller *) && args(sessionId)")
	public DataView typeSoloSession(
			ProceedingJoinPoint joinpoint,
			String sessionId) throws Throwable {

		GeneralOperationsController controller =
				(GeneralOperationsController) joinpoint.getThis();

		System.out.println("Usuario ---"
				+ controller.getHttpSession().getAttribute("user")
				+ " Session :" + sessionId);

		System.out.println("Ejecutando.."
				+ joinpoint.toString()
				+ " Session :" + sessionId);

		System.out.println("Con parametros.. Session"
				+ sessionId);

		DataView returnvalue = (DataView) joinpoint.proceed();

		System.out.println("Devolviendo.."
				+ returnvalue
				+ " Session :" + sessionId);

		return returnvalue;
	}/*
	@Around("within(@org.springframework.stereotype.Controller *) && args(search,sessionId)")
    public DataView typeListSearch(ProceedingJoinPoint joinpoint,List<Search> search,String sessionId) {
		DataView returnvalue=null;
        try {
            System.out.println("Ejecutando.." + joinpoint.toString() );
         
            if (search!=null){
            	 for (Search dato: search){
                     System.out.println("Con parametros.. " +  dato.toString() );

                 }
            }else{
            	System.out.println("Lista Search Vacia");
            }

			returnvalue=(DataView) joinpoint.proceed();
            System.out.println("Devolviendo.." + returnvalue.toString() );

		} catch (Throwable e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        return returnvalue;
	}*/

	@Around("within(@org.springframework.stereotype.Controller *) && args(sessionId,valor)")
    public DataView typeString(ProceedingJoinPoint joinpoint,String sessionId,String valor) {
		DataView returnvalue=null;
        try {
          	GeneralOperationsController controller =(GeneralOperationsController) joinpoint.getThis();
            System.out.println("Usuario ---" +controller.getHttpSession().getAttribute("user")+" Session :" +sessionId);
            System.out.println("Ejecutando.." + joinpoint.toString() +" Session :" +sessionId);
            System.out.println("Con parametros.. valor" +  valor +" Session :" +sessionId); 


			returnvalue=(DataView) joinpoint.proceed();
            System.out.println("Devolviendo.." + returnvalue.toString() +" Session :" +sessionId);

		} catch (Throwable e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        return returnvalue;
	}
	@Around("within(@org.springframework.stereotype.Controller *) && args(seccion,seccionId)")
    public DataView typeSeccion(ProceedingJoinPoint joinpoint,Seccion seccion,String seccionId) {
		DataView returnvalue=null;
        try {
          	GeneralOperationsController controller =(GeneralOperationsController) joinpoint.getThis();
            System.out.println("Usuario ---" +controller.getHttpSession().getAttribute("user")+" Session :" +seccionId);
            System.out.println("Ejecutando.." + joinpoint.toString() +" Session :" +seccionId);
            System.out.println("Con parametros.. " +  seccion.toString() +" Session :" +seccionId); 


			returnvalue=(DataView) joinpoint.proceed();
            System.out.println("Devolviendo.." + returnvalue.toString() +" Session :" +seccionId);

		} catch (Throwable e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        return returnvalue;
	}
	
	/*--------------------------------- FIN NovedadesController---------------------------------------------------*/
	/*--------------------------------- GAPController---------------------------------------------------*/

	@Around("within(@org.springframework.stereotype.Controller *) && args(search,sessionId)")
    public DataView typeSearch(ProceedingJoinPoint joinpoint,Search search,String sessionId) {
		DataView returnvalue=null;
        try {
          	GeneralOperationsController controller =(GeneralOperationsController) joinpoint.getThis();
            System.out.println("Usuario ---" +controller.getHttpSession().getAttribute("user")+" Session :" +sessionId);
            System.out.println("Ejecutando.." + joinpoint.toString() +" Session :" +sessionId);
            System.out.println("Con parametros.. " +  search.toString() +" Session :" +sessionId);
           

			returnvalue=(DataView) joinpoint.proceed();
            System.out.println("Devolviendo.." + returnvalue.toString() +" Session :" +sessionId);

		} catch (Throwable e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        return returnvalue;
	}
	@Around("within(@org.springframework.stereotype.Controller *) && args(request,response,documentoId)")
    public DataView typeUpload(ProceedingJoinPoint joinpoint,MultipartHttpServletRequest request,HttpServletResponse response, String documentoId) {
		DataView returnvalue=null;
        try {
          	GeneralOperationsController controller =(GeneralOperationsController) joinpoint.getThis();
            System.out.println("Usuario ---" +controller.getHttpSession().getAttribute("user"));
            System.out.println("Ejecutando.." + joinpoint.toString() );
            System.out.println("Con parametros.. " +  request.toString() );


			returnvalue=(DataView) joinpoint.proceed();
            System.out.println("Devolviendo.." + returnvalue.toString() );

		} catch (Throwable e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        return returnvalue;
	}
	@Around("within(@org.springframework.stereotype.Controller *) && args(request,response,sessionId,fileName)")
    public void typeDownload(ProceedingJoinPoint joinpoint,HttpServletRequest request, HttpServletResponse response,String sessionId, String fileName) {
        try {
          	GeneralOperationsController controller =(GeneralOperationsController) joinpoint.getThis();
            System.out.println("Usuario ---" +controller.getHttpSession().getAttribute("user")+" Session :" +sessionId);
            System.out.println("Ejecutando.." + joinpoint.toString()+" Session :" +sessionId );
            System.out.println("Con parametros.. " + fileName +" Session :" +sessionId);


            joinpoint.proceed();
            System.out.println("No devuelve Session :" +sessionId );

		} catch (Throwable e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}/*
	@Around("within(@org.springframework.stereotype.Controller *) && args(fields,sessionId)")
    public DataView typeListGapFormFields(ProceedingJoinPoint joinpoint,List<GapFormField> fields,String sessionId) {
		DataView returnvalue=null;
        try {
            System.out.println("Ejecutando.." + joinpoint.toString() );
         
            if (fields!=null){
            	 for (GapFormField dato: fields){
                     System.out.println("Con parametros.. " +  dato.toString() );

                 }
            }else{
            	System.out.println("Lista Search Vacia");
            }

			returnvalue=(DataView) joinpoint.proceed();
            System.out.println("Devolviendo.." + returnvalue.toString() );

		} catch (Throwable e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        return returnvalue;
	}

*/

	/*--------------------------------- FinGAPController---------------------------------------------------*/


   /* @Pointcut("execution(* *(..))")
    public void methodPointcut() {
        System.out.println("Tadeo advice..");

    	
    }*/

   /* @AfterReturning("controllerBean() && methodPointcut() ")
    public void afterMethodInControllerClass() {
        System.out.println("after advice..");
    }*/
}
