'use strict';

var listadoConceptos = angular.module('ConceptosMapper', [])

listadoConceptos.service('ConceptosMapper', function(ListadoData,LiquidacionesFactory) {
    this.getModel = function(data) {
    	//En este caso,el model va a ser de tipo ListadoData,que manejara internamente el paginado.
    	var conceptos=new ListadoData(data["list"],data["next"],data["searchFields"],LiquidacionesFactory["liquidacionesMovPaginate"],null,data["columnas"])
        return conceptos;
    };
    this.getForm = function(data) {
 		return data
    };
  	
});

