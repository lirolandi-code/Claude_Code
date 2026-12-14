<?php

/**
 * Lee y arma la definición codificada de un operador (sv_opepref0.OPEDEF).
 *
 * El formato depende del tipo de operador (OPETIP):
 *
 *   1 Datos del legajo     EEE CCC M [F]   estructura, campo, toma tabla o primario (N/P/S) y formato de fecha
 *                                          O10O06N  ·  Q09E99N1 (AAMM de la fecha)
 *   2 Valores de tabla     TTT O RESTO     tabla, opción y lo que define el ítem
 *                                          SI11034 (auxiliar 034) · LIQ2"002" (constante)
 *                                          CAR3O10O08 (campo O08 de O10) · UMA4WWIMP (importe)
 *   3 Período retroactivo  CCC T PP Q A    concepto, tipo de valor, período, quincena, acumulados
 *                                          1302010N
 *   5 Conceptos            CCC T           concepto (sin ceros) y tipo de valor 1 a 9: 1002
 *   6 Auxiliares           NNN             número de auxiliar (sin ceros): 41
 *
 * Los tipos 1, 2 y 3 se guardan rellenados con espacios hasta 25 caracteres; los tipos 5 y 6,
 * sin relleno. Es lo que muestran los datos actuales y se respeta al grabar.
 *
 * Compatible con PHP 5.1.6.
 */
class OperadorCodec
{
    const WW_IMPORTE = 'WWIMP';

    /**
     * Separa la definición en partes. Devuelve un array con 'valido' => bool y las partes del tipo.
     */
    public static function decodificar($tipo, $definicion)
    {
        $tipo = trim((string) $tipo);
        $d = Cc::rt($definicion);
        $p = array('tipo' => $tipo, 'valido' => false, 'original' => $d);

        if ($tipo == '1') {
            if (preg_match('/^([A-Z0-9#]{3})([A-Z0-9#]{3})([A-Z])(\d?)$/', $d, $m)) {
                $p['estructura'] = $m[1];
                $p['campo'] = $m[2];
                $p['marca'] = $m[3];
                $p['parteFecha'] = $m[4];
                $p['valido'] = true;
            }
        } elseif ($tipo == '2') {
            if (preg_match('/^(.{3})([1-4])(.*)$/', $d, $m)) {
                $p['tabla'] = $m[1];
                $p['opcion'] = $m[2];
                $resto = $m[3];
                $p['auxiliar'] = '';
                $p['constante'] = '';
                $p['comillas'] = '"';
                $p['estructura'] = '';
                $p['campo'] = '';
                if ($m[2] == '1' && preg_match('/^\d{1,3}$/', $resto)) {
                    $p['auxiliar'] = (string) (int) $resto;
                    $p['valido'] = true;
                } elseif ($m[2] == '2' && preg_match('/^(["\'])(.*)\1$/', $resto, $c)) {
                    $p['comillas'] = $c[1];
                    $p['constante'] = $c[2];
                    $p['valido'] = true;
                } elseif ($m[2] == '3' && preg_match('/^([A-Z0-9#]{3})([A-Z0-9#]{3})$/', $resto, $c)) {
                    $p['estructura'] = $c[1];
                    $p['campo'] = $c[2];
                    $p['valido'] = true;
                } elseif ($m[2] == '4' && $resto == self::WW_IMPORTE) {
                    $p['valido'] = true;
                }
            }
        } elseif ($tipo == '3') {
            if (preg_match('/^(\d{3})([12])(\d{2})([012])([SN])$/', $d, $m)) {
                $p['concepto'] = (string) (int) $m[1];
                $p['tipoValor'] = $m[2];
                $p['periodo'] = (string) (int) $m[3];
                $p['quincena'] = $m[4];
                $p['acumulados'] = $m[5];
                $p['valido'] = true;
            }
        } elseif ($tipo == '5') {
            if (preg_match('/^(\d{1,3})([1-9])$/', $d, $m)) {
                $p['concepto'] = (string) (int) $m[1];
                $p['tipoValor'] = $m[2];
                $p['valido'] = true;
            }
        } elseif ($tipo == '6') {
            if (preg_match('/^\d{1,3}$/', $d)) {
                $p['auxiliar'] = (string) (int) $d;
                $p['valido'] = true;
            }
        }
        return $p;
    }

    /**
     * Arma la definición a partir de las partes que carga el usuario.
     * Devuelve array('definicion' => string sin relleno, 'errores' => array campo => mensaje).
     */
    public static function codificar($tipo, $partes)
    {
        $tipo = trim((string) $tipo);
        $e = array();
        $def = '';

        if ($tipo == '1') {
            $est = self::codigo3($partes, 'estructura', $e, 'Indique la estructura.');
            $cam = self::codigo3($partes, 'campo', $e, 'Indique el campo.');
            $marca = self::valor($partes, 'marca', 'N');
            $marcas = ConceptosCatalogo::marcasDatoLegajo();
            if (!isset($marcas[$marca])) {
                $e['marca'] = 'La marca no es válida.';
            }
            $parte = self::valor($partes, 'parteFecha', '');
            $partesFecha = ConceptosCatalogo::partesFecha();
            if (!isset($partesFecha[$parte])) {
                $e['parteFecha'] = 'La parte de la fecha no es válida.';
            }
            $def = $est . $cam . $marca . $parte;
        } elseif ($tipo == '2') {
            $tabla = self::codigoTabla($partes, $e);
            $opcion = self::valor($partes, 'opcion', '');
            $resto = '';
            if ($opcion == '1') {
                $aux = self::valor($partes, 'auxiliar', '');
                if (!self::numeroEntre($aux, 1, 999)) {
                    $e['auxiliar'] = 'Indique el número de auxiliar (1 a 999).';
                } else {
                    $resto = Cc::ceros($aux, 3);
                }
            } elseif ($opcion == '2') {
                $const = self::valor($partes, 'constante', '');
                $comillas = self::valor($partes, 'comillas', '"') == "'" ? "'" : '"';
                if ($const === '') {
                    $e['constante'] = 'Indique la constante.';
                } elseif (strpos($const, '"') !== false || strpos($const, "'") !== false) {
                    $e['constante'] = 'La constante no puede llevar comillas.';
                } else {
                    $resto = $comillas . $const . $comillas;
                }
            } elseif ($opcion == '3') {
                $est = self::codigo3($partes, 'estructura', $e, 'Indique la estructura.');
                $cam = self::codigo3($partes, 'campo', $e, 'Indique el campo.');
                $resto = $est . $cam;
            } elseif ($opcion == '4') {
                $resto = self::WW_IMPORTE;
            } else {
                $e['opcion'] = 'Elija cómo se establece el ítem de la tabla.';
            }
            $def = $tabla . $opcion . $resto;
        } elseif ($tipo == '3') {
            $cto = self::valor($partes, 'concepto', '');
            if (!self::numeroEntre($cto, 1, 999)) {
                $e['concepto'] = 'Indique el código de concepto (1 a 999).';
            }
            $tv = self::valor($partes, 'tipoValor', '');
            if ($tv != '1' && $tv != '2') {
                $e['tipoValor'] = 'Elija unidades o importe.';
            }
            $per = self::valor($partes, 'periodo', '');
            if (!self::numeroEntre($per, 1, ConceptosCatalogo::MAX_HISTORIA)) {
                $e['periodo'] = 'El período va de 1 a ' . ConceptosCatalogo::MAX_HISTORIA . '.';
            }
            $q = self::valor($partes, 'quincena', '0');
            if ($q != '0' && $q != '1' && $q != '2') {
                $e['quincena'] = 'La quincena es 0, 1 o 2.';
            }
            $acu = self::valor($partes, 'acumulados', 'N') == 'S' ? 'S' : 'N';
            if (!count($e)) {
                $def = Cc::ceros($cto, 3) . $tv . Cc::ceros($per, 2) . $q . $acu;
            }
        } elseif ($tipo == '5') {
            $cto = self::valor($partes, 'concepto', '');
            if (!self::numeroEntre($cto, 1, 999)) {
                $e['concepto'] = 'Indique el código de concepto (1 a 999).';
            }
            $tv = self::valor($partes, 'tipoValor', '');
            $tipos = ConceptosCatalogo::tiposValorConcepto();
            if (!isset($tipos[$tv])) {
                $e['tipoValor'] = 'Elija el tipo de valor.';
            }
            if (!count($e)) {
                $def = (string) (int) $cto . $tv;
            }
        } elseif ($tipo == '6') {
            $aux = self::valor($partes, 'auxiliar', '');
            if (!self::numeroEntre($aux, 1, 999)) {
                $e['auxiliar'] = 'Indique el número de auxiliar (1 a 999).';
            } else {
                $def = (string) (int) $aux;
            }
        } else {
            $e['tipo'] = 'Elija el tipo de operador.';
        }

        if (!count($e) && Cc::largo($def) > ConceptosCatalogo::LARGO_DEFINICION) {
            $e['definicion'] = 'La definición supera los ' . ConceptosCatalogo::LARGO_DEFINICION . ' caracteres.';
        }
        return array('definicion' => count($e) ? '' : $def, 'errores' => $e);
    }

    /** Valor para grabar en OPEDEF: tipos 1, 2 y 3 rellenados a 25; 5 y 6 sin relleno. */
    public static function paraGrabar($tipo, $definicion)
    {
        $tipo = trim((string) $tipo);
        if ($tipo == '5' || $tipo == '6') {
            return Cc::rt($definicion);
        }
        return Cc::fijo($definicion, ConceptosCatalogo::LARGO_DEFINICION);
    }

    /**
     * Describe la definición en palabras.
     * $nombres es opcional: array con 'estructura', 'campo', 'tabla', 'concepto', 'auxiliar' => descripción.
     */
    public static function describir($tipo, $definicion, $nombres = null)
    {
        $p = self::decodificar($tipo, $definicion);
        if (!$p['valido']) {
            return 'Definición no reconocida: ' . $p['original'];
        }
        if (!is_array($nombres)) {
            $nombres = array();
        }
        $tipo = $p['tipo'];

        if ($tipo == '1') {
            $txt = 'Campo ' . $p['campo'] . self::entre($nombres, 'campo') . ' de la estructura ' . $p['estructura'] . self::entre($nombres, 'estructura');
            if ($p['parteFecha'] !== '') {
                $partes = ConceptosCatalogo::partesFecha();
                $txt .= ' · ' . (isset($partes[$p['parteFecha']]) ? $partes[$p['parteFecha']] : 'parte ' . $p['parteFecha']);
            }
            if ($p['marca'] != 'N') {
                $marcas = ConceptosCatalogo::marcasDatoLegajo();
                $txt .= ' · ' . (isset($marcas[$p['marca']]) ? $marcas[$p['marca']] : 'marca ' . $p['marca']);
            }
            return $txt;
        }
        if ($tipo == '2') {
            $txt = 'Tabla ' . $p['tabla'] . self::entre($nombres, 'tabla') . ', ítem ';
            if ($p['opcion'] == '1') {
                return $txt . 'según el resultado del auxiliar ' . $p['auxiliar'] . self::entre($nombres, 'auxiliar');
            }
            if ($p['opcion'] == '2') {
                return $txt . 'constante ' . $p['constante'];
            }
            if ($p['opcion'] == '3') {
                return $txt . 'según el campo ' . $p['campo'] . self::entre($nombres, 'campo') . ' de la estructura ' . $p['estructura'];
            }
            return $txt . 'según el importe calculado hasta ese momento (se pone en cero antes de devolver el valor)';
        }
        if ($tipo == '3') {
            $tv = ConceptosCatalogo::tiposValorRetro();
            $txt = ($p['tipoValor'] == '1' ? 'Unidades' : 'Importe') . ' del concepto ' . $p['concepto'] . self::entre($nombres, 'concepto')
                . ', ' . ($p['periodo'] == '1' ? '1 período' : $p['periodo'] . ' períodos') . ' atrás';
            if ($p['quincena'] != '0') {
                $txt .= ', quincena ' . $p['quincena'];
            }
            if ($p['acumulados'] == 'S') {
                $txt .= ', valores acumulados';
            }
            return $txt;
        }
        if ($tipo == '5') {
            $tipos = ConceptosCatalogo::tiposValorConcepto();
            $t = $tipos[$p['tipoValor']];
            return 'Concepto ' . $p['concepto'] . self::entre($nombres, 'concepto') . ' · ' . $t['sigla'] . ' ' . strtolower(substr($t['nombre'], 0, 1)) . substr($t['nombre'], 1);
        }
        return 'Resultado del auxiliar ' . $p['auxiliar'] . self::entre($nombres, 'auxiliar');
    }

    /* ---------------- ayudas internas ---------------- */

    protected static function valor($partes, $clave, $porDefecto)
    {
        if (isset($partes[$clave]) && !is_array($partes[$clave])) {
            return trim((string) $partes[$clave]);
        }
        return $porDefecto;
    }

    protected static function codigo3($partes, $clave, &$errores, $mensaje)
    {
        $v = strtoupper(self::valor($partes, $clave, ''));
        if (!preg_match('/^[A-Z0-9#]{3}$/', $v)) {
            $errores[$clave] = $mensaje . ' Son 3 caracteres.';
            return '';
        }
        return $v;
    }

    /** Los códigos de tabla admiten símbolos (por ejemplo RG%), pero no espacios ni comillas. */
    protected static function codigoTabla($partes, &$errores)
    {
        $v = strtoupper(self::valor($partes, 'tabla', ''));
        if (!preg_match('/^[^\s"\']{3}$/', $v)) {
            $errores['tabla'] = 'Indique el código de tabla. Son 3 caracteres.';
            return '';
        }
        return $v;
    }

    protected static function numeroEntre($valor, $min, $max)
    {
        if (!Cc::esEntero($valor)) {
            return false;
        }
        $n = (int) $valor;
        return $n >= $min && $n <= $max;
    }

    protected static function entre($nombres, $clave)
    {
        if (isset($nombres[$clave]) && trim($nombres[$clave]) !== '') {
            return ' (' . trim($nombres[$clave]) . ')';
        }
        return '';
    }
}
