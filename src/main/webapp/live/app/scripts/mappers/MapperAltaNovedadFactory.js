'use strict';

var mapperAltaNovedadFactory = angular.module('MapperAltaNovedadFactory', [])
var enumSecciones={"seccionPrincipal":1,"periodoFull":5,"periodo":2,"periodoJustificado":4,"domicilio":6,"licencia":3,"familiar":7,"periodoJustificadoConLeyenda":8}

mapperAltaNovedadFactory.service('MapperAltaNovedadFactory', function(SeccionPrincipalMapper,SeccionPeriodoFullMapper,SeccionPeriodoMapper,SeccionPeriodoJustificadoMapper,SeccionDomicilioMapper,SeccionSeleccionFamiliarMapper,SeccionLicenciaMapper ) {
    this.getModel = function(data) {
      if (data.seccionId==enumSecciones["periodoFull"]){
      	 return SeccionPeriodoFullMapper.getModel(data)
      }
      if (data.seccionId==enumSecciones["seccionPrincipal"]){
      	return SeccionPrincipalMapper.getModel(data)
      }
       if (data.seccionId==enumSecciones["periodo"]){
      	return SeccionPeriodoMapper.getModel(data)
      }
      if (data.seccionId==enumSecciones["periodoJustificado"]||data.seccionId==enumSecciones["periodoJustificadoConLeyenda"]){
      	return SeccionPeriodoJustificadoMapper.getModel(data)
      }
      if (data.seccionId==enumSecciones["domicilio"]){
      	return SeccionDomicilioMapper.getModel(data)
      }
      if (data.seccionId==enumSecciones["familiar"]){
        return SeccionSeleccionFamiliarMapper.getModel(data)
      }
      if (data.seccionId==enumSecciones["licencia"]){
        return SeccionLicenciaMapper.getModel(data)
      }
      return "No hay un Mapper para la seccion a procesar ",data.id
    };
     this.getForm = function(data) {
      
      if (data.seccionId==enumSecciones["periodoFull"]){
      	console.log("entra Full")
      	 return SeccionPeriodoFullMapper.getForm(data)
      }
      if (data.seccionId==enumSecciones["seccionPrincipal"]){
      	return SeccionPrincipalMapper.getForm(data)
      }
      if (data.seccionId==enumSecciones["periodo"]){
      	return SeccionPeriodoMapper.getForm(data)
      }
      if (data.seccionId==enumSecciones["periodoJustificado"]||data.seccionId==enumSecciones["periodoJustificadoConLeyenda"]){
      	return SeccionPeriodoJustificadoMapper.getForm(data)
      }
       if (data.seccionId==enumSecciones["domicilio"]){
      	return SeccionDomicilioMapper.getForm(data)
      }
       if (data.seccionId==enumSecciones["licencia"]){
        return SeccionLicenciaMapper.getForm(data)
      }
       if (data.seccionId==enumSecciones["familiar"]){
        return SeccionSeleccionFamiliarMapper.getForm(data)
      }
      return "No hay un Mapper para la seccion a procesar ",data.id
    };
  
	
});



