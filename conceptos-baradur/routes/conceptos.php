<?php

/*
|--------------------------------------------------------------------------
| Rutas del Administrador de Conceptos de Cálculo
|--------------------------------------------------------------------------
| Copie estas líneas al final de routes/web.php.
| Se usa la forma 'Controlador@metodo', que funciona sin el conversor de sintaxis.
| El controlador exige un usuario del sistema central con sesión (Auth::check()).
| Las rutas de operadores van antes que las de {segmento}/{codigo}.
*/

// Operadores
Route::get('conceptos/operadores', 'ConceptosController@operadores');
Route::get('conceptos/operadores/ver', 'ConceptosController@verOperador');
Route::get('conceptos/operadores/nuevo', 'ConceptosController@nuevoOperador');
Route::post('conceptos/operadores/nuevo', 'ConceptosController@crearOperador');
Route::get('conceptos/operadores/editar', 'ConceptosController@editarOperador');
Route::post('conceptos/operadores/editar', 'ConceptosController@guardarOperador');
Route::post('conceptos/operadores/borrar', 'ConceptosController@borrarOperador');

// Fragmentos para las ventanas del editor de fórmulas
Route::get('conceptos/operadores/elegir', 'ConceptosController@elegirOperador');
Route::get('conceptos/operadores/detalle', 'ConceptosController@detalleOperador');
Route::get('conceptos/diccionario/campos', 'ConceptosController@camposEstructura');

// Conceptos y auxiliares ({segmento} = concepto | auxiliar)
Route::get('conceptos', 'ConceptosController@listado');
Route::get('conceptos/{segmento}/nuevo', 'ConceptosController@nuevo');
Route::post('conceptos/{segmento}/nuevo', 'ConceptosController@crear');
Route::get('conceptos/{segmento}/{codigo}', 'ConceptosController@definicion');
Route::post('conceptos/{segmento}/{codigo}', 'ConceptosController@guardarDefinicion');
Route::get('conceptos/{segmento}/{codigo}/atributos', 'ConceptosController@atributos');
Route::post('conceptos/{segmento}/{codigo}/atributos', 'ConceptosController@guardarAtributos');
Route::get('conceptos/{segmento}/{codigo}/evaluacion', 'ConceptosController@evaluacion');
Route::post('conceptos/{segmento}/{codigo}/evaluacion', 'ConceptosController@guardarEvaluacion');
Route::get('conceptos/{segmento}/{codigo}/formula', 'ConceptosController@formula');
Route::post('conceptos/{segmento}/{codigo}/formula', 'ConceptosController@guardarFormula');
Route::get('conceptos/{segmento}/{codigo}/ver', 'ConceptosController@ver');
Route::get('conceptos/{segmento}/{codigo}/copiar', 'ConceptosController@copiar');
Route::post('conceptos/{segmento}/{codigo}/copiar', 'ConceptosController@guardarCopia');
Route::post('conceptos/{segmento}/{codigo}/borrar', 'ConceptosController@borrar');
