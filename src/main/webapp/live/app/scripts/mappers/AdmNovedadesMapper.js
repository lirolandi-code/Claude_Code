'use strict';

var admNovedades = angular.module('AdmNovedadesMapper', [])

admNovedades.service('AdmNovedadesMapper', function(ListadoData, AdmNovedadesFactory) {
    this.getModel = function(data) {
        let datos = [];

        for (let i = 0; i < data.length; i++) {
            for (let j in data[i]) {
                datos.push(data[i][j].text);
            }
        }

        let consultaNovedadesModel = new Object();
        consultaNovedadesModel.legajo = this.findValue('Legajo', datos);
        consultaNovedadesModel.apeNom = datos[2];
        consultaNovedadesModel.codNovedad = this.findValue('Novedad', datos);
        consultaNovedadesModel.numNovedad = this.findValue('Nro.Nov.', datos);
        consultaNovedadesModel.fecha = this.findValue('Fecha.', datos);
        consultaNovedadesModel.documento = this.findValue('Documento', datos);
        consultaNovedadesModel.nomFamiliar = this.findValue('Familiar', datos);
        consultaNovedadesModel.fecha2 = this.findValue('Fecha..', datos);
        consultaNovedadesModel.delDia = this.findValue('Del día', datos);
        consultaNovedadesModel.confirmo = this.findValue('Confirmo', datos);
        consultaNovedadesModel.desde = this.findValue('Desde', datos);
        consultaNovedadesModel.dias = this.findValue('Dias', datos);
        consultaNovedadesModel.firmo = this.findValue('Firmo', datos);
        consultaNovedadesModel.hasta = this.findValue('Hasta', datos);
        consultaNovedadesModel.dependencia = this.findValue('Dependencia', datos);
        consultaNovedadesModel.hora = this.findValue('Hora', datos);
        consultaNovedadesModel.aprobo = this.findValue('Aprobó', datos);
        consultaNovedadesModel.observacion = this.findValue('Observ.', datos);
        return consultaNovedadesModel;
    }

    this.getForm = function(data) {
        return data
    }

    this.findValue = function(key, array) {
        let value = '';
        for (let i = 0; i < array.length; i++) {
            if (array[i].includes(key)) {
                value = array[i + 1];
                break;
            }
        }
        return value;
    }
});