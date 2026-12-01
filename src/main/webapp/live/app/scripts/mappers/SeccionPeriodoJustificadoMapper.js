'use strict';

var seccionPeriodoJustificadoMapper = angular.module('SeccionPeriodoJustificadoMapper', [])


seccionPeriodoJustificadoMapper.service('SeccionPeriodoJustificadoMapper', function(AltaNovedadUtility) {
    this.getModel = function(data) {
    	var periodoJustificadoModel=new Object()
    	periodoJustificadoModel["seccionId"]=data["seccionId"]
        periodoJustificadoModel["fechaDesde"]=AltaNovedadUtility.getConvertedDate(data["Desde"])
        periodoJustificadoModel["fechaHasta"]=AltaNovedadUtility.getConvertedDate(data["Hasta"])
        periodoJustificadoModel["justificado"]=false
        periodoJustificadoModel["diasAcreditados"]=data["Tiene acreditado los siguientes dias de vacaciones"]
    	return periodoJustificadoModel;                  
    };
    this.getForm = function(data) {
    	var periodoJustificadoForm=new Object()
    	periodoJustificadoForm.justificado=AltaNovedadUtility.getValueForBoolean(data.justificado)
    	periodoJustificadoForm.fechaDesde=AltaNovedadUtility.formatFechaBoostrap(data.fechaDesde)
    	periodoJustificadoForm.fechaHasta=AltaNovedadUtility.formatFechaBoostrap(data.fechaHasta)
        periodoJustificadoForm.seccionProxima=data.seccionProxima
    	return periodoJustificadoForm;
    };
  
	
});

