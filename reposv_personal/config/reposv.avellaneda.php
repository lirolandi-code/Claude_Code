<?php

return [

    'columnas' => [
        'situacion_personal' => 'O10O08',
        'tipo_planta' => 'TABNOM',
        'dependencia' => 'DPNDES0102',
        'nivel_estudio' => 'MWAT40',
        'edad' => 'MWAEDA',
        'antiguedad' => 'R84I63',
        'remuneracion' => 'A14A63'
    ],

    'rangos_edad' => [
        1 => ['min' => 0, 'max' => 29],
        2 => ['min' => 30, 'max' => 39],
        3 => ['min' => 40, 'max' => 49],
        4 => ['min' => 50, 'max' => 59],
        5 => ['min' => 60, 'max' => 69],
        6 => ['min' => 70, 'max' => 90],
    ],
    
    'rangos_remuneracion' => [
        1 => ['min' => 0, 'max' => 50000],
        2 => ['min' => 50000, 'max' => 90000],
        3 => ['min' => 90000, 'max' => 150000],
        4 => ['min' => 150000, 'max' => 300000],
        5 => ['min' => 300000, 'max' => 0],
    ],

    'filtros' => [
        'situacion_personal' => true,
        'tipo_planta' => true,
        'dependencia' => true,
        'dependencia_fisica' => false,
        'dependencia_presupuestaria' => false,
        'nivel_estudio' => true,
        'nivel_estudio_mayor' => false,
        'edad' => true,
        'antiguedad' => true,
        'remuneracion' => true,
        'secretaria' => false,
        'subsecretaria' => false,
        'ubicacion2' => false,
        'ubicacion3' => false
    ],

    'graficos' => [
        'tipo_planta' => true,
        'dependencia' => true,
        'dependencia_fisica' => false,
        'dependencia_presupuestaria' => false,
        'ubicacion2' => false,
        'ubicacion3' => false,
        'nivel_estudio' => true,
        'edad' => true,
        'antiguedad' => true,
        'remuneracion' => true,
        'ingresos_anual' => false
    ],

    'preview' => [
        'A01A02' => 'Agente',
        'A01A01' => 'Legajo',
        'TABNOM' => 'Tipo de planta',
        'R89V72' => 'Dependencia',
        'O10O74' => 'CUIL',
        'A14A63' => 'Remuneración'
    ],

    'exportacion' => [
        'A01A01' => 'Legajo',
        'A01A02' => 'Apellido y nombre',
        'TABNOM' => 'Tipo de planta',
        'R89V72' => 'Dependencia',
        'DPNDES0102' => 'Descripcion',
        'MWAEDA' => 'Edad',
        'R84I63' => 'Años MUN P/Ant',
        'A14A63' => 'Remuneracion',
        'MWANIV' => 'Nivel',
        'MWAT40' => 'Titulo obtenido',
        'TABNOM0103' => 'Grupo Liquidacion',
        'O10O08' => 'Situacion de Cargo',
        'TABNOM0105' => 'Grupo de personal',
        'R67H42A' => 'Puesto',
        'TABNOM0106' => 'Descripcion Categoria',
        'DEPSUP' => 'Dependencia Superior',
        'DPNDES' => 'Descripcion Dep Sup',
        'P20V72' => 'Dependencia Fisica',
        'DPNDES01' => 'Descripcion Dep Fisica',
        'S01T50' => 'Jurisdiccion',
        'SUBJUR' => 'Sub Jurisdiccion',
        'PROGRAMA' => 'Programa',
        'ACTIVIDAD' => 'Actividad',
        'MWAFEE' => 'Fecha Egreso',
        'O10O74' => 'CUIL',
        'nro_doc' => 'Nro Documento',
        'fecha_nacimiento' => 'Fecha Nacimiento',
        'dom_calle' => 'Domicilio',
        'dom_nro_puerta' => 'Nro Puerta',
        'dom_piso' => 'Piso',
        'dom_departamento' => 'Departamento',
        'dom_localidad' => 'Localidad',
        'dom_des_provincia' => 'Provincia',
        'dom_codigo_postal' => 'Cod Postal',
        'empresa' => 'Empresa',
        'funcion' => 'Funcion',
        'telefono' => 'Tel Particular',
        'celular' => 'Tel Celular',
        'email' => 'Email'
    ]



];