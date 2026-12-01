'use strict';

var listadoUtility = angular.module('ListadoUtility', [])


//service style, the simplest one
listadoUtility.service('ListadoUtility', function(localStorageService,ListadoData) {

    this.setListadoMainData = function(data) {
             ListadoData["datos"] =data

    };
    this.getListado=function(){
         if (ListadoData.datos!=undefined){
            return ListadoData.datos["response"]["values"]["list"];
        }else{
            return ""
        }
    	
    }
	this.hasNext=function(){
      if (ListadoData.datos!=undefined)
 		if (ListadoData.datos["response"]["values"]["next"]==true){
 			return true
 		}
 		return false
	}
});






