

var seccionSeleccionFamiliarMapper = angular.module('SeccionSeleccionFamiliarMapper', [])


seccionSeleccionFamiliarMapper.service('SeccionSeleccionFamiliarMapper', function(ListadoData) {
    this.getModel = function(data) {
    var seccionFamiliarModel=new ListadoData(data["list"],data["next"],data["searchFields"])
    seccionFamiliarModel["seccionId"]=data["seccionId"]
    return seccionFamiliarModel;

    };
    this.getForm = function(data) {
        var seleccionFamiliarForm=new Object()
        seleccionFamiliarForm["cursorX"]=data["cursorX"]
        seleccionFamiliarForm["cursorY"]=data["cursorY"]
        seleccionFamiliarForm.seccionProxima=data.seccionProxima
      return seleccionFamiliarForm;
    };
  
    
});

