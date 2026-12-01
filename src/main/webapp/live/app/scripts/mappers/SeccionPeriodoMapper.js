'use strict';

var seccionPeriodoMapper = angular.module('SeccionPeriodoMapper', [])


seccionPeriodoMapper.service('SeccionPeriodoMapper', function(AltaNovedadUtility) {
    this.getModel = function(data) {
    	var periodoModel=new Object()
    	periodoModel["seccionId"]=data["seccionId"]
        periodoModel["fechaDesde"]=AltaNovedadUtility.getConvertedDate(data["Desde"])
        periodoModel["fechaHasta"]=AltaNovedadUtility.getConvertedDate(data["Hasta"])

    	return periodoModel;
    };
    this.getForm = function(data) {
    	var periodoForm=new Object()

    	periodoForm.fechaDesde=AltaNovedadUtility.formatFechaBoostrap(data.fechaDesde)
    	periodoForm.fechaHasta=AltaNovedadUtility.formatFechaBoostrap(data.fechaHasta)
        periodoForm.seccionProxima=data.seccionProxima
    	return periodoForm;
    };
  
	
});

