'use strict';

var admNovedades = angular.module('AdmNovedadesPrincipalMapper', [])

admNovedades.service('AdmNovedadesPrincipalMapper', function(ListadoData, AdmNovedadesFactory) {
  this.getModel = function(data, callBackPaginate) {
    //En este caso,el model va a ser de tipo ListadoData,que manejara internamente el paginado.
    var admNovedadesModel = new ListadoData(data["list"], data["next"], data["searchFields"], AdmNovedadesFactory["principalNext"], callBackPaginate, data["columnas"])

    return admNovedadesModel;
  };

  this.getForm = function(data) {
    return data
  };

  this.getModelLookup = function(data) {
    var admNovedadesModelLookup = new ListadoData(data["list"], data["next"], data["searchFields"], AdmNovedadesFactory["lookupPrincipalPaginate"], null, data["columnas"])
    return admNovedadesModelLookup;
  };

});
