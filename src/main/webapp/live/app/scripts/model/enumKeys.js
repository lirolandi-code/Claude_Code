var enumKeys = angular.module('Model.EnumKeys',[])
var enumNovedades={"nov-suc":"Novedad Exitosa","responseNovedadSuccess":"novedad-suc","error":"error","sesionInvalida":"sesion invalida","seleccionNovedad":"SeleccionNovedad"}

enumKeys.service('EnumKeys', function () {
    this.getMessage = function(key) {
    	return enumNovedades[key]
    }
    this.getSuccesMessage = function() {
    	return this.getMessage("nov-suc")
    }
    this.getTypeResponseError = function() {
    	return this.getMessage("error")
    }
    this.getTypeResponseSesionError = function() {
        return this.getMessage("sesionInvalida")
    }

    this.getTypeResponseSuccessForNovedadSaved=function(){
    	return this.getMessage("responseNovedadSuccess")
    }
    this.getTypeResponseSeleccionNovedad=function(){
        return this.getMessage("seleccionNovedad")
    }

});
