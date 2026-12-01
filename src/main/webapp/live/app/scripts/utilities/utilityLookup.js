'use strict';

var lookUpUtility = angular.module('LookUpUtility', [])

lookUpUtility.service('LookUpUtility', function(NovedadFactory, ngDialog, CommonUtility, DTColumnBuilder, DTOptionsBuilder, $q, $compile, ListadoData, GapFactory) {
    var dtColumns, dtOptions;
    var scope = "";
    var indexToShow = 0;
    var utility = this;

    this.showLookUp = function(serviceLookup, scopeController, campoBusqueda, fieldToShow, callbackCancel, rowsPorPage) {
        var self = this
        scope = scopeController
        if (rowsPorPage == null || rowsPorPage == undefined) {
            scope.rowsDisplay = 10;
        } else {
            scope.rowsDisplay = rowsPorPage;
        }

        indexToShow = fieldToShow
        CommonUtility.showWait()

        scopeController.selectRow = this.selectRow
        serviceLookup.save({
            sessionId: CommonUtility.getSessionId()
        }, this.getSelectedParams(campoBusqueda), function(data) {
            if (scope.withPagination == false) {
                //scope.modelLookup=new ListadoData(data["response"]["values"]["list"],data["response"]["values"]["next"],data["response"]["values"]["searchFields"],scope.serviceLookupPaginate,self.reloadData)
                scope.createModelLookup(data)
                scope.modal.showListadoDinamico = true
            } else {

                self.openPopup(data, callbackCancel)
            }
            CommonUtility.closeWait()
        })
    }

    this.showLookUpWithFields = function(serviceLookup, scopeController, campoBusqueda, fieldToShow, callbackCancel, fields, rowsPorPage) {
        var self = this
        scope = scopeController
        if (rowsPorPage == null || rowsPorPage == undefined) {
            scope.rowsDisplay = 10;
        } else {
            scope.rowsDisplay = rowsPorPage;
        }

        indexToShow = fieldToShow
        CommonUtility.showWait()

        scopeController.selectRow = this.selectRow

        var rowWithFields = {}
        rowWithFields["cursorX"] = campoBusqueda["cursorX"]
        rowWithFields["cursorY"] = campoBusqueda["cursorY"]
        rowWithFields["fields"] = fields

        serviceLookup.save({
            sessionId: CommonUtility.getSessionId()
        }, rowWithFields, function(data) {
            if (scope.withPagination == false) {
                //scope.modelLookup=new ListadoData(data["response"]["values"]["list"],data["response"]["values"]["next"],data["response"]["values"]["searchFields"],scope.serviceLookupPaginate,self.reloadData)
                scope.createModelLookup(data)
                scope.modal.showListadoDinamico = true
            } else {

                self.openPopup(data, callbackCancel)
            }
            CommonUtility.closeWait()
        })
    }

    this.getSelectedParams = function(campoBusqueda) {
        console.log("CAMPO ", campoBusqueda)
        var selected = {}
        selected["cursorX"] = campoBusqueda["cursorX"]
        selected["cursorY"] = campoBusqueda["cursorY"]
        return selected
    }

    this.reloadData = function() {
        scope.nested.dtInstance.reloadData(function(a, b, c, d) {
            console.log("A ", a, b, c, d)

        });
        //scope.nested.dtInstance.rerender();
    }

    this.closePopup = function() {
        ngDialog.closeAll();
    }

    this.openPopup = function(data, callbackCancel) {
        scope.test = "test"
            //scope.dtInstance =  null;
        scope.nested = {};
        scope.nested.dtInstance = {}
        scope.nested.dtOptions = DTOptionsBuilder.fromFnPromise(function() {
                var deferred = $q.defer();
                if (scope.modelLookup == undefined) {
                    deferred.resolve(data.response.values.list);
                } else {
                    //console.log("LISTA", scope.modelLookup.getListado())
                    deferred.resolve(scope.modelLookup.getListado())

                }
                return deferred.promise;

            }).withPaginationType('full_numbers')
            .withOption('createdRow', createdRow)
            .withOption('paging', scope.withPagination)
            .withOption('iDisplayLength', scope.rowsDisplay)
            .withOption('rowCallback', rowCallback)
            .withOption('scrollY', "400px")
            .withOption('scrollCollapse', true);

        scope.nested.dtColumns = [
            DTColumnBuilder.newColumn('1.text').withTitle('Id'),
            DTColumnBuilder.newColumn('2.text').withTitle('Valor')
        ];

        scope.nested.dtColumns.push(DTColumnBuilder.newColumn(null).withTitle('').notSortable().renderWith(this.actionsHtml))

        ngDialog.open({
            template: "views/pages/novedad/lookup/template.html",
            className: 'ngdialog-theme-default ngdialog-lookup-datatables',
            scope: scope,
            closeByDocument: false,
            preCloseCallback: function(value) {
                if (callbackCancel) {
                    callbackCancel()
                }
            }
        });
    }
     this.openPopupWithController = function(data,controller, callbackCancel) {
            scope= controller;
            controller.selectRow = this.selectRow

                //scope.dtInstance =  null;
            scope.nested = {};
            scope.nested.dtInstance = {}
            scope.nested.dtOptions = DTOptionsBuilder.fromFnPromise(function() {
                    var deferred = $q.defer();
                    if (scope.modelLookup == undefined) {
                        deferred.resolve(data.response.values.list);
                    } else {
                        //console.log("LISTA", scope.modelLookup.getListado())
                        deferred.resolve(scope.modelLookup.getListado())

                    }
                    return deferred.promise;

                }).withPaginationType('full_numbers')
                .withOption('createdRow', createdRow)
                .withOption('paging', scope.withPagination)
                .withOption('iDisplayLength', scope.rowsDisplay)
                .withOption('rowCallback', rowCallback)
                .withOption('scrollY', "400px")
                .withOption('scrollCollapse', true);

            scope.nested.dtColumns = [
                DTColumnBuilder.newColumn(1).withTitle('Id'),
                DTColumnBuilder.newColumn(2).withTitle('Valor')
            ];

            scope.nested.dtColumns.push(DTColumnBuilder.newColumn(null).withTitle('').notSortable().renderWith(this.actionsHtmlForManual))

            ngDialog.open({
                template: "views/pages/novedad/lookup/template.html",
                className: 'ngdialog-theme-default ngdialog-lookup-datatables',
                scope: scope,
                closeByDocument: false,
                preCloseCallback: function(value) {
                    if (callbackCancel) {
                        callbackCancel()
                    }
                }
            });
        }

  this.actionsHtmlForManual = function(data, type, full, meta) {
      return "<span class=\"glyphicon glyphicon-hand-up\" " +
             "ng-click='selectRow(\"" + data[1] + "\", $event, \"" + data[0] + "\", \"\", \"" + data[2] + "\", " + JSON.stringify(data) + ")'>" +
             "</span>";
  }
    this.actionsHtml = function(data, type, full, meta) {
        if (data[2] != null && data[2] != undefined && data[2].text != null && data[2].text != undefined) {
            return '<span class="glyphicon glyphicon-hand-up" aria-hidden="true" ng-click="selectRow(\'' + data[indexToShow].text + '\',$event,\'' + data[0].cursorX + '\',\'' + data[0].cursorY + '\',\'' + data[1].text + '\',\'' + data[2].text + '\')"></span>';
            // return '<button title ="Ver" class="btn btn-danger search-button" style="padding:inherit" ng-click="selectRow(\'' + data[indexToShow].text + '\',$event,\'' + data[0].cursorX + '\',\'' + data[0].cursorY + '\',\'' + data[1].text + '\',\'' + data[2].text  + '\')">' +
            // '   <i class="icon-search"></i>' +
            // '</button>&nbsp;';

        } else {
            return '<span class="glyphicon glyphicon-hand-up" aria-hidden="true" ng-click="selectRow(\'' + data[indexToShow].text + '\',$event,\'' + data[0].cursorX + '\',\'' + data[0].cursorY + '\',\'' + data[1].text + '\')"></span>';
            // return '<button title ="Ver" class="btn btn-danger search-button" style="padding:inherit" ng-click="selectRow(\'' + data[indexToShow].text + '\',$event,\'' + data[0].cursorX + '\',\'' + data[0].cursorY + '\',\'' + data[1].text + '\')">' +
            // '   <i class="icon-search"></i>' +
            // '</button>&nbsp;';
        }

    }

    this.selectRow = function(data, e, x, y, valor, dataScnColumn, descripcion) {
        scope.onSelectedLookupRow(data, x, y, valor, dataScnColumn, descripcion)
            //Ejecuto esto,porque hay algun bug con datatable en un Dialogo,que ejecuta un Url rara.
        if (e != undefined && e != null) {
            e.preventDefault();
        }
    }

    //Necesario,internamente hace algun procedimiento para poder usar y controlar por ejemplo botones dentro de la tablas
    function createdRow(row, data, dataIndex) {
        // Recompiling so we can bind Angular directive to the DT
        $compile(angular.element(row).contents())(scope);
    }

    function rowCallback(nRow, aData, iDisplayIndex, iDisplayIndexFull) {
        // Unbind first in order to avoid any duplicate handler (see https://github.com/l-lin/angular-datatables/issues/87)
        /* console.log("AG",arguments)
        $('td', nRow).unbind('click');
        $('td', nRow).bind('click', function(e) {
            scope.selectRow(aData[indexToShow].text,e,aData[0].cursorX,aData[0].cursorY)
        });
        return nRow;*/
    }
});
