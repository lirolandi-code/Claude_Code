<?php
Route::post('/hash', [HashController::class, 'hash']);
Route::post('/verify', [HashController::class, 'verify']);
Route::post('/alta', [HashController::class, 'alta']);
Route::post('/altas', [HashController::class, 'altas']);
Route::post('/blanqueo/{dni}', [HashController::class, 'blanqueo']);
Route::get('/blanqueo/{dni}', [HashController::class, 'blanqueo']);