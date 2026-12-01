'use strict';

var gapEdicion = angular.module('GapEdicionMapper', [])

gapEdicion.service('GapEdicionMapper', function() {
  this.getModel = function(data) {

  };
  this.getForm = function(data) {
    var x;
    var mes = "  ";
    var dia = "  ";
    var anio = "  ";
    //console.log("DATa",data[3],data["3"])
    for (x in data) {
      if (data[x].type == "fecha") {

        if (data[x].value != undefined) {
          if (data[x].value instanceof Date) {
            dia = ('0' + data[x].value.getDate()).slice(-2)
            mes = ('0' + (data[x].value.getMonth() + 1)).slice(-2)
            anio = data[x].value.getFullYear().toString().substr(2, 2)
          }

          data[x].value = dia
          data[Number(x) + 1].value = mes
          data[Number(x) + 2].value = anio
          //console.log("Dia",data[x].value.getDate(),data[x].value.getMonth(),data[x].value.getYear())
        }
      }
    }
    console.log("Form", data)
  };
});
