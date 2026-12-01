'use strict';

var liquidacionesConsulta = angular.module('ConceptosConceptosMapper', [])

liquidacionesConsulta.service('ConceptosConceptosMapper', function(ListadoData, ConceptosFactory) {

  this.getModel = function(data) {
    //En este caso,el model va a ser de tipo ListadoData,que manejara internamente el paginado.
    var conceptosModel = new ListadoData(data["list"], data["next"], data["searchFields"], ConceptosFactory["conceptosPaginate"], this.prueba, data["columnas"])
    
    return conceptosModel;
  }

  this.getForm = function(data) {
    return data
  }

  function quitarEspacios(dataArray) {
    for(var i = 0; i<dataArray.length; i++) {
      dataArray[i].text = dataArray[i].text.trim();
    }
    
    return dataArray;
  }


  this.getModelAlta = function(data) {
    //data = quitarEspacios(data);
    var nuevoConceptoModel = new Object();
    nuevoConceptoModel.codigo = data[0];
    nuevoConceptoModel.descripcion = data[1];
    nuevoConceptoModel.tipo = data[2];
    nuevoConceptoModel.asignacion = data[3];
    nuevoConceptoModel.permanencia = data[4];
    nuevoConceptoModel.impresion = data[5];
    nuevoConceptoModel.retroactivos = data[6];
    nuevoConceptoModel.aguinaldo = data[7];
    nuevoConceptoModel.ganancias = data[8];
    return nuevoConceptoModel;
  }

  this.getModelAltaAux = function(data) {
    var nuevoConceptoModel = new Object();
    nuevoConceptoModel.codigo = data[0];
    nuevoConceptoModel.descripcion = data[1];
    return nuevoConceptoModel;
  }

  this.getFormAlta = function(data, trabajaTipo) {
    var list = new Array();
    //list.push(data.codigo);
    //if(isNew){
    list.push(data.descripcion);
    //}
    if(trabajaTipo!='auxiliar'){
      list.push(data.tipo);
      list.push(data.asignacion);
      list.push(data.permanencia);
      list.push(data.impresion);
      list.push(data.retroactivos);
      list.push(data.aguinaldo);
      list.push(data.ganancias);
    }
    return list;
  };

  this.getModelCopiar = function(data) {
    var copiarConceptoModel = new Object();
    copiarConceptoModel.codigo = data[0];
    copiarConceptoModel.descripcion = data[1];
    copiarConceptoModel.codigoNuevo = data[2];
    copiarConceptoModel.descripcionNuevo = data[3];
    return copiarConceptoModel;
  }

  this.getFormCopiar = function(data) {
    var list = new Array();
    list.push(data.codigoNuevo);
    list.push(data.descripcionNuevo);
    return list;
  }

  this.getModelCalculo = function(data) {
    var calculoModel = new Object();
    calculoModel.codigo = data.datos[0];
    calculoModel.descripcion = data.datos[1];
    calculoModel.filas = data.list;
    for(var i = 0; i < calculoModel.filas.length; i++){
      for(var j = 0; j < 5; j++){
        calculoModel.filas[i][j].text = calculoModel.filas[i][j].text.trim();
      }
    }
    return calculoModel;
  }

  this.getFormCalculo = function(data) {
    var list = new Array();
    for(var i = 0; i < data.filas.length; i++){
      for(var j = 1; j < 4; j++){
        data.filas[i][j].text = (data.filas[i][j].text) ? data.filas[i][j].text : ""; //evito nulls
        list.push(data.filas[i][j]);
      }
    }
    return list;
  };

  this.getModelAutomatica = function(data) {
    var automaticaModel = new Object();
    automaticaModel.codigo = data[0];
    automaticaModel.descripcion = data[1];
    automaticaModel.campo = data[2];
    automaticaModel.estructura = data[3];
    automaticaModel.condicion = data[4];
    automaticaModel.contraValor = data[5];
    return automaticaModel;
  }

  this.getFormAutomatica = function(data) {
    var list = new Array();
    list.push(data.campo);
    list.push(data.estructura);
    list.push(data.condicion);
    //Reemplazo las comillas dobles de contraValor por algun indicador que me permita
    //reconocer este tipo de campos en el backend
    data.contraValor.text=data.contraValor.text.replace(/"/g, '#')
    list.push(data.contraValor);
    return list;
  }

  this.getModelAtributos = function(data) {
    var atributosModel = new Object();
    atributosModel.codigo = data[0];
    atributosModel.descripcion = data[1];
    atributosModel.infEspeciales = data[2];
    atributosModel.obraSocial = data[3];
    atributosModel.transImpCampo = data[4];
    atributosModel.transImpEstructura = data[5];
    atributosModel.transImpOperacion = data[6];
    atributosModel.transUniCampo = data[7];
    atributosModel.transUniEstructura = data[8];
    atributosModel.transUniOperacion = data[9];
    atributosModel.uniAux = data[10];
    return atributosModel;
  }

  this.getFormAtributos = function(data) {
    var list = new Array();
    list.push(data.infEspeciales);
    list.push(data.obraSocial);
    list.push(data.transImpCampo);
    list.push(data.transImpEstructura);
    //Por algun tema de angular,cuando elegimos vacio,aunque agregue una opcion vacio al combo de operaciones
    //desde el controller,igual me toma el valor ,como nulo y me pincha en el backend.
    //asi que pregunto si es nulo,y en caso de ser afirmativo,le asigno vacio.
    if (data.transImpOperacion.text==null){
        data.transImpOperacion.text="";
    }
    list.push(data.transImpOperacion);
    list.push(data.transUniCampo);
    list.push(data.transUniEstructura);
    //Idem lo del operador anterior
     if (data.transUniOperacion.text==null){
       data.transUniOperacion.text="";
    }
    list.push(data.transUniOperacion);
    list.push(data.uniAux);
    return list;
  }

  this.getModelOperadoresCalculo = function(data, opcion) {
    if(opcion == '4'){
      var operadoresCalculoModel = new ListadoData(data,true,null,ConceptosFactory["conceptosPaginateOpCalculo4"],null,null);
    }else if(opcion == 'grupoValores'){
      var operadoresCalculoModel = new ListadoData(data,true,null,ConceptosFactory["conceptosPaginateGrupoValores"],null,null);    
    }else if(opcion == 'grupoValoresOpValoresDelSistema'){
      var operadoresCalculoModel = new ListadoData(data,true,null,ConceptosFactory["conceptosPaginateGrupoValoresOpValoresDelSistema"],null,null);
    } else {
      var operadoresCalculoModel = new ListadoData(data,true,null,ConceptosFactory["conceptosPaginateOpCalculo"],null,null);
    }
    
    return operadoresCalculoModel;
  }

  this.reacomodarText = function(text){
    switch(text){
      case "*UNI":
        text = "Unidades"; 
        break;
      case "*IMP":
        text = "Importe"; 
        break;
      case "*UNIMES":
        text = "Unidades Mensuales";
        break;
      case "*IMPMES": 
        text = "Importe Mensual";
        break;
      case "*NO":
        text = "No"; 
        break;
      case "*SI":
        text = "Si"; 
        break;
      case "*PR":
        text = "Primario";
        break;
      case "0":
        text = " "; 
        break;
      case "1":
        text = "1er. Quincena"; 
        break;
      case "2":
        text = "2da. Quincena"; 
        break;
    }
    return text;
  }

  this.reacomodarOpciones = function(array){
    for(var i = 0; i < array.length; i++) {
      array[i] = this.reacomodarText(array[i]);
    }
    return array;
  }

  this.reacomodarModelText = function(text){
    switch(text){
      case "Unidades":
        text = "*UNI"; 
        break;
      case "Importe":
        text = "*IMP"; 
        break;
      case "Unidades Mensuales":
        text = "*UNIMES";
        break;
      case "Importe Mensual": 
        text = "*IMPMES";
        break;
      case "No":
        text = "*NO"; 
        break;
      case "Si":
        text = "*SI"; 
        break;
      case "Primario*":
        text = "PR";
        break;
      case " ":
        text = "0"; 
        break;
      case "1er. Quincena":
        text = "1"; 
        break;
      case "2da. Quincena":
        text = "2"; 
        break;
    }
    return text;
  }


  this.getModelCreaOperadorCalculo = function(data){
    var calculoModel = new Object();
    calculoModel.filas = data;
    for(var i = 0; i < calculoModel.filas.length; i++){
      for(var j in calculoModel.filas[i]){
        calculoModel.filas[i][j].text = calculoModel.filas[i][j].text.trim();

        if(calculoModel.filas[i][j].controlType == "InputSelect"){
          calculoModel.filas[i][j].text = this.reacomodarText(calculoModel.filas[i][j].text);

          //obtengo las opciones del select con el siguiente
          var k = parseInt(j) +1;
          k = k.toString();
          calculoModel.filas[i][k].text = calculoModel.filas[i][k].text.trim();
          calculoModel.filas[i][k].text = calculoModel.filas[i][k].text.replace(/,/g,"");

          var arrayOptions = calculoModel.filas[i][k].text.split(" ");
          arrayOptions = this.reacomodarOpciones(arrayOptions);

          calculoModel.filas[i][j].options = new Array();
          calculoModel.filas[i][j].options = arrayOptions;
        }
      }
    }
    return calculoModel;
  }

  this.getListModelCreaOperadorCalculo = function(data){
    var list = new Array();
    data.operador.text = data.operador.text.trim();
    list.push(data.operador);
    list.push(data.tipo);

    var controlesConValor = ["InputText", "InputSelect", "InputSelectPeriodos", "InputWithLookup", "InputWithLookupEstructura", "InputWithLookupConstante", "InputWithLookupCodTabla"];
    var controlesWithLookup = ["InputWithLookup", "InputWithLookupEstructura", "InputWithLookupConstante", "InputWithLookupCodTabla"]

    for(var i = 0; i < data.filas.length; i++){
      for(var j in data.filas[i]){
        if(controlesConValor.includes(data.filas[i][j].controlType)){
          var item = new Object();
          
          if(data.tipo.text != "DATOS DEL LEGAJO") {
            item.cursorX = 33;
          } else {
            item.cursorX = data.filas[i][j].cursorX;
          }
          
          item.cursorY = data.filas[i][j].cursorY;
          item.text = this.reacomodarModelText(data.filas[i][j].text);
          list.push(item);
        }
      }
    }
    return list;
  }

  this.getModelOpcionesTransferir = function(data) {
    var conceptosModel = new ListadoData(data["list"], data["next"], data["searchFields"], ConceptosFactory["conceptosPaginate"], null, data["columnas"])
    return conceptosModel;
  }

  this.getModelListCodTabla = function(data) {
    var conceptosModel = new ListadoData(data["list"], true, null, ConceptosFactory["conceptosPaginateListCodTabla"], null, null)
    return conceptosModel;
  }

  this.getModelConstantes = function(data) {
    var calculoModel = new Object();
    calculoModel.tabla = data.datos[0].text;
    calculoModel.descripcion = data.datos[1].text;
    calculoModel.filas = data.list;
    for(var i = 0; i < calculoModel.filas.length; i++){
      for(var j = 0; j < 4; j++){
        calculoModel.filas[i][j].text = calculoModel.filas[i][j].text.trim();
      }
    }
    return calculoModel;
  }
});