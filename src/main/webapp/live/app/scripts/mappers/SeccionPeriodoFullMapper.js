'use strict';

var seccionPeriodoFullMapper = angular.module('SeccionPeriodoFullMapper', [])


seccionPeriodoFullMapper.service('SeccionPeriodoFullMapper', function() {
    this.getModel = function(data) {
    	var periodoFullModel=new Object()
    	console.log("DATAPeriodo",data,data["Horario Laboral:"],data["GERENCIA ADMINISTRTIVA"])
    	periodoFullModel["horarioLaboral"]=data["Horario Laboral:"]
        periodoFullModel["seccionId"]=data["seccionId"]
      return periodoFullModel;
    };
    this.getForm = function(data) {
    	var periodoFullForm=new Object()
    	periodoFullForm.horaDesde=data.horaDesde
        periodoFullForm.horaHasta=data.horaHasta
    	//periodoFullForm.horaDesde=('0' + data.horaDesde.getHours()).slice(-2) +":"+('0' + data.horaDesde.getMinutes()).slice(-2)
    	//periodoFullForm.horaHasta=('0' + data.horaHasta.getHours()).slice(-2) +":"+('0' + data.horaHasta.getMinutes()).slice(-2)
    	periodoFullForm.seccionProxima=data.seccionProxima
    	console.log("DATAPeriodo",periodoFullForm)
      return periodoFullForm;
    };
  
	
});

