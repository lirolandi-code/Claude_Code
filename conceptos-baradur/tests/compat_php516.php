<?php
// Uso: php tests/compat_php516.php vendor/conceptos/*.php app/http/controllers/*.php routes/*.php
// Busca construcciones posteriores a PHP 5.1.6 en los archivos dados.
$prohibidas = array('json_encode','json_decode','array_fill_keys','date_create','str_getcsv','lcfirst','array_replace','spl_autoload_register','http_response_code','password_hash','random_bytes','intdiv','mb_str_pad','array_column','hex2bin','htmlspecialchars_decode','error_get_last','memory_get_peak_usage','sys_get_temp_dir','preg_last_error','array_key_first');
foreach (array_slice($argv, 1) as $f) {
    $t = token_get_all(file_get_contents($f)); $n = count($t);
    for ($i = 0; $i < $n; $i++) {
        $x = $t[$i]; $l = is_array($x) ? $x[2] : 0; $v = is_array($x) ? $x[1] : $x; $id = is_array($x) ? $x[0] : null;
        $sig = null; for ($j = $i + 1; $j < $n; $j++) { if (!is_array($t[$j]) || !in_array($t[$j][0], array(T_WHITESPACE, T_COMMENT, T_DOC_COMMENT))) { $sig = $t[$j]; break; } }
        $ant = null; for ($j = $i - 1; $j >= 0; $j--) { if (!is_array($t[$j]) || !in_array($t[$j][0], array(T_WHITESPACE, T_COMMENT, T_DOC_COMMENT))) { $ant = $t[$j]; break; } }
        $m = null;
        if ($id === T_FUNCTION && $sig === '(') $m = 'closure';
        if ($id === T_FN) $m = 'arrow fn';
        if (in_array($id, array(T_NAMESPACE, T_USE, T_GOTO, T_TRAIT, T_YIELD, T_FINALLY, T_COALESCE, T_NULLSAFE_OBJECT_OPERATOR, T_DIR, T_START_HEREDOC, T_POW, T_ELLIPSIS, T_SPACESHIP))) $m = token_name($id);
        if ($v === '?' && $sig === ':') $m = '?:';
        if ($id === T_STATIC && is_array($sig) === false && $sig === null) {}
        if ($id === T_STATIC && is_array($sig) && $sig[0] === T_DOUBLE_COLON) $m = 'static::';
        if ($id === T_STRING && strtolower($v) === 'static' ) {}
        if ($v === '[' && $ant !== null && !(is_array($ant) && in_array($ant[0], array(T_VARIABLE, T_STRING, T_CONSTANT_ENCAPSED_STRING))) && !in_array($ant, array(']', ')', '}'))) $m = 'array []';
        if ($v === '[' && ($ant === ')' )) $m = 'f()[ ] desreferencia';
        if ($id === T_STRING && in_array(strtolower($v), $prohibidas) && $sig === '(') $m = "función $v";
        if ($id === T_CLASS && is_array($ant) && $ant[0] === T_DOUBLE_COLON) $m = '::class';
        if ($id === T_CONST && $ant !== '{' && $ant !== ';' ) {}
        if ($m) echo "$f:$l $m\n";
    }
}
