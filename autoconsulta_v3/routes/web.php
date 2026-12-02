<?php

# Default Home controller
#Route::get('/', [HomeController::class, 'index']);

Auth::routes(['register' => false, 'reset'=> false]);

Route::redirect('/', 'general');

Route::middleware('auth')->group( function() {

    Route::get('general', [MigwebaController::class, 'index'])->name('general');
    //verificar datos
    Route::get('tabs/{gap}/{tipo}/{edit}/{activo}/{menu}', [TabsController::class, 'tabs'])->name('tabs');
    Route::get('datosGenerales/{activo}', [MigwebaController::class, 'consultaDatos'])->name('consultaDatos');

    //observaciones
    Route::get('/observaciones/unread', [RecursosController::class, 'getUnreadObs'])->name('observaciones.unread');
    Route::get('/observaciones/unread-count', [RecursosController::class, 'getUnreadCount'])->name('observaciones.unreadCount');
    Route::get('/observaciones', [RecursosController::class, 'markAsRead'])->name('observaciones.markAsRead');


    //recibos
    Route::get('recibos', [RecibosController::class, 'show'])->name('recibos.show');
    Route::post('recibos', [RecibosController::class, 'show'])->name('recibos.show');
    Route::get('generarRecibo/{liq}/{descarga}', [RecibosController::class, 'generarRecibo'])->name('recibos.generarRecibo');
    Route::get('generarDG/{liq}', [RecibosController::class, 'generateDG'])->name('generate.dg');
    Route::get('f1359', [RecibosController::class, 'f1359'])->name('recibos.f1359');


    Route::get('asistencia', [AsistenciaController::class, 'index'])->name('asistencia.index');
    Route::get('asistencia/licencias', [AsistenciaController::class, 'licencias'])->name('asistencia.licencias');
    Route::get('asistencia/accesos', [AsistenciaController::class, 'accesos'])->name('asistencia.accesos');
    Route::get('novedades', [AsistenciaController::class, 'novedades'])->name('asistencia.novedades');
    Route::get('pendientes', [AsistenciaController::class, 'pendientes'])->name('asistencia.pendientes');
    Route::get('feriados', [AsistenciaController::class, 'feriados'])->name('asistencia.feriados');
    Route::get('fichadas', [AsistenciaController::class, 'fichadas'])->name('asistencia.fichadas');
     Route::get('/situacionesParticulares', [AsistenciaController::class, 'situacionParticular'])->name('asistencia.situacionesParticulares');
    Route::get('fichadasDetalle', [AsistenciaController::class, 'fichadasDetalle'])->name('asistencia.fichadasDetalle');
    Route::get('bandasHorarias', [AsistenciaController::class, 'bandasHorarias'])->name('asistencia.bandasHorarias');
    Route::get('rrhh/crear/{legajo}', [RecursosController::class, 'crearConsulta'])->name('rrhh.novedades.crear');
    Route::post('rrhh/guardar/{legajo}', [RecursosController::class, 'guardarConsulta'])->name('rrhh.novedades.guardar');
    Route::get('/rrhh/verificar/{agente}/{codigo}/{desde}/{hasta}', [RecursosController::class, 'verificarNovedad'])->name('rrhh.verificar');
    Route::delete('/rrhh/eliminar', [RecursosController::class, 'eliminarNovedad'])->name('rrhh.novedades.eliminar');
    Route::post('/rrhh/actualizar', [RecursosController::class, 'actualizarNovedad'])->name('rrhh.novedades.actualizar');
    Route::get('/rrhh/agentes/{id}', [RecursosController::class, 'datosAgente'])->name('rrhh.agentes.datos');


    Route::get('cursos', [CursosController::class, 'index'])->name('cursos.index');
    Route::get('carrera/{activo}', [CursosController::class, 'carrera'])->name('cursos.carrera');

    Route::get('contratos', [ContratoController::class,'index'])->name('contrato.index');

    Route::post('/enviar-mail', [AsistenciaController::class, 'envioReclamo'])->name('envioReclamo');

    


});

#blanqueo

Route::get('blanqueo', [BlanqueoController::class, 'index'])->name('blanqueo.index');

#Rustas para gerencial
Route::get('gerencial', [GerencialController::class, 'index'])->name('gerencial.index');
//gerencial recibos
    Route::get('gerencial/recibos', [RecibosController::class, 'show'])->name('gerencial.recibos.show');
    Route::post('gerencial/recibos', [RecibosController::class, 'show'])->name('gerencial.recibos.show');
    Route::get('gerencial/generarRecibo/{liq}/{descarga}', [RecibosController::class, 'generarRecibo'])->name('gerencial.recibos.generarRecibo');
    Route::get('gerencial/generarDG/{liq}', [RecibosController::class, 'generateDG'])->name('gerencial.generate.dg');
    Route::get('gerencial/f1359', [RecibosController::class, 'f1359'])->name('gerencial.recibos.f1359');

//tabs gerencial
Route::get('gerencial/tabs/{gap}/{tipo}/{edit}/{activo}/{menu}', [TabsController::class, 'tabs'])->name('gerencial.tabs');

//gerencial cursos
Route::get('gerencial/cursos', [CursosController::class, 'index'])->name('gerencial.cursos.index');
Route::get('gerencial/carrera/{activo}', [CursosController::class, 'carrera'])->name('gerencial.cursos.carrera');

//gerencial contratos
Route::get('gerencial/contratos', [ContratoController::class,'index'])->name('gerencial.contrato.index');

//gerencial asistencia
Route::get('gerencial/asistencia', [AsistenciaController::class, 'index'])->name('gerencial.asistencia.index');
Route::get('gerencial/asistencia/licencias', [AsistenciaController::class, 'licencias'])->name('gerencial.asistencia.licencias');
Route::get('gerencial/asistencia/accesos', [AsistenciaController::class, 'accesos'])->name('gerencial.asistencia.accesos');
Route::get('gerencial/fichadasDetalle', [AsistenciaController::class, 'fichadasDetalle'])->name('gerencial.asistencia.fichadasDetalle');
Route::get('gerencial/bandasHorarias', [AsistenciaController::class, 'bandasHorarias'])->name('gerencial.asistencia.bandasHorarias');
Route::get('gerencial/dashboardAsistencia', [AsistenciaController::class, 'dashboard'])->name('gerencial.asistencia.dashboard');
Route::post('gerencial/dashboardAsistencia', [AsistenciaController::class, 'dashboard'])->name('gerencial.asistencia.dashboard');



//consulta de f1359 para control de haberes
Route::get('consulta/f1359', [RecibosController::class, 'f1359'])->name('f1359');