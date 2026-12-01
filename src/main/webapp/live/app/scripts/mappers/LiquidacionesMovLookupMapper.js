'use strict';

var liquidacionesMovLookupMapper = angular.module('LiquidacionesMovLookupMapper', [])

liquidacionesMovLookupMapper.service('LiquidacionesMovLookupMapper', function(ListadoData,LiquidacionesFactory) {
    this.getModel = function(data) {
    	//En este caso,el model va a ser de tipo ListadoData,que manejara internamente el paginado.
    	var liquidacionesMovLoockupModel=new ListadoData(data["list"],data["next"],data["searchFields"],LiquidacionesFactory["lookupPrincipalMovPaginate"],null,data["columnas"])
        return liquidacionesMovLoockupModel;
    };
    this.getForm = function(data) {
 		return data
    };
  	
});

