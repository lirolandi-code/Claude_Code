'use strict';

var patologiasMapper = angular.module('PatologiasMapper', [])

patologiasMapper.service('PatologiasMapper', function(ListadoData, PatologiasFactory) {

  this.getModel = function(data) {
    //En este caso,el model va a ser de tipo ListadoData,que manejara internamente el paginado.
    var conceptosModel = new ListadoData(data["list"], data["next"], data["searchFields"], ConceptosFactory["conceptosPaginate"], this.prueba, data["columnas"])
    
    return conceptosModel;
  }

  this.getForm = function(data) {
    return data
  }

});