<?php

/*
|--------------------------------------------------------------------------
| Administrador de Conceptos de Cálculo
|--------------------------------------------------------------------------
| prefijo:  parte de la URL antes de las pantallas. Vacío porque este proyecto es solo
|           de conceptos (las pantallas quedan en la raíz de APP_URL).
| editores: usuarios que pueden MODIFICAR (CONCEPTOS_EDITORES en el .env), separados por coma.
|           '*' = cualquier usuario con sesión. Vacío = nadie (todo en modo consulta).
*/

return array(
    'prefijo' => '',
    'editores' => env('CONCEPTOS_EDITORES', ''),
);
