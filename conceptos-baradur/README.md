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
vendor/conceptos/Cc.php                    utilidades: escape HTML, relleno de campos, sesión, permisos, URLs
vendor/conceptos/ConceptosCatalogo.php     TODOS los códigos (tipos, operaciones, condiciones…) en un solo lugar
vendor/conceptos/OperadorCodec.php         arma y desarma la definición codificada de cada operador (OPEDEF)
vendor/conceptos/FormulaValidador.php      reglas de la forma de cálculo (bloques, FIN, NO, operandos)
vendor/conceptos/ConceptosRepositorio.php  TODAS las consultas SQL
vendor/conceptos/ConceptosServicio.php     lógica de cada pantalla y validaciones
app/http/controllers/ConceptosController.php
routes/conceptos.php                       rutas (para instalarlo dentro de otro proyecto)
resources/views/conceptos/                 vistas Blade
storage/app/assets/conceptos/              CSS y JS (sin dependencias)
independiente/                             archivos propios del proyecto independiente (ver abajo)
tests/                                     banco de pruebas (solo para desarrollo, no se instala)
```

**Por qué las clases van en `vendor/conceptos` y no en `app`:** Baradur pasa todo lo que está en `app/` por su conversor de sintaxis, y ese conversor rompe las expresiones regulares (toma los `[...]` como arrays) y las llamadas a `function_exists`. Las clases del módulo ya están escritas para PHP 5.1.6, así que se registran en `vendor/autoload.php`, que Baradur carga sin convertir. El controlador sí va en `app/`: se verificó que la conversión no lo cambia.

## Instalación como proyecto independiente (recomendada)

Es un proyecto Baradur propio, con la misma base que la autogestión y una sesión separada. No tiene login propio: se entra desde el menú de Equipe (Java), igual que expedientes. Se arma con dos carpetas:

- `/var/www/conceptos`: el proyecto. Lleva el `vendor`, `config` y `lang` de la autogestión, más el módulo y los archivos de `independiente/www/conceptos`.
- `/var/www/html/conceptos`: la parte pública. Lleva `index.php`, `.htaccess` (de `independiente/html/conceptos`) y `assets/conceptos`. Apache sirve los assets desde acá: Baradur no los sirve.

Configuración en `/var/www/conceptos/.env` (es el de la autogestión con estos cambios, ver `.env.ejemplo`):

- `APP_URL=https://SU-SERVIDOR/conceptos`
- `DEBUG_INFO=false`: con `true`, Baradur vuelca en la consola del navegador las consultas SQL de cada página.
- `CONCEPTOS_EDITORES=usuario1,usuario2`: usuarios de Equipe que pueden **modificar**. `*` = cualquiera que entre; vacío = nadie (todos ven en modo consulta).
- `CONCEPTOS_CLAVE_MINUTOS=10`: diferencia aceptada entre la hora de la clave y la del servidor (0 = no controlar).

### Sin acentos ni Ñ

Todo lo que se escribe (descripciones, nombres de operadores, operandos y constantes de las fórmulas, valores de la evaluación automática y constantes de tabla) se graba en mayúsculas, sin vocales acentuadas ni Ñ: se reemplazan por la vocal sin acento y por N. En el navegador el cambio se ve al escribir; el servidor lo hace igual aunque no haya JavaScript (`Cc::textoCargado`).

Los textos del sistema actual tienen la Ñ, la Ó y el º en CP850 (en pantalla se ven como `¥`, `¤`, `à`, `§`). Si nadie los edita, quedan byte a byte como están, y los operadores con esos nombres se siguen reconociendo en las fórmulas. Si se editan, esas letras pasan a su equivalente (`AFILIACIàN` → `AFILIACION`, `A¥OS` → `ANOS`); el º se deja.

### Seguir una fórmula

Donde aparece un concepto o un auxiliar hay un ícono para abrir su forma de cálculo: en cada operando del editor y de «Ver completo» que apunta a uno (tipos 3 y 5 → concepto; tipo 6 y valor de tabla por código de auxiliar → auxiliar), en la mano, en la ficha y el listado de operadores, en la lupa (abre en otra pestaña para no perder lo que se edita), en el listado de conceptos y auxiliares y en «Obtener unidades según auxiliar». La URL lleva el recorrido (`?desde=C1-X185`), con el que se arman las migas («Conceptos › Concepto 1 › Forma de cálculo › Fórmula auxiliar 185 · DESCRIPCIÓN») y el botón para volver a la fórmula anterior. Se puede seguir de un auxiliar a otro (hasta 8 niveles) y el recorrido se conserva al guardar. Si hay cambios sin guardar, avisa antes de salir.

### Ingreso desde Equipe

El punto de menú abre `https://SU-SERVIDOR/conceptos/index?key=CLAVE&tema=light`. `CLAVE` es la que Equipe ya manda a expedientes: base64 de `USUARIO*0000*USUARIO*0000*HH:MM`. `Cc::validarClave` exige ese formato, el mismo usuario en las dos posiciones y una hora dentro de la ventana. Si la clave sirve, abre la sesión (`$_SESSION['cc_usuario']`, con el nombre de `sv_usrpr03`/`sv_usrpa01`) y redirige al listado. Si no, muestra «Ingrese desde Equipe» con el motivo. `tema=light|dark` se recuerda en el navegador. `Salir` cierra solo la sesión de conceptos.

A diferencia de expedientes, no se acepta `?user=`, ni una cookie, ni se toma un usuario por defecto cuando falta la clave.

**Límite:** la clave no está firmada. Quien conozca el formato puede armar una con cualquier usuario; la ventana de minutos solo evita reusar una vieja. Por eso los permisos de escritura dependen de la lista `CONCEPTOS_EDITORES`. Lo recomendable es que Equipe agregue una firma (HMAC-SHA256 con una clave compartida) y que se valide en `Cc::validarClave`.

El modo se elige en `config/conceptos.php` con `'ingreso' => 'clave'`. Sin ese valor, el módulo usa el `Auth` de Baradur del proyecto que lo contiene.

`storage/` tiene que poder escribirla Apache: Baradur guarda ahí las clases convertidas, la configuración y las vistas compiladas.

## Instalación dentro de otro proyecto Baradur

1. Copie `app`, `resources`, `storage` y `vendor/conceptos` sobre el proyecto.
2. Agregue las 6 clases a `vendor/autoload.php`, como en `independiente/www/conceptos/vendor/autoload.php`.
3. Pegue el contenido de `routes/conceptos.php` en `routes/web.php` (sin `require`: el conversor no lo admite).
4. Copie `storage/app/assets/conceptos` también a la carpeta pública del proyecto, en `assets/conceptos`.
5. Borre la caché de Baradur: `storage/framework/config/*` y `storage/framework/classes/*`.

Las pantallas quedan en `APP_URL/conceptos`. Sin `config/conceptos.php`, puede modificar cualquier usuario con sesión; para limitarlo, copie ese archivo y cambie `'prefijo' => ''` por `'prefijo' => 'conceptos'`.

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

Además, el proyecto independiente se probó con **el Baradur real de la autogestión** (mismo `vendor`), en PHP 8.3 contra la misma base, con un servidor que imita el `.htaccess` de Apache: ingreso con clave de Equipe (válida, vencida, mal formada, sin clave, usuario sin permiso de edición) y tema, todas las pantallas, la lupa y la mano, los campos dependientes, guardar sin cambios, copiar, fórmula con errores y corregida, alta y baja de operador, borrar, salir, el modo consulta (con `CONCEPTOS_EDITORES` vacío se rechaza un guardado forzado) y sin errores de JavaScript. Para que ese Baradur corra en PHP 8 hubo que tocar dos líneas de su `vendor` solo en la copia de prueba (en PHP 5.1.6 no hace falta): una constante entre comillas en `Core.php` y la línea de estado HTTP en `CoreLoader.php`.

No se pudo probar en PHP 5.1.6 ni en MySQL 5.7. Antes de usarlo, recorra las pantallas en su servidor de pruebas.

Para levantar el banco de pruebas (PHP 7 o superior):

```bash
cd tests/banco
CC_DB_DSN='mysql:host=localhost;dbname=milegajo' CC_DB_USER=usuario CC_DB_PASS=clave CC_APP_URL=http://127.0.0.1:8099 php -S 127.0.0.1:8099 servidor.php
```

y abra `http://127.0.0.1:8099/login` (el banco crea una sesión de prueba).

## Pendiente de confirmar

Están marcados en `ConceptosCatalogo.php`. Los códigos de operación (FOROPE) y de condición de la evaluación automática (CONEVO) ya están confirmados.

- Respondido por haberes: CONSIN (informes especiales), CONAGU (tope de aportes), CONWUN (auxiliar que calcula las unidades), *NO/*PR/*SI y formatos de fecha en los operadores de dato del legajo, y la lista completa de valores del sistema. *SI se graba `S`.
- En la base de prueba, 4 fórmulas usan operadores con «AÑOS» que el CSV exportó como «ANOS», y 2 operadores apuntan a las tablas TIR y TMP, que no vinieron en el CSV de tablas. Son problemas de la exportación, no del módulo.
