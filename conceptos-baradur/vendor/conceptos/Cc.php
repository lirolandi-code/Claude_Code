<?php

/**
 * Administrador de Conceptos de Cálculo - utilidades comunes.
 *
 * Compatible con PHP 5.1.6: sin closures, sin namespaces, sin sintaxis [] para arrays,
 * sin json_*, sin DateTime y sin el operador ?:.
 *
 * IMPORTANTE (Baradur): en las vistas Blade de Baradur {{ }} NO escapa el HTML.
 * Por eso todo dato variable se imprime como {{ Cc::e($valor) }}.
 */
class Cc
{
    /**
     * Prefijo de las URL del módulo cuando se instala dentro de otro proyecto Baradur
     * (por ejemplo .../conceptos/operadores). Instalado como proyecto propio, config/conceptos.php
     * lo deja vacío y las pantallas quedan en la raíz de APP_URL.
     */
    const PREFIJO = 'conceptos';

    /** Ruta del ingreso (a donde se manda al usuario sin sesión). */
    const RUTA_INGRESO = 'login';

    /** Ruta de salida del sistema. */
    const RUTA_SALIDA = 'logout';

    /** Filas por página en los listados. */
    const POR_PAGINA = 20;

    /* ------------------------------------------------------------------
     * Escape y formatos
     * ------------------------------------------------------------------ */

    /** Escapa un valor para imprimirlo en HTML (texto o atributo). */
    public static function e($valor)
    {
        if ($valor === null) {
            return '';
        }
        return htmlspecialchars((string) $valor, ENT_QUOTES, 'UTF-8');
    }

    /** Recorta espacios a la derecha (los campos heredados del AS/400 vienen rellenados). */
    public static function rt($valor)
    {
        return rtrim((string) $valor, " \t\r\n\0");
    }

    /**
     * Devuelve el texto rellenado con espacios hasta $largo, como lo guarda el sistema heredado.
     * Si el texto es más largo, lo corta (la validación debe impedirlo antes).
     */
    public static function fijo($valor, $largo)
    {
        $valor = self::rt($valor);
        $actual = self::largo($valor);
        if ($actual > $largo) {
            // Se corta por caracteres, no por bytes, para no partir una Ñ o un acento.
            preg_match('/^.{' . (int) $largo . '}/us', $valor, $m);
            $valor = isset($m[0]) ? $m[0] : substr($valor, 0, $largo);
            $actual = $largo;
        }
        // El relleno se cuenta en caracteres: la columna es latin1 y la Ñ ocupa uno solo.
        return $valor . str_repeat(' ', $largo - $actual);
    }

    /** Código numérico con ceros a la izquierda: (7, 3) -> '007'. */
    public static function ceros($numero, $largo)
    {
        return str_pad((string) (int) $numero, $largo, '0', STR_PAD_LEFT);
    }

    /** true si el valor es un entero sin signo (admite espacios alrededor). */
    public static function esEntero($valor)
    {
        return (bool) preg_match('/^\s*\d+\s*$/', (string) $valor);
    }

    /** Largo de un texto en caracteres (los datos llegan en UTF-8 desde la conexión). */
    public static function largo($texto)
    {
        // Cuenta caracteres UTF-8 con PCRE. No se consulta si existe mb_strlen porque el
        // conversor de sintaxis de Baradur rompe esa consulta (la toma por una función anónima).
        $n = @preg_match_all('/./us', (string) $texto, $m);
        return ($n === false) ? strlen((string) $texto) : $n;
    }

    /** true si alguna fila de la lista tiene 'codigo' igual a $codigo. */
    public static function hayCodigo($lista, $codigo)
    {
        foreach ($lista as $fila) {
            if (isset($fila['codigo']) && (string) $fila['codigo'] === (string) $codigo) {
                return true;
            }
        }
        return false;
    }

    /** Pasa a mayúsculas las letras a-z y deja el resto como está. */
    public static function mayus($texto)
    {
        // Solo a-z. Los textos del sistema están grabados en CP850 dentro de columnas latin1:
        // pasar a mayúsculas otros caracteres cambiaría bytes que el sistema actual interpreta
        // distinto (por ejemplo, la Ó se guarda como E0, que en latin1 es «à», y se volvería «À»).
        return strtr((string) $texto, 'abcdefghijklmnopqrstuvwxyz', 'ABCDEFGHIJKLMNOPQRSTUVWXYZ');
    }

    /**
     * Vocales con acento y Ñ que se escriben en la pantalla -> letra sin acento (en UTF-8).
     * No incluye «à» ni «Ö»: en los textos del AS/400 son la Ó y la Í de CP850 (ver legadoCp850).
     */
    public static function acentos()
    {
        return array(
            'Á' => 'A', 'À' => 'A', 'Â' => 'A', 'Ä' => 'A', 'á' => 'A', 'â' => 'A', 'ä' => 'A',
            'É' => 'E', 'È' => 'E', 'Ê' => 'E', 'Ë' => 'E', 'é' => 'E', 'è' => 'E', 'ê' => 'E', 'ë' => 'E',
            'Í' => 'I', 'Ì' => 'I', 'Î' => 'I', 'Ï' => 'I', 'í' => 'I', 'ì' => 'I', 'î' => 'I', 'ï' => 'I',
            'Ó' => 'O', 'Ò' => 'O', 'Ô' => 'O', 'ó' => 'O', 'ò' => 'O', 'ô' => 'O', 'ö' => 'O',
            'Ú' => 'U', 'Ù' => 'U', 'Û' => 'U', 'Ü' => 'U', 'ú' => 'U', 'ù' => 'U', 'û' => 'U', 'ü' => 'U',
            'Ñ' => 'N', 'ñ' => 'N',
        );
    }

    /**
     * Letras de CP850 grabadas por el AS/400, como llegan leídas en latin1: A5 «¥» = Ñ, A4 «¤» = ñ,
     * E0 «à» = Ó, D6 «Ö» = Í, B5 «µ» = Á, 90 = É, A2 «¢» = ó, A3 «£» = ú, 81/9A = ü/Ü, 82 = é.
     * El º (A7, «§») no se toca.
     */
    public static function legadoCp850()
    {
        return array(
            '¥' => 'N', '¤' => 'N', 'à' => 'O', 'Ö' => 'I', 'µ' => 'A', '¢' => 'O', '£' => 'U',
            "\xC2\x90" => 'E', "\xC2\x82" => 'E', "\xC2\x81" => 'U', "\xC2\x9A" => 'U',
        );
    }

    /** Texto en mayúsculas, sin vocales acentuadas ni Ñ (también las del AS/400 en CP850). */
    public static function sinAcentos($texto)
    {
        $t = strtr((string) $texto, self::acentos());
        $t = strtr($t, self::legadoCp850());
        return self::mayus($t);
    }

    /**
     * Texto que carga el usuario: sin acentos ni Ñ. Si no cambió respecto de lo grabado ($anterior),
     * queda tal cual, para no tocar los textos del sistema actual que nadie editó.
     */
    public static function textoCargado($nuevo, $anterior = null)
    {
        $nuevo = trim((string) $nuevo);
        if ($anterior !== null && self::mayus($nuevo) === self::mayus(self::rt($anterior))) {
            return self::mayus($nuevo);
        }
        return self::sinAcentos($nuevo);
    }

    /* ------------------------------------------------------------------
     * Usuario del sistema central
     * ------------------------------------------------------------------ */

    /**
     * Lee un dato del usuario con sesión. Los modelos de Baradur no responden a isset() sobre
     * sus atributos, por eso se usa getAttribute() cuando existe.
     */
    public static function datoUsuario($u, $campo)
    {
        if (!is_object($u)) {
            return '';
        }
        if (method_exists($u, 'getAttribute')) {
            $v = $u->getAttribute($campo);
        } elseif (isset($u->$campo)) {
            $v = $u->$campo;
        } else {
            $v = '';
        }
        return is_scalar($v) ? trim((string) $v) : '';
    }

    /* ------------------------------------------------------------------
     * Ingreso desde el sistema central Equipe (parámetro key)
     *
     * El menú de Equipe (Java) abre la URL con ?key=BASE64, donde BASE64 codifica
     *     USUARIO*0000*USUARIO*0000*HH:MM
     * (usuario, dos campos fijos y la hora de la llamada). La clave no está firmada: cualquiera
     * que conozca el formato puede armarla. Por eso se valida todo lo que el formato permite
     * (estructura, usuario repetido, hora dentro de una ventana de minutos) y el permiso para
     * modificar sigue dependiendo de la lista de editores.
     * ------------------------------------------------------------------ */

    /** true si este proyecto ingresa con la clave de Equipe (config/conceptos.php 'ingreso' => 'clave'). */
    public static function modoClave()
    {
        return config('conceptos.ingreso') === 'clave';
    }

    /** Minutos de tolerancia entre la hora de la clave y la del servidor (0 = no se controla). */
    public static function minutosClave()
    {
        $m = config('conceptos.clave_minutos');
        return ($m === null || $m === '') ? 10 : max(0, (int) $m);
    }

    /**
     * Valida una clave de Equipe. Devuelve array('usuario' => ..., 'error' => '').
     * $ahora (minutos desde medianoche) se puede pasar para las pruebas.
     */
    public static function validarClave($clave, $ahora = null)
    {
        $res = array('usuario' => '', 'error' => '');
        // Si la URL no viene codificada, el + del Base64 llega como espacio.
        $clave = str_replace(' ', '+', trim((string) $clave));
        if ($clave === '' || strlen($clave) > 200 || !preg_match('/^[A-Za-z0-9+\/]+={0,2}$/', $clave)) {
            $res['error'] = 'La clave de ingreso no tiene un formato válido.';
            return $res;
        }
        $texto = base64_decode($clave);
        $partes = explode('*', (string) $texto);
        if (count($partes) != 5) {
            $res['error'] = 'La clave de ingreso no tiene un formato válido.';
            return $res;
        }
        $usuario = self::mayus(trim($partes[0]));
        if (!preg_match('/^[A-Z0-9_.\-]{1,30}$/', $usuario) || self::mayus(trim($partes[2])) !== $usuario) {
            $res['error'] = 'La clave de ingreso no tiene un usuario válido.';
            return $res;
        }
        // Equipe puede mandar la hora sin ceros a la izquierda: "9:05", "13:2".
        if (!preg_match('/^(\d{1,2}):(\d{1,2})$/', trim($partes[4]), $m) || (int) $m[1] > 23 || (int) $m[2] > 59) {
            $res['error'] = 'La clave de ingreso no tiene una hora válida.';
            return $res;
        }
        $tolerancia = self::minutosClave();
        if ($tolerancia > 0) {
            if ($ahora === null) {
                $ahora = ((int) date('G')) * 60 + (int) date('i');
            }
            // Con un solo dígito de minutos ("13:2") puede ser 13:02 (sin el cero) o 13:20 a 13:29
            // (cortado): vale si alguna de esas horas está dentro de la tolerancia.
            $minutos = array((int) $m[2]);
            if (strlen($m[2]) == 1) {
                for ($u = 0; $u <= 9; $u++) {
                    $minutos[] = (int) $m[2] * 10 + $u;
                }
            }
            $vale = false;
            foreach ($minutos as $mi) {
                $diferencia = abs($ahora - ((int) $m[1] * 60 + $mi));
                $diferencia = min($diferencia, 1440 - $diferencia); // por si cruza la medianoche
                if ($diferencia <= $tolerancia) {
                    $vale = true;
                    break;
                }
            }
            if (!$vale) {
                $res['error'] = 'La clave de ingreso venció. Vuelva a entrar desde el menú de Equipe.';
                return $res;
            }
        }
        $res['usuario'] = $usuario;
        return $res;
    }

    /**
     * Si la URL trae ?key=, la valida y abre (o reemplaza) la sesión. Devuelve '' o el error.
     * También toma ?tema=light|dark para que la pantalla use el mismo tema que Equipe.
     */
    public static function tomarClave()
    {
        if (isset($_GET['tema']) && in_array($_GET['tema'], array('light', 'dark'), true)) {
            $_SESSION['cc_tema'] = $_GET['tema'];
            $_SESSION['cc_tema_nuevo'] = $_GET['tema'];
        }
        if (!self::modoClave() || !isset($_GET['key']) || is_array($_GET['key'])) {
            return '';
        }
        $r = self::validarClave($_GET['key']);
        if ($r['error'] !== '') {
            unset($_SESSION['cc_usuario']);
            return $r['error'];
        }
        $anterior = isset($_SESSION['cc_usuario']['usuario']) ? $_SESSION['cc_usuario']['usuario'] : '';
        if ($anterior !== $r['usuario']) {
            // Nuevo usuario en esta sesión: id de sesión nuevo (evita fijación de sesión).
            @session_regenerate_id(true);
        }
        $repo = new ConceptosRepositorio();
        $nombre = $repo->nombreDeUsuario($r['usuario']);
        $_SESSION['cc_usuario'] = array(
            'usuario' => $r['usuario'],
            'nombre' => $nombre !== '' ? $nombre : $r['usuario'],
            'desde' => date('Y-m-d H:i:s'),
        );
        return '';
    }

    /** Cierra la sesión abierta con la clave de Equipe. */
    public static function cerrarSesion()
    {
        unset($_SESSION['cc_usuario'], $_SESSION['cc_flash']);
    }

    /** Tema recién recibido de Equipe (una sola vez) o ''. */
    public static function temaNuevo()
    {
        if (!isset($_SESSION['cc_tema_nuevo'])) {
            return '';
        }
        $t = $_SESSION['cc_tema_nuevo'];
        unset($_SESSION['cc_tema_nuevo']);
        return $t;
    }

    /** Tema de Equipe para esta sesión ('light', 'dark' o ''). */
    public static function tema()
    {
        return isset($_SESSION['cc_tema']) ? $_SESSION['cc_tema'] : '';
    }

    /** Identificador del usuario con sesión (su nombre de usuario), en minúsculas. */
    public static function idUsuario()
    {
        if (!self::hayUsuario()) {
            return '';
        }
        if (self::modoClave()) {
            return strtolower($_SESSION['cc_usuario']['usuario']);
        }
        $u = Auth::user();
        foreach (array('Usuarios', 'username', 'usuario', 'name') as $campo) {
            $v = self::datoUsuario($u, $campo);
            if ($v !== '') {
                return strtolower($v);
            }
        }
        return '';
    }

    /** true si hay un usuario con sesión: por la clave de Equipe o, dentro de otro proyecto, por Auth. */
    public static function hayUsuario()
    {
        if (self::modoClave()) {
            return isset($_SESSION['cc_usuario']['usuario']) && $_SESSION['cc_usuario']['usuario'] !== '';
        }
        return (bool) Auth::check();
    }

    /** Nombre para mostrar del usuario con sesión. */
    public static function nombreUsuario()
    {
        if (!self::hayUsuario()) {
            return '';
        }
        if (self::modoClave()) {
            return $_SESSION['cc_usuario']['nombre'];
        }
        $u = Auth::user();
        foreach (array('nombre', 'name', 'Usuarios', 'username') as $campo) {
            $v = self::datoUsuario($u, $campo);
            if ($v !== '') {
                return $v;
            }
        }
        return 'Usuario';
    }

    public static function iniciales($nombre)
    {
        $partes = preg_split('/\s+/', trim((string) $nombre));
        $ini = '';
        for ($i = 0; $i < count($partes) && strlen($ini) < 2; $i++) {
            if ($partes[$i] !== '') {
                $ini .= strtoupper(substr($partes[$i], 0, 1));
            }
        }
        return $ini;
    }

    /**
     * Permiso para modificar conceptos, auxiliares y operadores.
     * Se toma de config/conceptos.php ('editores'), que lee CONCEPTOS_EDITORES del .env:
     *   - lista de usuarios separados por coma: solo ellos modifican; el resto, solo consulta;
     *   - '*': cualquier usuario con sesión modifica;
     *   - vacío: nadie modifica (todo en modo consulta).
     * Si no existe config/conceptos.php (módulo instalado dentro de otro proyecto), modifica
     * cualquier usuario con sesión, como antes.
     */
    public static function puedeEditar()
    {
        if (!self::hayUsuario()) {
            return false;
        }
        $lista = config('conceptos.editores');
        if ($lista === null) {
            return true;
        }
        $lista = trim((string) $lista);
        if ($lista === '*') {
            return true;
        }
        $id = self::idUsuario();
        if ($id === '' || $lista === '') {
            return false;
        }
        foreach (explode(',', $lista) as $usuario) {
            if (strtolower(trim($usuario)) === $id) {
                return true;
            }
        }
        return false;
    }

    /* ------------------------------------------------------------------
     * Mensajes flash propios (no dependen del helper session())
     * ------------------------------------------------------------------ */

    public static function flash($tipo, $texto)
    {
        $_SESSION['cc_flash'] = array('tipo' => $tipo, 'texto' => $texto);
    }

    public static function tomarFlash()
    {
        if (!isset($_SESSION['cc_flash'])) {
            return null;
        }
        $f = $_SESSION['cc_flash'];
        unset($_SESSION['cc_flash']);
        return $f;
    }

    /* ------------------------------------------------------------------
     * URLs
     * ------------------------------------------------------------------ */

    /** Prefijo efectivo: el de config/conceptos.php ('prefijo') o, si no existe, PREFIJO. */
    public static function prefijo()
    {
        $p = config('conceptos.prefijo');
        if ($p === null) {
            $p = self::PREFIJO;
        }
        return trim((string) $p, '/');
    }

    /** Ruta para routes/conceptos.php: ruta('operadores') -> 'conceptos/operadores' u 'operadores'. */
    public static function ruta($ruta = '')
    {
        $partes = array();
        if (self::prefijo() !== '') {
            $partes[] = self::prefijo();
        }
        if (trim($ruta, '/') !== '') {
            $partes[] = trim($ruta, '/');
        }
        return count($partes) ? implode('/', $partes) : '/';
    }

    /** URL absoluta dentro del módulo de conceptos. Admite una query: url('?tipo=X'). */
    public static function url($ruta = '')
    {
        $base = rtrim((string) config('app.url'), '/');
        $query = '';
        $pos = strpos($ruta, '?');
        if ($pos !== false) {
            $query = substr($ruta, $pos);
            $ruta = substr($ruta, 0, $pos);
        }
        $r = self::ruta($ruta);
        return $base . ($r === '/' ? '/' : '/' . $r) . $query;
    }

    /** URL del ingreso. */
    public static function urlIngreso()
    {
        return rtrim((string) config('app.url'), '/') . '/' . self::RUTA_INGRESO;
    }

    /** URL para salir: la del módulo con la clave de Equipe; la del proyecto dentro de otro. */
    public static function urlSalida()
    {
        if (self::modoClave()) {
            return self::url('salir');
        }
        return rtrim((string) config('app.url'), '/') . '/' . self::RUTA_SALIDA;
    }

    /** Máximo de fórmulas que se recuerdan al ir de una fórmula a la de un auxiliar. */
    const MAX_RECORRIDO = 8;

    /**
     * Recorrido de fórmulas por el que se llegó a la pantalla actual (?desde=C1-X185).
     * Devuelve array de array('cof' => 'C'|'X', 'cod' => int). Si el valor no es válido, vacío.
     */
    public static function recorrido($texto = null)
    {
        if ($texto === null) {
            $texto = isset($_GET['desde']) && !is_array($_GET['desde']) ? (string) $_GET['desde'] : '';
        }
        $texto = strtoupper(trim($texto));
        $res = array();
        if ($texto === '' || !preg_match('/^[CX]\d{1,3}(-[CX]\d{1,3})*$/', $texto)) {
            return $res;
        }
        foreach (explode('-', $texto) as $paso) {
            $res[] = array('cof' => substr($paso, 0, 1), 'cod' => (int) substr($paso, 1));
        }
        if (count($res) > self::MAX_RECORRIDO) {
            $res = array_slice($res, count($res) - self::MAX_RECORRIDO);
        }
        return $res;
    }

    /** Texto del recorrido para la URL: C1-X185. */
    public static function textoRecorrido($recorrido)
    {
        $partes = array();
        foreach ($recorrido as $paso) {
            $partes[] = $paso['cof'] . (int) $paso['cod'];
        }
        return implode('-', $partes);
    }

    /**
     * Recorte del recorrido si la fórmula actual ya está en él (se volvió hacia atrás por otro
     * camino): queda lo anterior a esa aparición.
     */
    public static function recorridoHasta($recorrido, $cof, $cod)
    {
        foreach ($recorrido as $i => $paso) {
            if ($paso['cof'] == $cof && (int) $paso['cod'] == (int) $cod) {
                return array_slice($recorrido, 0, $i);
            }
        }
        return $recorrido;
    }

    /** URL de la forma de cálculo de un concepto o auxiliar, con el recorrido para volver. */
    public static function urlFormula($cof, $cod, $recorrido = array())
    {
        return self::url(self::segmento($cof) . '/' . (int) $cod . '/formula'
            . self::query(array('desde' => self::textoRecorrido($recorrido))));
    }

    /** Arma una query string a partir de un array (sin depender de http_build_query de 5.1). */
    public static function query($parametros)
    {
        $partes = array();
        foreach ($parametros as $clave => $valor) {
            if ($valor === null || $valor === '') {
                continue;
            }
            $partes[] = rawurlencode($clave) . '=' . rawurlencode((string) $valor);
        }
        return count($partes) ? '?' . implode('&', $partes) : '';
    }

    /** Segmento de URL para un concepto o auxiliar: 'C' -> 'concepto', 'X' -> 'auxiliar'. */
    public static function segmento($cof)
    {
        return $cof == 'X' ? 'auxiliar' : 'concepto';
    }

    /** 'concepto' -> 'C', 'auxiliar' -> 'X'; null si no es válido. */
    public static function cofDeSegmento($segmento)
    {
        if ($segmento == 'concepto') {
            return 'C';
        }
        if ($segmento == 'auxiliar') {
            return 'X';
        }
        return null;
    }
}
