'use strict';

var variablesMapper = angular.module('VariablesMapper', [])

variablesMapper.service('VariablesMapper', function(ListadoData, VariablesFactory) {

  this.getModel = function(data) {
    //En este caso,el model va a ser de tipo ListadoData,que manejara internamente el paginado.
    var model = new ListadoData(data["list"], data["next"], data["searchFields"], VariablesFactory["variablesPaginate"], this.prueba, data["columnas"])
    
    return model;
  }

  this.getForm = function(data) {
    return data
  }

});