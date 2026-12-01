var concepto = angular.module('Model.Concepto', [])

concepto.factory('Concepto', function(Seccion) {
  var Concepto = function(data) {
    var reacomodarValorCompleto = function(entero, decimal, signo) {
      var numCompleto = "";

      decimal = decimal.replace(/ /g,"0");

      if(entero != "" && decimal != ""){
        numCompleto = entero+","+decimal;
      }else if(entero == "" && decimal != ""){
        numCompleto = "0,"+decimal;
      }else if(entero != "" && decimal == ""){
        numCompleto = entero+",00";
      }

      if(signo == "-"){
        numCompleto = signo+numCompleto;
      }

      return numCompleto;
    };

    var model = new Object()

    model.legajo = data[0];
    model.apeNom = data[1];

    model.codConcepto = data[2];
    model.codSubConcepto = data[3];
    model.descripcion = data[4];

    model.unidadUno = data[5];
    model.unidadDos = data[6];
    model.unidadTres = data[7];
    model.unidadCompleto = reacomodarValorCompleto(model.unidadUno.value.trim(), model.unidadDos.value, model.unidadTres.value.trim()); 

    model.importeUno = data[8];
    model.importeDos = data[9];
    model.importeTres = data[10];
    model.importeCompleto = reacomodarValorCompleto(model.importeUno.value.trim(), model.importeDos.value, model.importeTres.value.trim());

    model.fechaMes = data[11];
    model.fechaAnio = data[12];
    
    if(data[11].value != "" || data[12].value != "") {
      model.fecha = {
        value: new Date(parseInt("20" + data[12].value), parseInt(data[11].value - 1), 1)
      }
    }else{
      model.fecha = {
        value : ""
      }
    }

    model.quincena = data[13];

    var getModel = function() {
      return model;
    };
    var getForm = function() {
      var list = new Array()
      //Con este truco,le agrega un 0 al mes por delante,si es necesario
      if (model.fecha.value == null || model.fecha.value == "") {
        model.fechaMes.value = ""
        model.fechaAnio.value = ""

      } else {
        var mesFecha = ('0' + (model.fecha.value.getMonth() + 1)).slice(-2)
        var anioFecha = model.fecha.value.getFullYear().toString().substr(-2)
        model.fechaMes.value = mesFecha
        model.fechaAnio.value = anioFecha
      }

      model = quitarNull(model);

      list.push(model.unidadUno)
      list.push(model.unidadDos)
      list.push(model.unidadTres)
      list.push(model.importeUno)
      list.push(model.importeDos)
      list.push(model.importeTres)
      list.push(model.fechaMes)
      list.push(model.fechaAnio)
      list.push(model.quincena)

      return list
    };

    var quitarNull = function(model) {
      for (var param in model) {
        if(param != "unidadTres" && param != "importeTres"){
          if(model[param].value == null || isNaN(model[param].value)) {
            model[param].value = "";
          } 
        }
      }
      return model;
    };

    

    return {
      getModel: getModel,
      getForm: getForm
    }


  };
  return Concepto;
});

this.getModel = function(data) {
  //En este caso,el model va a ser de tipo ListadoData,que manejara internamente el paginado.
  var liquidacionModel = new ListadoData(data["list"], data["next"], null, null, null, null)
  return liquidacionModel;
};
this.getForm = function(data) {
  return data
};
