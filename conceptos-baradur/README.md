# Administrador de Conceptos de Cálculo · NEWROL

Reescritura en PHP del administrador de conceptos de cálculo del liquidador de Equipe (SV2400), para Baradur (PHP 5.1.6) y MySQL 5.7. Usa el mismo diseño que la autogestión y el tablero de consulta.

Trabaja directamente sobre las tablas que ya usa el sistema (`sv_conpref0`, `sv_forpref0`, `sv_opepref0` y las del diccionario de datos) y graba con el mismo formato: lo que se modifica acá lo sigue leyendo el liquidador actual.

Pantallas:

- listado de conceptos y auxiliares (buscar, posicionar en un código, paginado);
- por concepto: definición, atributos (sindicato, obra social, transferencia), evaluación automática y forma de cálculo;
- ver completo, copiar y borrar;
- operadores: listado, ver con sus usos, alta, modificación y baja.

## Contenido

```
app/conceptos/Cc.php                       utilidades: escape HTML, relleno de campos, sesión, permisos
app/conceptos/ConceptosCatalogo.php        TODOS los códigos (tipos, operaciones, condiciones…) en un solo lugar
app/conceptos/OperadorCodec.php            arma y desarma la definición codificada de cada operador (OPEDEF)
app/conceptos/FormulaValidador.php         reglas de la forma de cálculo (bloques, FIN, NO, operandos)
app/conceptos/ConceptosRepositorio.php     TODAS las consultas SQL
app/conceptos/ConceptosServicio.php        lógica de cada pantalla y validaciones
app/http/controllers/ConceptosController.php
routes/conceptos.php                       rutas para pegar en routes/web.php
resources/views/conceptos/                 vistas Blade
storage/app/assets/conceptos/              CSS y JS (sin dependencias)
tests/                                     banco de pruebas (solo para desarrollo, no se instala)
```

## Instalación

1. Copie las carpetas `app`, `resources` y `storage` sobre su proyecto Baradur. No pisan archivos existentes. La carpeta `tests` no se copia.
2. Pegue el contenido de `routes/conceptos.php` al final de `routes/web.php`.
3. Borre la caché de clases para que Baradur encuentre las nuevas: `storage/framework/config/classes.php` (y `artisan_classes.php` si existe).
4. Ingrese al sistema central y entre a `/conceptos`.

No hay tablas nuevas que crear.

### Ingreso y permisos

- Sin sesión del sistema central (`Auth::check()`), redirige a `Cc::RUTA_INGRESO` (por defecto `login`). Cámbiela si su ingreso está en otra ruta.
- Quién puede modificar se decide en un solo lugar: `Cc::puedeEditar()`. Hoy alcanza con tener sesión. Si quiere restringirlo a un rol o a una lista de usuarios, cambie solo esa función. Sin permiso, las pantallas se ven en modo consulta y los POST se rechazan.

## Cómo se graba (compatibilidad con el sistema actual)

Los datos vienen del AS/400 y el liquidador los lee con posiciones fijas, así que el módulo respeta exactamente el formato existente:

- **Relleno con espacios a la derecha**: FOROP1, FOROP2 y OPEOPE a 17; OPEDEF a 25 en los tipos 1, 2 y 3, y sin relleno en los tipos 5 y 6; cada columna de texto de `sv_conpref0` a su ancho (vacío = espacios). El relleno se cuenta en caracteres, no en bytes (la Ñ ocupa uno).
- **Valores de tabla sin comillas** en una comparación (`ESCALAFON = N`): se graban con 15 posiciones, el largo de TABITE. El editor los marca con la etiqueta «tabla».
- **Números sueltos** en el operador 2 se graban sin relleno, como hoy.
- **Fórmula completa en una sola sentencia**: las tablas son MyISAM (no hay transacciones). Por eso se borra la fórmula y se inserta toda con un único `INSERT` de varias filas: no queda una fórmula a medias si falla una línea.
- FORCOD y FORLIN se graban con o sin ceros a la izquierda según lo que ya haya en la tabla.

La prueba principal fue volver a grabar, sin cambios, las 753 fórmulas válidas y los 1146 operadores editables de la base de prueba: las dos tablas quedaron idénticas byte por byte (`tests/ida_y_vuelta.php`).

## Adaptarlo a su base

- Los nombres de tabla son constantes al principio de `ConceptosRepositorio.php`.
- Si el diccionario (`estpref1`) está vacío, los campos de cada estructura se toman de las columnas de `sv_usrp<estructura>`. Si `nr_infinite_tabpdat1` está vacía, las tablas se toman de los códigos de `nr_infinite_tabpdat2`.
- Los códigos que el liquidador interpreta (tipos de concepto, operaciones, condiciones, valores del sistema…) están todos en `ConceptosCatalogo.php`. Si un código cambia o aparece uno nuevo, se corrige ahí y nada más.

## Decisiones técnicas

- **Compatible con PHP 5.1.6 sin depender del conversor de Baradur**: no hay closures, namespaces, `[]` para arrays, `?:`, `json_*` ni `DateTime`. Las rutas usan la forma `'Controlador@metodo'`. `tests/compat_php516.php` revisa esto automáticamente.
- **Escape de HTML**: en Baradur `{{ }}` imprime sin escapar. Todas las vistas usan `{{ Cc::e($valor) }}`. Si agrega campos, mantenga esa forma.
- **Juego de caracteres**: las tablas son latin1. El módulo espera recibir UTF-8 de la conexión. PHP 5.1.6 ignora el `charset` del DSN: verifique que la conexión de Baradur ejecute `SET NAMES utf8` y que las Ñ se vean bien. Si no lo hace, los nombres con Ñ quedarían mal rellenados.
- **Textos en CP850**: las columnas son latin1, pero los textos que grabó el sistema actual usan los códigos de CP850 (la Ñ es `A5`, la Ó es `E0`, la º es `A7`). Por eso el módulo pasa a mayúsculas solo las letras a–z: tocar otros caracteres cambiaría esos bytes. Hoy esos caracteres se ven como en latin1 (`A¥OS` en lugar de `AÑOS`) y una Ñ escrita en el módulo se graba como latin1 (`D1`), no como la graba el sistema. Falta decidir si se convierte de y hacia CP850 al leer y grabar.
- **CSRF**: todos los formularios POST llevan `@csrf`. Borrar también es POST, con confirmación.
- **Validación antes de grabar**: la forma de cálculo se valida completa (máximo 12 líneas, cada comparación cerrada con FIN, un solo NO por bloque, operadores existentes, división por cero, comillas sin cerrar). Además se detectan referencias circulares entre auxiliares y se avisa si un concepto usa uno de código mayor, que todavía no estaría liquidado.
- **Borrados protegidos**: no se borra un operador usado en alguna fórmula, ni un concepto o auxiliar al que apunte algún operador. Tampoco se renombra un operador en uso.
- **Editor de fórmulas**: la lupa abre la lista de operadores por tipo, con búsqueda; la mano muestra qué es el operador escrito. Se pueden insertar, quitar y limpiar líneas, y la sangría muestra los bloques. Sin JavaScript se puede editar igual, escribiendo los nombres.
- **Tipografías**: se cargan de Google Fonts. Sin salida a internet se usan las fuentes del sistema y se ve correcto.

## Qué se probó y qué no

Probado en PHP 8.3 con MariaDB 10.11, sobre la copia de prueba de `milegajo`, con un banco que imita las funciones de Baradur (`tests/banco/`: `DB::select`, `DB::statement`, `view`, `redirect`, `asset`, `@csrf`, `Auth`) y un compilador Blade que, como el de Baradur, no escapa `{{ }}`:

- todas las pantallas, en escritorio y celular, sin errores de JavaScript;
- volver a grabar todas las fórmulas y todos los operadores sin cambios: tablas idénticas;
- copiar un concepto, grabar una fórmula con errores (se muestran por línea) y después corregida, borrar;
- alta, renombre y baja de un operador; intento de borrar uno en uso (se rechaza);
- revisión automática de sintaxis no compatible con PHP 5.1.6.

No se pudo probar en PHP 5.1.6, en Baradur real ni en MySQL 5.7. Antes de usarlo, recorra las pantallas en su servidor de pruebas.

Para levantar el banco de pruebas (PHP 7 o superior):

```bash
cd tests/banco
CC_DB_DSN='mysql:host=localhost;dbname=milegajo' CC_DB_USER=usuario CC_DB_PASS=clave CC_APP_URL=http://127.0.0.1:8099 php -S 127.0.0.1:8099 servidor.php
```

y abra `http://127.0.0.1:8099/login` (el banco crea una sesión de prueba).

## Pendiente de confirmar

Están marcados en `ConceptosCatalogo.php`. Los códigos de operación (FOROPE) y de condición de la evaluación automática (CONEVO) ya están confirmados.

- Letras de permanencia (CONPER) para Quincenal y Anual (se supone `Q` y `A`; en los datos solo hay `M` y `F`); marca `A` de sindicato; uso de CONWUN; marca `P` en los operadores de dato del legajo; lista completa de valores del sistema (tipo 4, que no están en ninguna tabla).
- En la base de prueba, 4 fórmulas usan operadores con «AÑOS» que el CSV exportó como «ANOS», y 2 operadores apuntan a las tablas TIR y TMP, que no vinieron en el CSV de tablas. Son problemas de la exportación, no del módulo.
