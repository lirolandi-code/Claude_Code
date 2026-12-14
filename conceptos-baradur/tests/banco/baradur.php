<?php
/**
 * Banco de pruebas: imita las funciones de Baradur que usa el módulo de conceptos.
 * Solo para probar en PHP 8 con MySQL/MariaDB; no se instala en el servidor.
 *
 * Variables de entorno: CC_DB_DSN, CC_DB_USER, CC_DB_PASS, CC_APP_URL, CC_USUARIO (vacío = sin sesión).
 */
error_reporting(E_ALL);
ini_set('display_errors', '1');
set_error_handler(function ($n, $s, $f, $l) { throw new ErrorException($s, 0, $n, $f, $l); });

define('CC_RAIZ', dirname(dirname(__DIR__)));

function config($clave)
{
    if ($clave == 'app.url') { return getenv('CC_APP_URL') ?: 'http://localhost:8099'; }
    // Sin CC_PREFIJO / CC_EDITORES se comporta como el módulo dentro de otro proyecto (null).
    if ($clave == 'conceptos.prefijo') { return getenv('CC_PREFIJO') === false ? null : getenv('CC_PREFIJO'); }
    if ($clave == 'conceptos.editores') { return getenv('CC_EDITORES') === false ? null : getenv('CC_EDITORES'); }
    return null;
}
function asset($ruta) { return rtrim(config('app.url'), '/') . '/' . ltrim($ruta, '/'); }
function storage_path($r = '') { return CC_RAIZ . '/storage/' . $r; }

class Respuesta { public $url; public function __construct($u) { $this->url = $u; } }
function redirect($url) { return new Respuesta($url); }

class Controller {}

class DB
{
    public static $pdo;
    public static $log = array();
    public static function pdo()
    {
        if (!self::$pdo) {
            self::$pdo = new PDO(getenv('CC_DB_DSN') ?: 'mysql:host=localhost;dbname=milegajo', getenv('CC_DB_USER') ?: 'cc', getenv('CC_DB_PASS') ?: 'cc');
            self::$pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
            self::$pdo->exec('SET NAMES utf8'); // como debe hacer la conexión de Baradur
        }
        return self::$pdo;
    }
    public static function select($sql, $par = array())
    {
        self::$log[] = $sql;
        $st = self::pdo()->prepare($sql);
        $st->execute($par);
        return $st->fetchAll(PDO::FETCH_OBJ);
    }
    public static function statement($sql, $par = array())
    {
        self::$log[] = $sql;
        $st = self::pdo()->prepare($sql);
        return $st->execute($par);
    }
}

class Auth
{
    public static function check() { return (string) getenv('CC_USUARIO') !== '' || isset($_COOKIE['cc_usuario']); }
    public static function user() { $u = new stdClass(); $u->name = getenv('CC_USUARIO') ?: (isset($_COOKIE['cc_usuario']) ? $_COOKIE['cc_usuario'] : ''); return $u; }
}

/* ---------------- Rutas ---------------- */
class Route
{
    public static $rutas = array();
    public static function get($u, $a) { self::$rutas[] = array('GET', $u, $a); return new RutaNombre(); }
    public static function post($u, $a) { self::$rutas[] = array('POST', $u, $a); return new RutaNombre(); }
    public static function despachar($metodo, $ruta)
    {
        $ruta = trim($ruta, '/');
        foreach (self::$rutas as $r) {
            if ($r[0] != $metodo) { continue; }
            $patron = '#^' . preg_replace('#\{[a-z]+\}#i', '([^/]+)', trim($r[1], '/')) . '$#';
            if (preg_match($patron, $ruta, $m)) {
                array_shift($m);
                list($clase, $met) = explode('@', $r[2]);
                $c = new $clase();
                return call_user_func_array(array($c, $met), array_map('rawurldecode', $m));
            }
        }
        return null;
    }
}
class RutaNombre { public function name($n) { return $this; } }

/* ---------------- Blade (como el de Baradur: {{ }} NO escapa) ---------------- */
function view($nombre, $datos = array()) { return Blade::render($nombre, $datos); }

class Blade
{
    public static $secciones = array();

    public static function archivo($nombre) { return CC_RAIZ . '/resources/views/' . str_replace('.', '/', $nombre) . '.blade.php'; }

    public static function render($nombre, $datos)
    {
        $php = self::compilar(file_get_contents(self::archivo($nombre)));
        $cache = sys_get_temp_dir() . '/ccblade_' . md5($nombre . $php) . '.php';
        if (!is_file($cache)) { file_put_contents($cache, $php); }
        $padre = null;
        $salida = self::ejecutar($cache, $datos, $padre);
        if ($padre !== null) {
            return self::render($padre, $datos);
        }
        return $salida;
    }

    public static function ejecutar($__archivo, $__datos, &$__padre)
    {
        extract($__datos);
        $__extiende = null;
        ob_start();
        include $__archivo;
        $s = ob_get_clean();
        $__padre = $__extiende;
        return $s;
    }

    /** Busca el paréntesis que cierra, a partir de $i (que apunta a '('). */
    protected static function cierre($s, $i)
    {
        $n = 0; $len = strlen($s); $comilla = null;
        for (; $i < $len; $i++) {
            $c = $s[$i];
            if ($comilla) { if ($c == '\\') { $i++; continue; } if ($c == $comilla) { $comilla = null; } continue; }
            if ($c == '"' || $c == "'") { $comilla = $c; continue; }
            if ($c == '(') { $n++; }
            if ($c == ')') { $n--; if ($n == 0) { return $i; } }
        }
        throw new Exception('Paréntesis sin cerrar en la vista');
    }

    public static function compilar($s)
    {
        $s = preg_replace('/\{\{--.*?--\}\}/s', '', $s);
        $s = preg_replace_callback('/\{\{\s*(.+?)\s*\}\}/s', function ($m) { return '<?php echo ' . $m[1] . '; ?>'; }, $s);
        $out = '';
        $len = strlen($s);
        $i = 0;
        while ($i < $len) {
            if ($s[$i] == '@' && preg_match('/\G@(if|elseif|foreach|for|while|include|extends|section|yield|else|endif|endforeach|endfor|endwhile|endsection|csrf)\b/', $s, $m, 0, $i)) {
                $dir = $m[1];
                $j = $i + strlen($m[0]);
                $arg = null;
                if (in_array($dir, array('if', 'elseif', 'foreach', 'for', 'while', 'include', 'extends', 'section', 'yield'))) {
                    while ($j < $len && $s[$j] == ' ') { $j++; }
                    $k = self::cierre($s, $j);
                    $arg = substr($s, $j + 1, $k - $j - 1);
                    $j = $k + 1;
                }
                switch ($dir) {
                    case 'if': $out .= '<?php if (' . $arg . '): ?>'; break;
                    case 'elseif': $out .= '<?php elseif (' . $arg . '): ?>'; break;
                    case 'else': $out .= '<?php else: ?>'; break;
                    case 'endif': $out .= '<?php endif; ?>'; break;
                    case 'foreach': $out .= '<?php foreach (' . $arg . '): ?>'; break;
                    case 'endforeach': $out .= '<?php endforeach; ?>'; break;
                    case 'for': $out .= '<?php for (' . $arg . '): ?>'; break;
                    case 'endfor': $out .= '<?php endfor; ?>'; break;
                    case 'while': $out .= '<?php while (' . $arg . '): ?>'; break;
                    case 'endwhile': $out .= '<?php endwhile; ?>'; break;
                    case 'csrf': $out .= '<input type="hidden" name="_token" value="banco">'; break;
                    case 'extends': $out .= '<?php $__extiende = ' . $arg . '; ?>'; break;
                    case 'section': $out .= '<?php ob_start(); Blade::$pila[] = ' . $arg . '; ?>'; break;
                    case 'endsection': $out .= '<?php Blade::$secciones[array_pop(Blade::$pila)] = ob_get_clean(); ?>'; break;
                    case 'yield': $out .= '<?php echo isset(Blade::$secciones[' . $arg . ']) ? Blade::$secciones[' . $arg . '] : ""; ?>'; break;
                    case 'include': $out .= '<?php echo Blade::incluir(get_defined_vars(), ' . $arg . '); ?>'; break;
                }
                $i = $j;
                continue;
            }
            $out .= $s[$i];
            $i++;
        }
        return $out;
    }

    public static $pila = array();

    public static function incluir($vars, $nombre, $extra = array())
    {
        unset($vars['__archivo'], $vars['__datos'], $vars['__padre'], $vars['__extiende']);
        $padre = null;
        $php = self::compilar(file_get_contents(self::archivo($nombre)));
        $cache = sys_get_temp_dir() . '/ccblade_' . md5($nombre . $php) . '.php';
        if (!is_file($cache)) { file_put_contents($cache, $php); }
        return self::ejecutar($cache, array_merge($vars, $extra), $padre);
    }
}

/* ---------------- Carga del módulo ---------------- */
foreach (array('Cc', 'ConceptosCatalogo', 'OperadorCodec', 'FormulaValidador', 'ConceptosRepositorio', 'ConceptosServicio') as $c) {
    require_once CC_RAIZ . '/vendor/conceptos/' . $c . '.php';
}
require_once CC_RAIZ . '/app/http/controllers/ConceptosController.php';
require CC_RAIZ . '/routes/conceptos.php';
