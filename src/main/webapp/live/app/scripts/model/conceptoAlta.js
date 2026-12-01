var concepto = angular.module('Model.ConceptoAlta', [])

concepto.factory('ConceptoAlta', function(Seccion) {
  var ConceptoAlta = function(data) {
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
    //model.descripcion = data[4];

    model.unidadUno = data[4];
    model.unidadDos = data[5];
    model.unidadTres = data[6];
    model.unidadCompleto = reacomodarValorCompleto(model.unidadUno.value.trim(), model.unidadDos.value, model.unidadTres.value.trim());

    model.importeUno = data[7];
    model.importeDos = data[8];
    model.importeTres = data[9];
    model.importeCompleto = reacomodarValorCompleto(model.importeUno.value.trim(), model.importeDos.value, model.importeTres.value.trim());

    model.fechaMes = data[10];
    model.fechaAnio = data[11];
    if(data[10].value != "" || data[11].value != "") {
      model.fecha = {
        value: new Date(parseInt("20" + data[11].value), parseInt(data[10].value - 1), 1)
      }
    }else{
      model.fecha = {
        value : ""
      }
    }
    
    model.quincena = data[12];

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

      model.codConcepto.value = ("   " + model.codConcepto.value).slice(-3);
      model.codSubConcepto.value = ("   " + model.codSubConcepto.value).slice(-3);

      list.push(model.codConcepto)
      list.push(model.codSubConcepto)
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
        if(param != "apeNom" && param != "unidadTres" && param != "importeTres"){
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
  return ConceptoAlta;
});

this.getModel = function(data) {
  //En este caso,el model va a ser de tipo ListadoData,que manejara internamente el paginado.
  var liquidacionModel = new ListadoData(data["list"], data["next"], null, null, null, null)
  return liquidacionModel;
};
this.getForm = function(data) {
  return data
};
