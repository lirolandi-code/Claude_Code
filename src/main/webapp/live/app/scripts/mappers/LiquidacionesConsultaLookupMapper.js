'use strict';

var liquidacionesConsultaLookupMapper = angular.module('LiquidacionesConsultaLookupMapper', [])

liquidacionesConsultaLookupMapper.service('LiquidacionesConsultaLookupMapper', function(ListadoData,LiquidacionesFactory) {
    this.getModel = function(data) {
    	//En este caso,el model va a ser de tipo ListadoData,que manejara internamente el paginado.
    	var liquidacionesConsultaLoockupModel=new ListadoData(data["list"],data["next"],data["searchFields"],LiquidacionesFactory["lookupPrincipalConsultaPaginate"],null,data["columnas"])
        return liquidacionesConsultaLoockupModel;
    };
    this.getForm = function(data) {
 		return data
    };
  	
});

