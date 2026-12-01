'use strict';

var utilityAltaNovedad = angular.module('AltaNovedadUtility', [])


//service style, the simplest one
utilityAltaNovedad.service('AltaNovedadUtility', function(NovedadCommon,ListadoData) {
    this.formatModel = function(data) {
       data.fecha=this.formatFecha(data.fecha)
    };
    this.formatFecha = function(fecha) {
        console.log("Fecha Recibida ",fecha)
     
        //Si ya tiene el formato deseado,devuelve la fecha como estaba
        if (typeof fecha=="string"){
          return fecha;
        }
       var dateObject=new Date(fecha)
       var formatedDate=('0' + dateObject.getDate()).slice(-2)+"-"+('0' + (dateObject.getMonth()+1)).slice(-2)+"-"+dateObject.getFullYear()
       return formatedDate;
    };
    this.formatFechaBoostrap = function(fecha) {
        console.log("Fecha Recibida ",fecha)
     
       var dateObject=new Date(fecha)
       var formatedDate=('0' + dateObject.getDate()).slice(-2)+"-"+('0' + (dateObject.getMonth()+1)).slice(-2)+"-"+dateObject.getFullYear()
       return formatedDate;
    };
    this.getValueForBoolean = function(value) {
        if (value==null|| value ==undefined || value==false){
          return "n"
        }
        return "s"
    };
    this.getConvertedDate=function(value){
      console.log("recibo ",value)
      var parts = value.split("-");
            console.log("parts ",parts)

       return new Date(parts[2], parts[1] - 1, parts[0]);
    }
});









