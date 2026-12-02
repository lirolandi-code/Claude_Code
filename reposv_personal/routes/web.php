<?php

//Auth::routes(['register' => false, 'reset' => false]);

Route::get('/login', [CustomAuthMiddleware::class, 'login'])->name('login');
Route::post('/login', [CustomAuthMiddleware::class, 'loginConfirm'])->name('confirm_login');
Route::get('/logout', [CustomAuthMiddleware::class, 'logout'])->name('logout');

Route::get('/', [HomeController::class, 'index'])->name('index');
Route::get('/dep', [HomeController::class, 'porDependencia'])->name('dep');
Route::post('/procesar', [HomeController::class, 'procesar']);
Route::get('/descargar/{hash}', [HomeController::class, 'descargar']);
Route::get('/descargar-pres/{hash}', [HomeController::class, 'descargarPresencialidad']);
Route::get('/reiniciar', [HomeController::class, 'reiniciar']);
Route::get('/data/{periodo}', [HomeController::class, 'getData']);
Route::get('/agentes/{periodo}', [HomeController::class, 'getAgentes']);

Route::middleware(CustomAuthMiddleware::class)->group(function () {
    // Multiples tableros
    Route::get('/tablero', [HomeController::class, 'tablero'])->name('tablero');
    Route::get('/reiniciartablero/{tablero}', [HomeController::class, 'reiniciartablero']);
    Route::get('/datatablero/{tablero}/{periodo}', [HomeController::class, 'getDataTablero']);

    // Habilitaciones
    Route::get('/habilitaciones', [HomeController::class, 'habilitaciones'])->name('habilitaciones');
    Route::post('/habilitaciones', [HomeController::class, 'guardarHabilitaciones'])->name('habilitaciones.guardar');
});
