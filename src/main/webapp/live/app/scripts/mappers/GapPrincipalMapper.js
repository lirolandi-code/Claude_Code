'use strict';

var gapPrincipal = angular.module('GapPrincipalMapper', [])

gapPrincipal.service('GapPrincipalMapper', function(ListadoData,GapFactory) {
    this.getModel = function(data) {
    	//En este caso,el model va a ser de tipo ListadoData,que manejara internamente el paginado.
    	var gapPrincipalModel=new ListadoData(data["list"],data["next"],data["searchFields"],GapFactory["principalNext"],null,data["columnas"])
        return gapPrincipalModel;
    };
    this.getForm = function(data) {
 		return data
    };

    this.getModelLookup = function(data) {
    	var gapPrincipalModelLookup=new ListadoData(data["list"],data["next"],data["searchFields"],GapFactory["lookupPrincipalPaginate"],null,data["columnas"])
        return gapPrincipalModelLookup;
    }
  	
});

