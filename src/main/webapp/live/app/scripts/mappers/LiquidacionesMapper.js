'use strict';

var liquidaciones = angular.module('LiquidacionesMapper', [])

liquidaciones.service('LiquidacionesMapper', function(ListadoData,LiquidacionesFactory) {
    this.getModel = function(data,callBackPaginate) {
    	//En este caso,el model va a ser de tipo ListadoData,que manejara internamente el paginado.
    	for(var i = 0; i < data.list.length; i++){
    		switch(data.list[i][6].text){ //dato tipo de proceso
    			case "*MEN" : data.list[i][6].text = "Mensual"; break;
      			case "*1QU" : data.list[i][6].text = "1ra. Quincena"; break;
      			case "*2QU" : data.list[i][6].text = "2da. Quincena"; break;
    		}

            switch(data.list[i][4].text.trim()){ //dato estado
                case "*ABIERTA" : data.list[i][4].text = "Abierta"; break;
                case "*CERRADA" : data.list[i][4].text = "Cerrada"; break;
                case "*VALORIZADA" : data.list[i][4].text = "Valorizada"; break;
            }
    	}

    	var liquidacionModel=new ListadoData(data["list"],data["next"],null,LiquidacionesFactory["liquidacionesPaginate"],callBackPaginate,null);

        return liquidacionModel;
    };

    this.getForm = function(data) {
    	
 		return data
    };
  	
});

