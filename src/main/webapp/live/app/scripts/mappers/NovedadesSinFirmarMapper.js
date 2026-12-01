'use strict';

var novedadesSinFirmarMapper = angular.module('NovedadesSinFirmarMapper', [])

novedadesSinFirmarMapper.service('NovedadesSinFirmarMapper', function(ListadoData,NovedadFactory) {
    this.getModel = function(data) {
    	//En este caso,el model va a ser de tipo ListadoData,que manejara internamente el paginado.
    	var novedadesSinFirmarModel=new ListadoData(data["list"],data["next"],data["searchFields"],NovedadFactory["paginateNovedadesSinFirma"])
        return novedadesSinFirmarModel;
    };
    this.getForm = function(data) {
 		return data
    };
  	
});

