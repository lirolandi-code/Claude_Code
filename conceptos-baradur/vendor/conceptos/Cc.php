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

    /** Identificador del usuario con sesión (su nombre de usuario), en minúsculas. */
    public static function idUsuario()
    {
        if (!self::hayUsuario()) {
            return '';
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

    /** true si hay un usuario del sistema central con sesión iniciada. */
    public static function hayUsuario()
    {
        return (bool) Auth::check();
    }

    /** Nombre para mostrar del usuario con sesión. */
    public static function nombreUsuario()
    {
        if (!self::hayUsuario()) {
            return '';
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

    /** URL para salir del sistema. */
    public static function urlSalida()
    {
        return rtrim((string) config('app.url'), '/') . '/' . self::RUTA_SALIDA;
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
