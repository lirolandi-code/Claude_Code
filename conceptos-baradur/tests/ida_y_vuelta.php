<?php
/**
 * Vuelve a grabar, sin cambios, TODAS las fórmulas y TODOS los operadores con el mismo código
 * que usan las pantallas, y compara las tablas byte por byte antes y después.
 * Si el módulo graba con el formato exacto del sistema actual, no debe haber diferencias.
 *
 * ¡Escribe en la base! Úselo solo sobre una copia de prueba.
 * Uso (PHP 7 o superior, con pdo_mysql):
 *   CC_DB_DSN='mysql:host=localhost;dbname=milegajo' CC_DB_USER=u CC_DB_PASS=p php tests/ida_y_vuelta.php
 */
putenv('CC_USUARIO=prueba');
require dirname(__FILE__) . '/banco/baradur.php';

function foto($sql) { $t = ''; foreach (DB::select($sql) as $r) { $t .= $r->x . "\n"; } return $t; }

$sqlF = "SELECT CONCAT('[',FORCOF,'][',FORCOD,'][',FORLIN,'][',FOROP1,'][',FOROPE,'][',FOROP2,']') x FROM sv_forpref0 ORDER BY 1";
$sqlO = "SELECT CONCAT('[',OPEOPE,'][',OPETIP,'][',OPEDEF,']') x FROM sv_opepref0 ORDER BY 1";
$antesF = foto($sqlF);
$antesO = foto($sqlO);
$s = new ConceptosServicio();

$ok = 0; $mal = array();
foreach (DB::select('SELECT DISTINCT FORCOF, FORCOD + 0 AS c FROM sv_forpref0 ORDER BY 1, 2') as $r) {
    $res = $s->guardarFormula($r->FORCOF, $r->c, $s->formula($r->FORCOF, $r->c));
    if ($res['grabado']) { $ok++; } else { $mal[] = '  ' . $r->FORCOF . $r->c . ': ' . implode(' | ', array_merge($res['errores'], $res['generales'])); }
}
echo "Fórmulas regrabadas: $ok. No válidas: " . count($mal) . "\n" . implode("\n", $mal) . "\n";

$ok = 0; $mal = array();
foreach (DB::select('SELECT OPEOPE FROM sv_opepref0') as $r) {
    $n = rtrim($r->OPEOPE);
    $v = $s->formularioOperador($n, '');
    if ($v['tipo'] == '4') { continue; }
    $res = $s->guardarOperador($n, $v);
    if (count($res['errores'])) { $mal[] = "  $n: " . implode(' | ', $res['errores']); } else { $ok++; }
}
echo "Operadores regrabados: $ok. No válidos: " . count($mal) . "\n" . implode("\n", $mal) . "\n";

echo 'Tabla de fórmulas: ' . ($antesF === foto($sqlF) ? 'IDÉNTICA' : 'CON DIFERENCIAS') . "\n";
echo 'Tabla de operadores: ' . ($antesO === foto($sqlO) ? 'IDÉNTICA' : 'CON DIFERENCIAS') . "\n";
