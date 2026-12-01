'use strict';

var liquidacionMapper = angular.module('LiquidacionMapper', [])


liquidacionMapper.service('LiquidacionMapper', function(AltaNovedadUtility) {
  this.getModel = function(data) {
    var liquidacion = new Object()
    liquidacion.nivel = data[0];
    liquidacion.tipo = data[1];
    liquidacion.codigo = data[2];
    liquidacion.proceso = data[3];
    liquidacion.descrip = data[4];
    liquidacion.periodo = data[5];
    // liquidacion.progresoMes =data[6]
    // liquidacion.progresoAnio =data[7]
    var fechaProgreso = "";
    if (data[6].text == "00" || data[7].text == "00") {
      fechaProgreso = new Date();
    } else {
      fechaProgreso = new Date(parseInt("20" + data[7].text), parseInt(data[6].text - 1), 1);
    }
    liquidacion.progreso = {
      value: fechaProgreso,
      mes : data[6], //GUARDO LOS CURSORES X Y
      anio : data[7]
    };

    // liquidacion.sobresMes=data[9]
    // liquidacion.sobresDia=data[8]
    // liquidacion.sobresAnio=data[10]
    var fechaSobres = "";
    if (data[8].text == "00" || data[9].text == "00" || data[10].text == "00") {
      fechaSobres = new Date();
    } else {
      fechaSobres = new Date(parseInt("20" + data[10].text), parseInt(data[9].text - 1), parseInt(data[8].text));
    }
    liquidacion.sobres = {
      value: fechaSobres,
      dia : data[8],
      mes : data[9], 
      anio : data[10]
    };

    // liquidacion.depositoMes=data[13]
    // liquidacion.depositoDia=data[12]
    // liquidacion.depositoAnio=data[14]
    var fechaDeposito = "";
    if (data[12].text == "00" || data[13].text == "00" || data[14].text == "00") {
      fechaDeposito = new Date();
    } else {
      fechaDeposito = new Date(parseInt("20" + data[14].text), parseInt(data[13].text - 1), parseInt(data[12].text));
    }
    liquidacion.deposito = {
      value: fechaDeposito,
      dia : data[12],
      mes : data[13], 
      anio : data[14]
    };

    // liquidacion.periodoDepositoMes =data[15]
    // liquidacion.periodoDepositoAnio =data[16]
    var fechaPeriodoDep = "";
    if (data[16].text == "00" || data[15].text == "00") {
      fechaPeriodoDep = new Date();
    } else {
      fechaPeriodoDep = new Date(parseInt("20" + data[16].text), parseInt(data[15].text - 1), 1);
    }
    liquidacion.periodoDeposito = {
      value: fechaPeriodoDep,
      mes : data[15], 
      anio : data[16]
    };
    
    liquidacion.banco = data[11];
    
    return liquidacion;
  };
  this.getForm = function(data) {
    var list = new Array()
    //Con este truco,le agrega un 0 al mes por delante,si es necesario
    var mesProgreso = ('0' + (data.progreso.value.getMonth() + 1)).slice(-2)
    var mesSobres = ('0' + (data.sobres.value.getMonth() + 1)).slice(-2)
    var mesDeposito = ('0' + (data.deposito.value.getMonth() + 1)).slice(-2)
    var mesPeriodoDeposito = ('0' + (data.periodoDeposito.value.getMonth() + 1)).slice(-2)

    var anioProgreso = data.progreso.value.getFullYear().toString().substr(-2)
    var anioSobres = data.sobres.value.getFullYear().toString().substr(-2)
    var anioDeposito = data.deposito.value.getFullYear().toString().substr(-2)
    var anioPeriodoDeposito = data.periodoDeposito.value.getFullYear().toString().substr(-2)


    var diaSobres = ('0' + (data.sobres.value.getDate())).slice(-2)
    var diaDeposito = ('0' + (data.deposito.value.getDate())).slice(-2)

    data.progresoMes = new Object()
    data.progresoMes.cursorX = data.progreso.mes.cursorX;
    data.progresoMes.cursorY = data.progreso.mes.cursorY;
    data.progresoMes.text = mesProgreso

    data.progresoAnio = new Object()
    data.progresoAnio.cursorX = data.progreso.anio.cursorX;
    data.progresoAnio.cursorY = data.progreso.anio.cursorY;
    data.progresoAnio.text = anioProgreso

    data.sobresMes = new Object()
    data.sobresMes.cursorX = data.sobres.mes.cursorX;
    data.sobresMes.cursorY = data.sobres.mes.cursorY;
    data.sobresMes.text = mesSobres

    data.sobresAnio = new Object()
    data.sobresAnio.cursorX = data.sobres.anio.cursorX;
    data.sobresAnio.cursorY = data.sobres.anio.cursorY;
    data.sobresAnio.text = anioSobres

    data.sobresDia = new Object()
    data.sobresDia.cursorX = data.sobres.dia.cursorX;
    data.sobresDia.cursorY = data.sobres.dia.cursorY;
    data.sobresDia.text = diaSobres

    data.depositoDia = new Object()
    data.depositoDia.cursorX = data.deposito.dia.cursorX;
    data.depositoDia.cursorY = data.deposito.dia.cursorY;
    data.depositoDia.text = diaDeposito

    data.depositoAnio = new Object()
    data.depositoAnio.cursorX = data.deposito.anio.cursorX;
    data.depositoAnio.cursorY = data.deposito.anio.cursorY;
    data.depositoAnio.text = anioDeposito

    data.depositoMes = new Object()
    data.depositoMes.cursorX = data.deposito.mes.cursorX;
    data.depositoMes.cursorY = data.deposito.mes.cursorY;
    data.depositoMes.text = mesDeposito

    data.periodoDepositoMes = new Object()
    data.periodoDepositoMes.cursorX = data.periodoDeposito.mes.cursorX;
    data.periodoDepositoMes.cursorY = data.periodoDeposito.mes.cursorY;
    data.periodoDepositoMes.text = mesPeriodoDeposito

    data.periodoDepositoAnio = new Object()
    data.periodoDepositoAnio.cursorX = data.periodoDeposito.anio.cursorX;
    data.periodoDepositoAnio.cursorY = data.periodoDeposito.anio.cursorY;
    data.periodoDepositoAnio.text = anioPeriodoDeposito

    list.push(data.nivel)
    list.push(data.tipo)
    list.push(data.codigo)
    list.push(data.proceso)
    list.push(data.descrip)
    list.push(data.periodo)
    list.push(data.progresoMes)
    list.push(data.progresoAnio)
    list.push(data.sobresDia)
    list.push(data.sobresMes)
    list.push(data.sobresAnio)

    list.push(data.depositoDia)
    list.push(data.depositoAnio)
    list.push(data.depositoMes)
    list.push(data.periodoDepositoMes)
    list.push(data.periodoDepositoAnio)
    list.push(data.banco)


    return list
  };


});
