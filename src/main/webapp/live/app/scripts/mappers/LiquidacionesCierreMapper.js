'use strict';

var liquidaciones = angular.module('LiquidacionesCierreMapper', [])

liquidaciones.service('LiquidacionesCierreMapper', function(ListadoData) {
    this.getModel = function(data) {
    	//En este caso,el model va a ser de tipo ListadoData,que manejara internamente el paginado.
    	var liquidacionModel=new ListadoData(data["list"],data["next"],null,null,null,null)
        return liquidacionModel;
    };
    this.getForm = function(data) {
 		return data
    };
  	
});
