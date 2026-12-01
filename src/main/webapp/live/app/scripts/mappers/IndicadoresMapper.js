'use strict';

var indicadoresMapper = angular.module('IndicadoresMapper', [])

variablesMapper.service('IndicadoresMapper', function(ListadoData, IndicadoresFactory) {

  this.getModel = function(data) {
    //En este caso,el model va a ser de tipo ListadoData,que manejara internamente el paginado.
    var model = new ListadoData(data["list"], data["next"], data["searchFields"], IndicadoresFactory["indicadoresPaginate"], null, data["columnas"])
    
    return model;
  }

  this.getForm = function(data) {
    return data
  }

});