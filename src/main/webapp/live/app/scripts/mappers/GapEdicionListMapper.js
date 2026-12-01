'use strict';

var gapEdicionList = angular.module('GapEdicionListMapper', [])

gapEdicionList.service('GapEdicionListMapper', function(ListadoData,GapFactory) {
    this.getModel = function(data) {
    	//En este caso,el model va a ser de tipo ListadoData,que manejara internamente el paginado.
    	var gapEdicionListModel=new ListadoData(data["list"],data["next"],data["searchFields"],GapFactory["principalNext"],null,data["columnas"])
        return gapEdicionListModel;
    };
    this.getForm = function(data) {
 		return data
    };
  	
});

