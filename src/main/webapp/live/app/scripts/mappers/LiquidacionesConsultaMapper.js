'use strict';

var liquidacionesConsulta = angular.module('LiquidacionesConsultaMapper', [])

liquidacionesConsulta.service('LiquidacionesConsultaMapper', function(ListadoData,LiquidacionesFactory) {
    this.getModel = function(data) {
    	//En este caso,el model va a ser de tipo ListadoData,que manejara internamente el paginado.
    	var liquidacionesConsultaModel=new ListadoData(data["list"],data["next"],data["searchFields"],LiquidacionesFactory["liquidacionesConsultaPaginate"],null,data["columnas"])
        return liquidacionesConsultaModel;
    };
    this.getForm = function(data) {
 		return data
    };
  	
});

