'use strict';

var liquidacionesConsulta = angular.module('TablasMapper', [])

liquidacionesConsulta.service('TablasMapper', function(ListadoData, TablasFactory) {

  this.getModel = function(data) {
    //En este caso,el model va a ser de tipo ListadoData,que manejara internamente el paginado.
    var tablasModel = new ListadoData(data["list"], data["next"], data["searchFields"], TablasFactory["tablasPaginate"], this.prueba, data["columnas"])

    return tablasModel;
  }

  this.getForm = function(data) {
    return data
  }

  this.reacomodarText = function(text, item){
    switch (item) {
      case "tipo":
        switch (text) {
          case "*A": text = "A"; break;
          case "*N": text = "N"; break;
        }
        break
    }

    return text;
  }

  this.reacomodarTextForm = function(text, item){
    switch (item) {
      case "tipo":
        switch (text) {
          case "A": text = "*A"; break;
          case "N": text = "*N"; break;
        }
        break
    }

    return text;
  }

  this.getModelAlta = function(data) {
    var nuevaTablaModel = new Object();
    nuevaTablaModel.tabla = data[0];
    nuevaTablaModel.descripcion = data[1];
    nuevaTablaModel.descripcion.text = nuevaTablaModel.descripcion.text.trim();
    nuevaTablaModel.seguridad = data[2];
    nuevaTablaModel.seguridad.text = parseInt(nuevaTablaModel.seguridad.text);
    nuevaTablaModel.tipo = data[3];
    nuevaTablaModel.tipo.text = this.reacomodarText(nuevaTablaModel.tipo.text, "tipo"); 
    return nuevaTablaModel;
  }

  this.getFormAlta = function(data) {
    var list = new Array();
    list.push(data.tabla);
	  list.push(data.descripcion);
    list.push(data.seguridad);
    data.tipo.text = this.reacomodarTextForm(data.tipo.text, "tipo");
    list.push(data.tipo);

    return list;
  }

  this.getModelAltaCampos = function(data) {
  	var nuevaTablaModel = new Object();
    nuevaTablaModel.tabla = data[0];
    nuevaTablaModel.descripcion = data[1];
    //nuevaTablaModel.descripcion.text = nuevaTablaModel.descripcion.text.trim();
    nuevaTablaModel.tipo = data[2];
    nuevaTablaModel.argumento = data[3];
    nuevaTablaModel.argumento.text = nuevaTablaModel.argumento.text.trim();
    nuevaTablaModel.valorAlf = data[4];
    nuevaTablaModel.valorAlf.text = nuevaTablaModel.valorAlf.text.trim();
    nuevaTablaModel.valorNum = data[5];
    nuevaTablaModel.valorNum.text = nuevaTablaModel.valorNum.text.trim();

    return nuevaTablaModel;
  }

  this.getFormAltaCampos = function(data) {
  	var list = new Array();
    list.push(data.tabla);
	  list.push(data.descripcion);
    list.push(data.tipo);
    list.push(data.argumento);
    list.push(data.valorAlf);
    list.push(data.valorNum);

    return list;
  }

  this.getModelVisualizar = function(data) {
  	var modelVisualizar = new Object();

  	modelVisualizar.tabla = data.list[0];
  	modelVisualizar.descripcion = data.list[1];
  	modelVisualizar.tipo = data.list[2];
  	modelVisualizar.tipo.text = this.reacomodarText(modelVisualizar.tipo.text, "tipo"); 
  	modelVisualizar.filas = data.filas;

  	return modelVisualizar;
  }

  this.getModelEditar = function(data){
    var modelEditar = new Object();
    modelEditar.tabla = data[0];
    modelEditar.descripcion = data[1];
    modelEditar.descripcion.text = modelEditar.descripcion.text.trim();
    modelEditar.seguridad = data[2];
    modelEditar.seguridad.text = parseInt(modelEditar.seguridad.text);
    modelEditar.tipo = data[3];
    modelEditar.tipo.text = this.reacomodarText(modelEditar.tipo.text, "tipo"); 
    return modelEditar;
  }

  this.getFormEditar = function(data) {
    var list = new Array();
    list.push(data.tabla);
    list.push(data.descripcion);
    list.push(data.seguridad);
    data.tipo.text = this.reacomodarTextForm(data.tipo.text, "tipo");
    list.push(data.tipo);

    return list;
  }

  this.getModelEditarLista = function(data) {
    var modelVisualizar = new Object();

    modelVisualizar.tabla = data.datos[0];
    modelVisualizar.descripcion = data.datos[1];
    modelVisualizar.tipo = data.datos[2];
    modelVisualizar.tipo.text = this.reacomodarText(modelVisualizar.tipo.text, "tipo"); 
    modelVisualizar.filas = data.filas;

    return modelVisualizar;
  }

});
