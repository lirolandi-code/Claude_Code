'use strict';

var liquidacionesMov = angular.module('LiquidacionesMovMapper', [])

liquidacionesMov.service('LiquidacionesMovMapper', function(ListadoData,LiquidacionesFactory) {
    this.getModel = function(data) {
    	//En este caso,el model va a ser de tipo ListadoData,que manejara internamente el paginado.
    	var liquidacionesMovModel=new ListadoData(data["list"],data["next"],data["searchFields"],LiquidacionesFactory["liquidacionesMovPaginate"],null,data["columnas"])
        return liquidacionesMovModel;
    };
    this.getForm = function(data) {
 		return data
    };
  	
});

