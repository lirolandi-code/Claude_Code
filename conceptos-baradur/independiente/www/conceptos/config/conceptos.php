<?php

/*
|--------------------------------------------------------------------------
| Administrador de Conceptos de Cálculo
|--------------------------------------------------------------------------
| prefijo:        parte de la URL antes de las pantallas. Vacío porque este proyecto es solo
|                 de conceptos (las pantallas quedan en la raíz de APP_URL).
| ingreso:        'clave' = se entra desde el menú de Equipe, que envía ?key= con el usuario.
|                 No hay pantalla de login propia.
| clave_minutos:  tolerancia entre la hora de la clave y la del servidor
|                 (CONCEPTOS_CLAVE_MINUTOS en el .env). 0 = no se controla la hora.
| editores:       usuarios de Equipe que pueden MODIFICAR (CONCEPTOS_EDITORES en el .env),
|                 separados por coma. '*' = cualquier usuario. Vacío = nadie (modo consulta).
*/

return array(
    'prefijo' => '',
    'ingreso' => 'clave',
    'clave_minutos' => env('CONCEPTOS_CLAVE_MINUTOS', 10),
    'editores' => env('CONCEPTOS_EDITORES', ''),
);
