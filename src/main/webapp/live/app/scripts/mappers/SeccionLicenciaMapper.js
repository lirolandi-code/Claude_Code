'use strict';

var seccionLicenciaMapper = angular.module('SeccionLicenciaMapper', [])


seccionLicenciaMapper.service('SeccionLicenciaMapper', function(ListadoData) {
    this.getModel = function(data) {
    var seccionSeleccionLicenciaModel=new ListadoData(data["list"],data["next"],data["searchFields"])
    seccionSeleccionLicenciaModel["seccionId"]=data["seccionId"]
    return seccionSeleccionLicenciaModel;

    };
    this.getForm = function(data) {
    	var seleccionLicenciaForm=new Object()
    	seleccionLicenciaForm["cursorX"]=data["cursorX"]
    	seleccionLicenciaForm["cursorY"]=data["cursorY"]
    	seleccionLicenciaForm.seccionProxima=data.seccionProxima
      return seleccionLicenciaForm;
    };
  
	
});
