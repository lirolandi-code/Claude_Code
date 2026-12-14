<?php

/*
|--------------------------------------------------------------------------
| Administrador de Conceptos de Cálculo
|--------------------------------------------------------------------------
| Ingreso con el mismo usuario y contraseña que la autogestión (Active Directory).
| El ingreso redirige a 'home', que lleva al listado de conceptos.
*/

Auth::routes(array('register' => false, 'reset' => false));

Route::get('home', 'ConceptosController@inicio');

// Pantallas del administrador (las mismas líneas que routes/conceptos.php).
// Operadores
Route::get(Cc::ruta('operadores'), 'ConceptosController@operadores');
Route::get(Cc::ruta('operadores/ver'), 'ConceptosController@verOperador');
Route::get(Cc::ruta('operadores/nuevo'), 'ConceptosController@nuevoOperador');
Route::post(Cc::ruta('operadores/nuevo'), 'ConceptosController@crearOperador');
Route::get(Cc::ruta('operadores/editar'), 'ConceptosController@editarOperador');
Route::post(Cc::ruta('operadores/editar'), 'ConceptosController@guardarOperador');
Route::post(Cc::ruta('operadores/borrar'), 'ConceptosController@borrarOperador');

// Fragmentos para las ventanas del editor de fórmulas
Route::get(Cc::ruta('operadores/elegir'), 'ConceptosController@elegirOperador');
Route::get(Cc::ruta('operadores/detalle'), 'ConceptosController@detalleOperador');
Route::get(Cc::ruta('diccionario/campos'), 'ConceptosController@camposEstructura');

// Conceptos y auxiliares ({segmento} = concepto | auxiliar)
Route::get(Cc::ruta(), 'ConceptosController@listado');
Route::get(Cc::ruta('{segmento}/nuevo'), 'ConceptosController@nuevo');
Route::post(Cc::ruta('{segmento}/nuevo'), 'ConceptosController@crear');
Route::get(Cc::ruta('{segmento}/{codigo}'), 'ConceptosController@definicion');
Route::post(Cc::ruta('{segmento}/{codigo}'), 'ConceptosController@guardarDefinicion');
Route::get(Cc::ruta('{segmento}/{codigo}/atributos'), 'ConceptosController@atributos');
Route::post(Cc::ruta('{segmento}/{codigo}/atributos'), 'ConceptosController@guardarAtributos');
Route::get(Cc::ruta('{segmento}/{codigo}/evaluacion'), 'ConceptosController@evaluacion');
Route::post(Cc::ruta('{segmento}/{codigo}/evaluacion'), 'ConceptosController@guardarEvaluacion');
Route::get(Cc::ruta('{segmento}/{codigo}/formula'), 'ConceptosController@formula');
Route::post(Cc::ruta('{segmento}/{codigo}/formula'), 'ConceptosController@guardarFormula');
Route::get(Cc::ruta('{segmento}/{codigo}/ver'), 'ConceptosController@ver');
Route::get(Cc::ruta('{segmento}/{codigo}/copiar'), 'ConceptosController@copiar');
Route::post(Cc::ruta('{segmento}/{codigo}/copiar'), 'ConceptosController@guardarCopia');
Route::post(Cc::ruta('{segmento}/{codigo}/borrar'), 'ConceptosController@borrar');
