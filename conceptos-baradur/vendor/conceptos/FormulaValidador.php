<?php

/**
 * Valida y normaliza la forma de cálculo de un concepto o auxiliar (sv_forpref0).
 *
 * Cada línea tiene operador 1, operación y operador 2. Reglas (salen de la documentación y de
 * las 4.880 líneas de los datos actuales, donde se cumplen todas):
 *
 *   - Hasta 12 líneas. Las líneas vacías se descartan.
 *   - Operación aritmética (+ - x /): opera el acumulado con el operador 2; el operador 1 va vacío.
 *   - Comparación (= <> > >= < <=): compara el operador 1 con el operador 2 y abre un bloque.
 *   - NO: rama alternativa del bloque abierto (una sola por bloque). Sin operadores.
 *   - FIN: cierra el bloque abierto. Sin operadores. Toda comparación necesita su FIN.
 *   - Un operador es: una constante ('1', '0,14' o un número sin comillas), un valor del
 *     sistema (*SUMA HCA) o el nombre de un operador de sv_opepref0.
 *
 * Compatible con PHP 5.1.6.
 */
class FormulaValidador
{
    /**
     * @param array $lineas   lista de array('op1' => , 'ope' => , 'op2' => ) tal como llegan del formulario
     * @param array $operadores nombres de operador existentes (en mayúsculas, sin espacios finales) => tipo
     * @return array 'lineas' normalizadas, 'errores' (índice de línea => mensaje), 'generales', 'avisos'
     */
    public static function validar($lineas, $operadores)
    {
        $resultado = array('lineas' => array(), 'errores' => array(), 'generales' => array(), 'avisos' => array());

        // 1. Normalizar y descartar líneas vacías.
        $norm = array();
        foreach ($lineas as $l) {
            $op1 = self::normalizarOperando(isset($l['op1']) ? $l['op1'] : '');
            $op2 = self::normalizarOperando(isset($l['op2']) ? $l['op2'] : '');
            $ope = trim(isset($l['ope']) ? (string) $l['ope'] : '');
            $item2 = isset($l['item2']) && (string) $l['item2'] === '1';
            if ($op1 === '' && $op2 === '' && $ope === '') {
                continue;
            }
            $norm[] = array('op1' => $op1, 'ope' => $ope, 'op2' => $op2, 'item2' => $item2);
        }
        $resultado['lineas'] = $norm;

        if (!count($norm)) {
            $resultado['generales'][] = 'La forma de cálculo no tiene ninguna línea.';
            return $resultado;
        }
        if (count($norm) > ConceptosCatalogo::MAX_LINEAS) {
            $resultado['generales'][] = 'La forma de cálculo admite hasta ' . ConceptosCatalogo::MAX_LINEAS . ' líneas y tiene ' . count($norm) . '.';
        }

        $sistema = ConceptosCatalogo::valoresSistema(true);
        $enUso = ConceptosCatalogo::valoresSistema();
        $pila = array(); // bloques abiertos: array('linea' => i, 'tieneNo' => bool)

        foreach ($norm as $i => $l) {
            $clase = ConceptosCatalogo::claseOperacion($l['ope']);
            $msg = array();

            if ($l['ope'] === '') {
                $msg[] = 'Falta la operación.';
            } elseif ($clase === '') {
                $msg[] = 'La operación no es válida.';
            } elseif ($clase == 'arit') {
                if ($l['op1'] !== '') {
                    $msg[] = 'En una operación aritmética el operador 1 va vacío: se opera sobre el acumulado.';
                }
                if ($l['op2'] === '') {
                    $msg[] = 'Falta el operador 2.';
                }
                if ($l['ope'] == '3' && self::esCero($l['op2'])) {
                    $msg[] = 'División por cero.';
                }
            } elseif ($clase == 'comp') {
                if ($l['op1'] === '') {
                    $msg[] = 'Falta el operador 1 de la comparación.';
                }
                if ($l['op2'] === '' && !$l['item2']) {
                    $msg[] = 'Falta el operador 2 de la comparación.';
                }
                $pila[] = array('linea' => $i, 'tieneNo' => false);
            } elseif ($clase == 'no') {
                if ($l['op1'] !== '' || $l['op2'] !== '') {
                    $msg[] = 'La línea NO no lleva operadores.';
                }
                $n = count($pila);
                if ($n == 0) {
                    $msg[] = 'NO sin una comparación abierta.';
                } elseif ($pila[$n - 1]['tieneNo']) {
                    $msg[] = 'El bloque abierto en la línea ' . ($pila[$n - 1]['linea'] + 1) . ' ya tiene un NO.';
                } else {
                    $pila[$n - 1]['tieneNo'] = true;
                }
            } elseif ($clase == 'fin') {
                if ($l['op1'] !== '' || $l['op2'] !== '') {
                    $msg[] = 'La línea FIN no lleva operadores.';
                }
                if (!count($pila)) {
                    $msg[] = 'FIN sin una comparación abierta.';
                } else {
                    array_pop($pila);
                }
            }

            // Operandos.
            $ops = array('op1' => $l['op1'], 'op2' => $l['op2']);
            foreach ($ops as $cual => $op) {
                if ($op === '') {
                    continue;
                }
                $etiqueta = $cual == 'op1' ? 'operador 1' : 'operador 2';
                if (Cc::largo($op) > ConceptosCatalogo::LARGO_OPERANDO) {
                    $msg[] = 'El ' . $etiqueta . ' supera los ' . ConceptosCatalogo::LARGO_OPERANDO . ' caracteres.';
                    continue;
                }
                $tipo = self::tipoOperando($op);
                if ($tipo == 'mal') {
                    $msg[] = 'El ' . $etiqueta . ' tiene las comillas sin cerrar.';
                } elseif ($tipo == 'sist') {
                    if (!isset($sistema[$op])) {
                        $resultado['avisos'][] = 'Línea ' . ($i + 1) . ': ' . $op . ' no está en la lista de valores del sistema conocidos. Verifique que el liquidador lo reconozca.';
                    } elseif (!isset($enUso[$op])) {
                        $resultado['avisos'][] = 'Línea ' . ($i + 1) . ': ' . $op . ' es un valor del sistema en desuso: puede no devolver un valor correcto.';
                    }
                } elseif ($tipo == 'oper') {
                    $esItem = $cual == 'op2' && $clase == 'comp' && ($l['item2'] || !isset($operadores[$op]));
                    if ($esItem) {
                        // Constante sin comillas: ítem de una tabla del sistema (se guarda con 15 posiciones).
                        if (Cc::largo($op) > ConceptosCatalogo::LARGO_ITEM) {
                            $msg[] = 'Un valor de tabla tiene hasta ' . ConceptosCatalogo::LARGO_ITEM . ' caracteres.';
                        } elseif (!$l['item2']) {
                            $resultado['avisos'][] = 'Línea ' . ($i + 1) . ': «' . $op . '» no es un operador; se toma como valor de tabla (constante sin comillas).';
                        }
                        $norm[$i]['item2'] = true;
                    } elseif (!isset($operadores[$op])) {
                        $msg[] = 'El operador «' . $op . '» no existe. Créelo antes de usarlo.';
                    }
                }
            }

            if (count($msg)) {
                $resultado['errores'][$i] = implode(' ', $msg);
            }
        }
        $resultado['lineas'] = $norm;

        foreach ($pila as $b) {
            $resultado['errores'][$b['linea']] = (isset($resultado['errores'][$b['linea']]) ? $resultado['errores'][$b['linea']] . ' ' : '')
                . 'Esta comparación no tiene su FIN.';
        }
        return $resultado;
    }

    /** true si la fórmula validada no tiene errores. */
    public static function esValida($resultado)
    {
        return !count($resultado['errores']) && !count($resultado['generales']);
    }

    /**
     * Clasifica un operando ya normalizado:
     * 'vacio', 'const' (constante), 'sist' (valor del sistema), 'oper' (operador con nombre), 'mal'.
     */
    public static function tipoOperando($op)
    {
        $op = (string) $op;
        if ($op === '') {
            return 'vacio';
        }
        $c = substr($op, 0, 1);
        if ($c == "'" || $c == '"') {
            return (strlen($op) >= 2 && substr($op, -1) == $c) ? 'const' : 'mal';
        }
        if (preg_match('/^\d+([.,]\d+)?$/', $op)) {
            return 'const';
        }
        if ($c == '*') {
            return 'sist';
        }
        return 'oper';
    }

    /** Recorta y pasa a mayúsculas los nombres y valores del sistema; las constantes quedan como están. */
    public static function normalizarOperando($op)
    {
        $op = trim((string) $op);
        if ($op === '') {
            return '';
        }
        $c = substr($op, 0, 1);
        if ($c == "'" || $c == '"') {
            return $op;
        }
        return Cc::mayus($op);
    }

    /** true si el operando es la constante cero ('0', '0,00', 0). */
    protected static function esCero($op)
    {
        $v = trim((string) $op, "'\" ");
        return $v !== '' && preg_match('/^0+([.,]0+)?$/', $v);
    }

    /** Nombres de operador (tipo 'oper') usados en una lista de líneas. */
    public static function operadoresUsados($lineas)
    {
        $usados = array();
        foreach ($lineas as $l) {
            foreach (array('op1', 'op2') as $k) {
                $op = isset($l[$k]) ? self::normalizarOperando($l[$k]) : '';
                if ($op !== '' && self::tipoOperando($op) == 'oper') {
                    $usados[$op] = true;
                }
            }
        }
        return array_keys($usados);
    }
}
