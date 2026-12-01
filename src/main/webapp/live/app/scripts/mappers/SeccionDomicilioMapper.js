'use strict';

var seccionDomicilioMapper = angular.module('SeccionDomicilioMapper', [])


seccionDomicilioMapper.service('SeccionDomicilioMapper', function(AltaNovedadUtility) {
    this.getModel = function(data) {
    	var domicilioModel=new Object()
    	domicilioModel.localidad=data["Localidad"].trim()
    	domicilioModel.calle=data["Calle"].trim()
    	domicilioModel.piso=data["Piso"].trim()
    	domicilioModel.provincia=data["Provincia"].trim()
    	domicilioModel.numero=data["Numero"].trim()
		domicilioModel.depto=data["Dpto"].trim()
    	domicilioModel.entreCalle=data["Entre calle"].trim()
    	domicilioModel.entreCalleCruza=data["y calle"].trim()
    	domicilioModel.parentesco=data["Parentesco"].trim()
    	domicilioModel.familiar=data["Familiar"].trim()
        domicilioModel.seccionId=data["seccionId"]

    	return domicilioModel;
    };
    this.getForm = function(data) {
    	var domicilioForm=new Object()
    	domicilioForm.localidad=data["localidad"]
    	domicilioForm.calle=data["calle"]
    	domicilioForm.piso=data["piso"]
    	domicilioForm.provincia=data["provincia"]
    	domicilioForm.numero=data["numero"]
		domicilioForm.depto=data["depto"]
    	domicilioForm.entreCalle=data["entreCalle"]
    	domicilioForm.entreCalleCruza=data["entreCalleCruza"]
    	domicilioForm.observacionDomicilio=data["observacionDomicilio"]
    	domicilioForm.seccionProxima=data.seccionProxima
    	return domicilioForm;
    };
  
	
});

