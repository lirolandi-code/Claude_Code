<?php

return [

    'columnas' => [
        'situacion_personal' => 'A01A41',
        'tipo_planta' => 'O90U03',
        'dependencia' => 'DPNDES',
        'nivel_estudio' => 'MTADES',
        'nivel_estudio_mayor' => 'MTATIT',
        'edad' => 'EDAD',
        'antiguedad' => 'ANOS',
        'ubicacion2' => 'MWAV7B',
        'ubicacion3' => 'MWAV7C',
        'fecha_egreso' => 'A01A41'
    ],

    'rangos_edad' => [
        1 => ['min' => 0, 'max' => 29],
        2 => ['min' => 30, 'max' => 39],
        3 => ['min' => 40, 'max' => 49],
        4 => ['min' => 50, 'max' => 59],
        5 => ['min' => 60, 'max' => 69],
        6 => ['min' => 70, 'max' => 99],
    ],

    'rangos_antiguedad' => [
        1 => ['min' => 0, 'max' => 10],
        2 => ['min' => 11, 'max' => 20],
        3 => ['min' => 21, 'max' => 30],
        4 => ['min' => 31, 'max' => 40],
        5 => ['min' => 41, 'max' => 50],
        6 => ['min' => 51, 'max' => 60],
        7 => ['min' => 61, 'max' => 70],
        8 => ['min' => 71, 'max' => 80],
    ],

    'rangos_remuneracion' => [
        1 => ['min' => 0, 'max' => 50000],
        2 => ['min' => 50000, 'max' => 90000],
        3 => ['min' => 90000, 'max' => 150000],
        4 => ['min' => 150000, 'max' => 300000],
        5 => ['min' => 300000, 'max' => 0],
    ],

    'relacion_estudio_mayor' => [
        'P' => 'PRIMARIO',
        'S' => 'SECUNDARIO',
        'U' => 'UNIVERSITARIO',
        'T' => 'TERCIARIO',
        'C' => 'C',
        'O' => 'O',
        'M' => 'M',
        'G' => 'G',
        'I' => 'I',
        'D' => 'D',
        'V' => 'V'
    ],

    'filtros' => [
        'situacion_personal' => true,
        'tipo_planta' => true,
        'dependencia' => true,
        'dependencia_fisica' => false,
        'dependencia_presupuestaria' => false,
        'nivel_estudio' => false,
        'nivel_estudio_mayor' => true,
        'edad' => true,
        'antiguedad' => true,
        'remuneracion' => false,
        'secretaria' => false,
        'subsecretaria' => false,
        'ubicacion2' => true,
        'ubicacion3' => true
    ],

    'graficos' => [
        'tipo_planta' => true,
        'dependencia' => true,
        'dependencia_fisica' => false,
        'dependencia_presupuestaria' => false,
        'ubicacion' => true,
        'nivel_estudio' => false,
        'nivel_estudio_mayor' => true,
        'edad' => true,
        'antiguedad' => true,
        'remuneracion' => false,
        'ingresos_anual' => false
    ],

    'preview' => [
        'A01A01' => 'LEGAJO',
        'A01A02' => 'APELLIDO Y NOMBRE',
        'O90U03' => 'VINCULACION',
        'DPNDES' => 'DESCRIPCION DEPEND.',
        'EDAD' => 'EDAD',
        'ANOS' => 'AÑOS ANTIGUEDAD',
        'MWAV7B' => 'UBICACION 2',
        'MWAV7C' => 'UBICACION 3'
    ],

    'exportacion' => [
        'A01A01' => 'LEGAJO',
        'A01A02' => 'APELLIDO Y NOMBRE',
        'O90U03' => 'VINCULACION',
        'P20V72' => 'UBICACION',
        'DPNDES' => 'DESCRIPCION DEPEND.',
        'EDAD' => 'EDAD',
        'ANOS' => 'ANTIGUEDAD',
        'MTATIT' => 'MAXIMO TITULO CODIGO',
        'MTADES' => 'DESCRIPCION TITULO',
        'O10O08' => 'SITUAC.CARGO',
        'A01A21' => 'TIPO DE DOCUM.',
        'A01A22' => 'NRO.DOCUMENTO',
        'O10O74' => 'CUIL',
        'O74A23' => 'SEXO',
        'O74A20' => 'FECHA NACIMIEN.',
        'A01A30' => 'FECHA INGRESO',
        'A01A41' => 'FECHA DE EGRESO',
        'R17F71' => 'ES-AGRUPAMIENTO',
        'R17F72' => 'ES_CATEGORIA',
        'R17F74' => 'ES_TRAMO',
        'R17F73' => 'ES_GRADO',
        'R17F75' => 'ES_GRADO EXTRA',
        'A01A05' => 'BAJA DEFINITIVA',
        'R21F96' => 'TIPO DE TAREAS',
        'FUNDES' => 'DESCRIPCION FUNCION',
        'R21A59' => 'FECHA',
        'R26G1104' => 'N. ASIENTO FUNCION',
        'R20G38' => 'DESCRIPCION ASIENTO',
        'R20A29' => 'PROVINCIA',
        'TABNOM09' => 'DESCRIPCION',
        'R20A28' => 'LOCALIDAD A.F. ',
        'R20F93' => 'DOMICILIO',
        'R20S01' => 'NRO. OFICINA',
        'R20S02' => 'OFICINA',
        'R17G55' => 'FUNCION ESPECIFICA',
        'TABNOM14' => 'DESCRIPCON FUNCION',
        'O10O34' => 'ZONA SINAPA',
        'O63S02' => 'DOMICILIO ',
        'O63A25' => 'NUMERO PUERTA',
        'O63A26' => 'PISO',
        'O63A27' => 'DEPARTAMENTO',
        'O63A28' => 'LOCALIDAD',
        'DOMICILIO_PROVINCIA' => 'DESCRIPCION',
        'O63S03' => 'COD POSTAL',
        'O63X58' => 'OBSERVACION',
        'MWAV7A' => 'UBICACION 1',
        'MWAV7B' => 'UBICACION 2',
        'MWAV7C' => 'UBICACION 3',
        'MWAV7D' => 'UBICACION 4',
        'O93S25' => 'PROGRAMA',
        'O93O78' => 'ACTIVIDAD',
        'O74A84' => 'ESTADO CIVIL'
    ],

    'fechas' => [
        'R21A59',
        'O74A20',
        'A01A30',
        'A01A41',
    ]



];
