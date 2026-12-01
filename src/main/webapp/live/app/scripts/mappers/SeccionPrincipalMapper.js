'use strict';

var seccionPrincipalMapper = angular.module('SeccionPrincipalMapper', [])


//service style, the simplest one
seccionPrincipalMapper.service('SeccionPrincipalMapper', function(AltaNovedadUtility) {
    this.getModel = function(data) {
		var seccionPrincipalModel=new Object()
		seccionPrincipalModel["fecha"]=AltaNovedadUtility.getConvertedDate(data["FecNove"])
   		return seccionPrincipalModel;
    };
    this.getForm = function(data) {
    	var seccionPrincipalForm=new Object()
    	seccionPrincipalForm=data
    	seccionPrincipalForm["fecha"]=AltaNovedadUtility.formatFecha(data.fecha)
   		return seccionPrincipalForm;
    }
  
});

