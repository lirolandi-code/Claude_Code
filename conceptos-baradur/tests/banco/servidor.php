<?php
/** Router para `php -S`: sirve los assets y despacha las rutas del módulo. */
$ruta = parse_url($_SERVER['REQUEST_URI'], PHP_URL_PATH);
if (strpos($ruta, '/assets/') === 0) {
    $archivo = dirname(dirname(__DIR__)) . '/storage/app' . $ruta;
    if (is_file($archivo)) {
        header('Content-Type: ' . (substr($archivo, -4) == '.css' ? 'text/css' : 'application/javascript'));
        readfile($archivo);
        return true;
    }
}
if (strpos($ruta, '/login') === 0) {
    setcookie('cc_usuario', 'Usuario de Prueba', 0, '/');
    header('Location: /conceptos');
    return true;
}
session_start();
require __DIR__ . '/baradur.php';
try {
    $r = Route::despachar($_SERVER['REQUEST_METHOD'], $ruta);
} catch (Throwable $e) {
    http_response_code(500);
    echo '<pre>' . htmlspecialchars($e->getMessage() . "\n" . $e->getFile() . ':' . $e->getLine() . "\n" . $e->getTraceAsString()) . '</pre>';
    return true;
}
if ($r === null) { http_response_code(404); echo 'No encontrado: ' . htmlspecialchars($ruta); return true; }
if ($r instanceof Respuesta) { header('Location: ' . $r->url, true, 302); return true; }
echo $r;
return true;
