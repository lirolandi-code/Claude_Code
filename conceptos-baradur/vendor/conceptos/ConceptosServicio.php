<?php

/**
 * Lógica del Administrador de Conceptos de Cálculo: arma los datos de cada pantalla,
 * valida lo que carga el usuario y lo convierte al formato que guarda el sistema heredado.
 *
 * Compatible con PHP 5.1.6.
 */
class ConceptosServicio
{
    /** @var ConceptosRepositorio */
    protected $repo;

    public function __construct($repo = null)
    {
        $this->repo = $repo ? $repo : new ConceptosRepositorio();
    }

    /* ==================================================================
     * Datos comunes de todas las pantallas
     * ================================================================== */

    public function comun($seccion, $titulo, $migas)
    {
        $nombre = Cc::nombreUsuario();
        return array(
            'seccion' => $seccion,
            'titulo' => $titulo,
            'migas' => $migas,
            'usuario' => $nombre,
            'iniciales' => Cc::iniciales($nombre),
            'puedeEditar' => Cc::puedeEditar(),
            'flash' => Cc::tomarFlash(),
        );
    }

    /* ==================================================================
     * Listado
     * ================================================================== */

    public function listado($cof, $desde, $buscar, $pagina)
    {
        $pagina = max(1, (int) $pagina);
        $res = $this->repo->listarConceptos($cof, $desde, $buscar, $pagina, Cc::POR_PAGINA);
        $codigos = array();
        foreach ($res['filas'] as $f) {
            $codigos[] = (int) $f['CONCOD'];
        }
        $lineas = $this->repo->cantidadLineas($cof, $codigos);
        $tipos = ConceptosCatalogo::tiposConcepto();
        $asig = ConceptosCatalogo::asignaciones();

        $filas = array();
        foreach ($res['filas'] as $f) {
            $cod = (int) $f['CONCOD'];
            $tipo = trim($f['CONTIP']);
            $filas[] = array(
                'codigo' => $cod,
                'descripcion' => Cc::rt($f['CONDES']),
                'tipo' => isset($tipos[$tipo]) ? $tipos[$tipo]['sigla'] : '',
                'tipoNombre' => isset($tipos[$tipo]) ? $tipos[$tipo]['nombre'] : '',
                'asignacion' => ConceptosCatalogo::etiqueta($asig, trim($f['CONASI'])),
                'automatico' => trim($f['CONASI']) == 'A',
                'lineas' => isset($lineas[$cod]) ? $lineas[$cod] : 0,
            );
        }
        $paginas = max(1, (int) ceil($res['total'] / Cc::POR_PAGINA));
        return array(
            'cof' => $cof,
            'filas' => $filas,
            'total' => $res['total'],
            'pagina' => min($pagina, $paginas),
            'paginas' => $paginas,
            'desde' => $desde,
            'buscar' => $buscar,
        );
    }

    /* ==================================================================
     * Definición (pestaña "Definición")
     * ================================================================== */

    /** Valores del formulario de definición: los guardados o los de un concepto nuevo. */
    public function definicion($cof, $cod)
    {
        if ($cod === null) {
            return array(
                'codigo' => (string) $this->repo->codigoLibre($cof, 1),
                'descripcion' => '',
                'tipo' => '1',
                'asignacion' => 'F',
                'permanencia' => ' ',
                'impresion' => 'I',
                'historia' => '0',
                'aguinaldo' => 'N',
                'ganancias' => 'N',
            );
        }
        $c = $this->repo->concepto($cof, $cod);
        if (!$c) {
            return null;
        }
        return array(
            'codigo' => (string) (int) $c['CONCOD'],
            'descripcion' => Cc::rt($c['CONDES']),
            'tipo' => trim($c['CONTIP']),
            'asignacion' => trim($c['CONASI']),
            'permanencia' => trim($c['CONPER']) === '' ? ' ' : trim($c['CONPER']),
            'impresion' => trim($c['CONPTR']),
            'historia' => (string) (int) $c['CONHIS'],
            'aguinaldo' => trim($c['CONAGU']) == 'S' ? 'S' : 'N',
            'ganancias' => trim($c['CONGAN']) == 'S' ? 'S' : 'N',
        );
    }

    /** Encabezado de las pantallas de un concepto o auxiliar ya existente. */
    public function cabecera($cof, $cod)
    {
        $c = $this->repo->concepto($cof, $cod);
        if (!$c) {
            return null;
        }
        return array(
            'cof' => $cof,
            'codigo' => (int) $c['CONCOD'],
            'descripcion' => Cc::rt($c['CONDES']),
            'automatico' => trim($c['CONASI']) == 'A',
            'esAuxiliar' => $cof == 'X',
        );
    }

    /**
     * Crea o actualiza la definición. $cod = null para crear.
     * Devuelve array('errores' => array, 'codigo' => int).
     */
    public function guardarDefinicion($cof, $cod, $v)
    {
        $e = array();
        $nuevo = $cod === null;
        $codigo = $nuevo ? trim($v['codigo']) : (string) (int) $cod;

        if ($nuevo) {
            if (!Cc::esEntero($codigo) || (int) $codigo < 1 || (int) $codigo > 999) {
                $e['codigo'] = 'El código es un número de 1 a 999.';
            } elseif ($this->repo->existeConcepto($cof, (int) $codigo)) {
                $e['codigo'] = ($cof == 'X' ? 'Ya existe el auxiliar ' : 'Ya existe el concepto ') . (int) $codigo . '.';
            }
        }

        // Sin acentos ni Ñ; si no se cambió, queda como está grabada.
        $grabado = $nuevo ? null : $this->repo->concepto($cof, (int) $cod);
        $desc = Cc::textoCargado($v['descripcion'], $grabado ? $grabado['CONDES'] : null);
        if ($desc === '') {
            $e['descripcion'] = 'Escriba la descripción.';
        } elseif (Cc::largo($desc) > 20) {
            $e['descripcion'] = 'La descripción tiene hasta 20 caracteres.';
        }

        $datos = array('CONDES' => $desc);

        if ($cof == 'C') {
            $this->validarCodigo($v, 'tipo', ConceptosCatalogo::tiposConcepto(), 'Elija el tipo de concepto.', $e);
            $this->validarCodigo($v, 'asignacion', ConceptosCatalogo::asignaciones(), 'Elija el tipo de asignación.', $e);
            $per = isset($v['permanencia']) && trim($v['permanencia']) !== '' ? trim($v['permanencia']) : ' ';
            $pers = ConceptosCatalogo::permanencias();
            if (!isset($pers[$per])) {
                $e['permanencia'] = 'La permanencia no es válida.';
            }
            $this->validarCodigo($v, 'impresion', ConceptosCatalogo::modosImpresion(), 'Elija el modo de impresión.', $e);
            $his = isset($v['historia']) ? trim($v['historia']) : '';
            if (!Cc::esEntero($his) || (int) $his > ConceptosCatalogo::MAX_HISTORIA) {
                $e['historia'] = 'Los períodos retroactivos van de 0 a ' . ConceptosCatalogo::MAX_HISTORIA . '.';
            }
            $datos['CONTIP'] = trim($v['tipo']);
            $datos['CONASI'] = trim($v['asignacion']);
            $datos['CONPER'] = $per;
            $datos['CONPTR'] = trim($v['impresion']);
            $datos['CONHIS'] = (int) $his;
            $datos['CONAGU'] = isset($v['aguinaldo']) && $v['aguinaldo'] == 'S' ? 'S' : 'N';
            $datos['CONGAN'] = isset($v['ganancias']) && $v['ganancias'] == 'S' ? 'S' : 'N';
        }

        if (count($e)) {
            return array('errores' => $e, 'codigo' => (int) $codigo);
        }

        if ($nuevo) {
            $base = array(
                'CONCOF' => $cof, 'CONCOD' => (int) $codigo, 'CONTIP' => '', 'CONASI' => '', 'CONPER' => '',
                'CONPTR' => 'N', 'CONHIS' => 0, 'CONAGU' => 'N', 'CONGAN' => 'N', 'CONSIN' => 'N', 'CONOBR' => 'N',
                'CONWUN' => 0,
            );
            $this->repo->insertarConcepto(array_merge($base, $datos));
        } else {
            $this->repo->actualizarConcepto($cof, (int) $codigo, $datos);
        }
        return array('errores' => array(), 'codigo' => (int) $codigo);
    }

    /* ==================================================================
     * Atributos (informes especiales, obra social, auxiliar de unidades y transferencias)
     * ================================================================== */

    public function atributos($cod)
    {
        $c = $this->repo->concepto('C', $cod);
        if (!$c) {
            return null;
        }
        return array(
            'sindicato' => trim($c['CONSIN']) === '' ? 'N' : trim($c['CONSIN']),
            'obraSocial' => trim($c['CONOBR']) === '' ? 'N' : trim($c['CONOBR']),
            'impEstructura' => trim($c['CONTIE']),
            'impCampo' => trim($c['CONTIC']),
            'impOperacion' => trim($c['CONOPI']),
            'uniEstructura' => trim($c['CONTUE']),
            'uniCampo' => trim($c['CONTUC']),
            'uniOperacion' => trim($c['CONOPU']),
            'conceptoAsociado' => (int) $c['CONWUN'] ? (string) (int) $c['CONWUN'] : '',
        );
    }

    public function guardarAtributos($cod, $v)
    {
        $e = array();
        $this->validarCodigo($v, 'sindicato', ConceptosCatalogo::marcasSindicato(), 'Elija una opción.', $e);
        $this->validarCodigo($v, 'obraSocial', ConceptosCatalogo::marcasObraSocial(), 'Elija una opción.', $e);
        $imp = $this->validarTransferencia($v, 'imp', $e);
        $uni = $this->validarTransferencia($v, 'uni', $e);

        $asoc = isset($v['conceptoAsociado']) ? trim($v['conceptoAsociado']) : '';
        // CONWUN: auxiliar que calcula las unidades del concepto. [confirmado por haberes]
        if ($asoc !== '' && (!Cc::esEntero($asoc) || (int) $asoc > 999)) {
            $e['conceptoAsociado'] = 'Indique un número de auxiliar de 1 a 999, o déjelo vacío.';
        } elseif ($asoc !== '' && (int) $asoc > 0 && !$this->repo->existeConcepto('X', (int) $asoc)) {
            $e['conceptoAsociado'] = 'No existe el auxiliar ' . (int) $asoc . '.';
        }

        if (count($e)) {
            return $e;
        }
        $this->repo->actualizarConcepto('C', $cod, array(
            'CONSIN' => trim($v['sindicato']),
            'CONOBR' => trim($v['obraSocial']),
            'CONTIE' => $imp['estructura'], 'CONTIC' => $imp['campo'], 'CONOPI' => $imp['operacion'],
            'CONTUE' => $uni['estructura'], 'CONTUC' => $uni['campo'], 'CONOPU' => $uni['operacion'],
            'CONWUN' => (int) $asoc,
        ));
        return array();
    }

    /** Valida una transferencia (importe o unidades): estructura, campo y operación, o las tres vacías. */
    protected function validarTransferencia($v, $prefijo, &$e)
    {
        $est = isset($v[$prefijo . 'Estructura']) ? strtoupper(trim($v[$prefijo . 'Estructura'])) : '';
        $cam = isset($v[$prefijo . 'Campo']) ? strtoupper(trim($v[$prefijo . 'Campo'])) : '';
        $ope = isset($v[$prefijo . 'Operacion']) ? trim($v[$prefijo . 'Operacion']) : '';
        if ($est === '' && $cam === '' && $ope === '') {
            return array('estructura' => '', 'campo' => '', 'operacion' => '');
        }
        $this->validarEstructuraCampo($est, $cam, $prefijo . 'Estructura', $prefijo . 'Campo', $e);
        $ops = ConceptosCatalogo::operacionesTransferencia();
        if (!isset($ops[$ope])) {
            $e[$prefijo . 'Operacion'] = 'Elija la operación.';
        }
        if (!isset($e[$prefijo . 'Campo']) && !isset($e[$prefijo . 'Estructura'])) {
            $campo = $this->repo->campo($cam);
            if ($campo && (int) $campo['DDUFOR'] != 1) {
                $e[$prefijo . 'Campo'] = 'El campo tiene que ser numérico.';
            }
        }
        return array('estructura' => $est, 'campo' => $cam, 'operacion' => $ope);
    }

    /* ==================================================================
     * Evaluación automática
     * ================================================================== */

    public function evaluacion($cod)
    {
        $c = $this->repo->concepto('C', $cod);
        if (!$c) {
            return null;
        }
        $valor = Cc::rt($c['CONEVV']);
        $inner = $valor;
        if (preg_match('/^(["\'])(.*)\1$/', $valor, $m)) {
            $inner = $m[2];
        }
        return array(
            'estructura' => trim($c['CONEVE']),
            'campo' => trim($c['CONEVC']),
            'condicion' => trim($c['CONEVO']),
            'valor' => $inner,
            'automatico' => trim($c['CONASI']) == 'A',
        );
    }

    public function guardarEvaluacion($cod, $v)
    {
        $e = array();
        $est = strtoupper(trim($v['estructura']));
        $cam = strtoupper(trim($v['campo']));
        $cond = trim($v['condicion']);
        $valor = trim($v['valor']);
        if ($valor !== '') {
            $actual = $this->evaluacion($cod);
            $valor = Cc::textoCargado($valor, $actual ? $actual['valor'] : null);
        }

        if ($est === '' && $cam === '' && $valor === '') {
            $c = $this->repo->concepto('C', $cod);
            if ($c && trim($c['CONASI']) == 'A') {
                $e['estructura'] = 'Un concepto de asignación automática necesita la condición de ejecución.';
                return $e;
            }
            $this->repo->actualizarConcepto('C', $cod, array('CONEVE' => '', 'CONEVC' => '', 'CONEVO' => '', 'CONEVV' => ''));
            return array();
        }

        $this->validarEstructuraCampo($est, $cam, 'estructura', 'campo', $e);
        $conds = ConceptosCatalogo::condicionesEvaluacion();
        if (!isset($conds[$cond])) {
            $e['condicion'] = 'Elija la condición.';
        }
        if ($valor === '') {
            $e['valor'] = 'Indique el valor contra el que se compara.';
        } elseif (strpos($valor, '"') !== false || strpos($valor, "'") !== false) {
            $e['valor'] = 'Escriba el valor sin comillas.';
        }

        $guardado = '';
        if (!count($e)) {
            // Numérico con comilla simple ('3'); alfanumérico con comilla doble ("S"), como en los datos actuales.
            $campo = $this->repo->campo($cam);
            $comilla = ($campo && (int) $campo['DDUFOR'] == 2) ? '"' : "'";
            $guardado = $comilla . $valor . $comilla;
            if (Cc::largo($guardado) > 17) {
                $e['valor'] = 'El valor tiene hasta 15 caracteres.';
            }
        }
        if (count($e)) {
            return $e;
        }
        $this->repo->actualizarConcepto('C', $cod, array('CONEVE' => $est, 'CONEVC' => $cam, 'CONEVO' => $cond, 'CONEVV' => $guardado));
        return array();
    }

    /* ==================================================================
     * Forma de cálculo
     * ================================================================== */

    /** Líneas para el editor (sin el relleno de espacios). */
    public function formula($cof, $cod)
    {
        $lineas = array();
        foreach ($this->repo->formula($cof, $cod) as $f) {
            $lineas[] = array(
                'op1' => Cc::rt($f['FOROP1']),
                'ope' => trim($f['FOROPE']),
                'op2' => Cc::rt($f['FOROP2']),
                // Un valor de tabla sin comillas se guarda con 15 posiciones (TABITE); el resto, con 17.
                'item2' => Cc::largo($f['FOROP2']) == ConceptosCatalogo::LARGO_ITEM ? '1' : '',
            );
        }
        return $lineas;
    }

    /** Mapa nombre de operador (mayúsculas, sin espacios finales) => array(tipo, definición). */
    public function mapaOperadores()
    {
        $mapa = array();
        foreach ($this->repo->todosLosOperadores() as $o) {
            $mapa[Cc::mayus(Cc::rt($o['OPEOPE']))] = array('tipo' => trim($o['OPETIP']), 'definicion' => Cc::rt($o['OPEDEF']));
        }
        return $mapa;
    }

    /**
     * Saca acentos y Ñ de los operandos escritos a mano. No toca los que ya estaban en la fórmula
     * ni los nombres de operadores existentes (algunos del sistema actual tienen la Ñ en CP850).
     */
    protected function operandosSinAcentos($cof, $cod, $lineas, $mapa)
    {
        $conocidos = array();
        foreach ($this->formula($cof, $cod) as $l) {
            $conocidos[Cc::mayus(trim($l['op1']))] = true;
            $conocidos[Cc::mayus(trim($l['op2']))] = true;
        }
        foreach ($lineas as $i => $l) {
            foreach (array('op1', 'op2') as $k) {
                if (!isset($l[$k])) {
                    continue;
                }
                $op = trim((string) $l[$k]);
                $clave = Cc::mayus($op);
                if ($op === '' || isset($conocidos[$clave]) || isset($mapa[$clave])) {
                    continue;
                }
                // Las constantes entre comillas conservan las comillas: solo cambian las letras.
                $lineas[$i][$k] = strtr(strtr($op, Cc::acentos()), Cc::legadoCp850());
            }
        }
        return $lineas;
    }

    /**
     * Valida y graba la fórmula. Devuelve el resultado del validador más 'grabado' => bool.
     */
    public function guardarFormula($cof, $cod, $lineasEntrada)
    {
        $mapa = $this->mapaOperadores();
        $lineasEntrada = $this->operandosSinAcentos($cof, $cod, $lineasEntrada, $mapa);
        $tipos = array();
        foreach ($mapa as $n => $o) {
            $tipos[$n] = $o['tipo'];
        }
        $res = FormulaValidador::validar($lineasEntrada, $tipos);
        $res['grabado'] = false;

        if (FormulaValidador::esValida($res)) {
            if ($cof == 'X') {
                $ciclo = $this->cicloDeAuxiliares((int) $cod, $res['lineas'], $mapa);
                if ($ciclo !== '') {
                    $res['generales'][] = 'Referencia circular entre auxiliares: ' . $ciclo . '. Un auxiliar no puede terminar llamándose a sí mismo.';
                }
            } else {
                foreach ($this->conceptosPosteriores((int) $cod, $res['lineas'], $mapa) as $aviso) {
                    $res['avisos'][] = $aviso;
                }
            }
        }

        if (!FormulaValidador::esValida($res)) {
            return $res;
        }

        $this->repo->grabarFormula($cof, (int) $cod, $this->paraGrabar($res['lineas']));
        $res['grabado'] = true;
        return $res;
    }

    /** Convierte las líneas validadas al formato de sv_forpref0 (con el relleno del sistema heredado). */
    public function paraGrabar($lineas)
    {
        $salida = array();
        foreach ($lineas as $l) {
            $op2 = $l['op2'];
            if (!empty($l['item2'])) {
                $op2 = Cc::fijo($op2, ConceptosCatalogo::LARGO_ITEM);
            } elseif ($op2 === '' || !preg_match('/^\d+$/', $op2)) {
                // Un número sin comillas se guarda sin relleno, como en los datos actuales; el resto, con 17.
                $op2 = Cc::fijo($op2, ConceptosCatalogo::LARGO_OPERANDO);
            }
            $salida[] = array(
                'op1' => Cc::fijo($l['op1'], ConceptosCatalogo::LARGO_OPERANDO),
                'ope' => (string) $l['ope'],
                'op2' => $op2,
            );
        }
        return $salida;
    }

    /**
     * Busca una referencia circular entre auxiliares si el auxiliar $cod pasa a tener $lineas.
     * Un auxiliar depende de otro cuando usa un operador de tipo 6 (auxiliar) o de tipo 2 con
     * opción 1 (tabla por auxiliar). Devuelve el ciclo como texto ('12 → 40 → 12') o ''.
     */
    public function cicloDeAuxiliares($cod, $lineas, $mapa)
    {
        $grafo = array();
        foreach ($this->repo->formulasAuxiliares() as $f) {
            $a = (int) $f['FORCOD'];
            if ($a == $cod) {
                continue;
            }
            foreach (array($f['FOROP1'], $f['FOROP2']) as $op) {
                $dest = $this->auxiliarDeOperando($op, $mapa);
                if ($dest) {
                    $grafo[$a][$dest] = true;
                }
            }
        }
        foreach ($lineas as $l) {
            foreach (array($l['op1'], $l['op2']) as $op) {
                $dest = $this->auxiliarDeOperando($op, $mapa);
                if ($dest) {
                    $grafo[$cod][$dest] = true;
                }
            }
        }
        // Búsqueda en profundidad desde $cod.
        $camino = array($cod);
        $visitados = array();
        $ciclo = $this->buscarCiclo($cod, $cod, $grafo, $camino, $visitados);
        return $ciclo ? implode(' → ', $ciclo) : '';
    }

    protected function buscarCiclo($origen, $actual, $grafo, $camino, &$visitados)
    {
        if (!isset($grafo[$actual])) {
            return null;
        }
        foreach (array_keys($grafo[$actual]) as $sig) {
            if ($sig == $origen) {
                $camino[] = $sig;
                return $camino;
            }
            if (isset($visitados[$sig])) {
                continue;
            }
            $visitados[$sig] = true;
            $c = $camino;
            $c[] = $sig;
            $r = $this->buscarCiclo($origen, $sig, $grafo, $c, $visitados);
            if ($r) {
                return $r;
            }
        }
        return null;
    }

    /**
     * Concepto o auxiliar cuya fórmula se puede ver desde un operador:
     * tipos 3 y 5 -> concepto; tipo 6 y tipo 2 por código de auxiliar -> auxiliar.
     * Devuelve array('cof' => 'C'|'X', 'cod' => int, 'texto' => 'Ver la fórmula del ...') o null.
     */
    public function destinoDeOperador($tipo, $definicion)
    {
        $tipo = trim((string) $tipo);
        $p = OperadorCodec::decodificar($tipo, $definicion);
        if (!$p['valido']) {
            return null;
        }
        $cof = '';
        $cod = 0;
        if ($tipo == '3' || $tipo == '5') {
            $cof = 'C';
            $cod = (int) $p['concepto'];
        } elseif ($tipo == '6' || ($tipo == '2' && $p['opcion'] == '1')) {
            $cof = 'X';
            $cod = (int) $p['auxiliar'];
        }
        if ($cod <= 0) {
            return null;
        }
        return array('cof' => $cof, 'cod' => $cod,
            'texto' => 'Ver la fórmula del ' . ($cof == 'X' ? 'auxiliar ' : 'concepto ') . $cod);
    }

    /** Lo mismo, a partir del nombre de un operando de una fórmula. */
    public function destinoDeOperando($op, $mapa)
    {
        $n = Cc::mayus(Cc::rt($op));
        if ($n === '' || !isset($mapa[$n])) {
            return null;
        }
        return $this->destinoDeOperador($mapa[$n]['tipo'], $mapa[$n]['definicion']);
    }

    /** Número de auxiliar al que apunta un operando (tipo 6 o tipo 2 opción 1), o 0. */
    public function auxiliarDeOperando($op, $mapa)
    {
        $n = Cc::mayus(Cc::rt($op));
        if ($n === '' || !isset($mapa[$n])) {
            return 0;
        }
        $o = $mapa[$n];
        if ($o['tipo'] == '6') {
            $p = OperadorCodec::decodificar('6', $o['definicion']);
            return $p['valido'] ? (int) $p['auxiliar'] : 0;
        }
        if ($o['tipo'] == '2') {
            $p = OperadorCodec::decodificar('2', $o['definicion']);
            return ($p['valido'] && $p['opcion'] == '1') ? (int) $p['auxiliar'] : 0;
        }
        return 0;
    }

    /**
     * Avisa si un concepto usa el resultado de un concepto de código mayor o igual: los conceptos se
     * calculan en orden de código, así que ese valor todavía no estaría calculado (salvo que sea a propósito).
     */
    protected function conceptosPosteriores($cod, $lineas, $mapa)
    {
        $avisos = array();
        foreach ($lineas as $i => $l) {
            foreach (array($l['op1'], $l['op2']) as $op) {
                $n = Cc::mayus(Cc::rt($op));
                if ($n === '' || !isset($mapa[$n]) || $mapa[$n]['tipo'] != '5') {
                    continue;
                }
                $p = OperadorCodec::decodificar('5', $mapa[$n]['definicion']);
                if ($p['valido'] && (int) $p['concepto'] >= $cod) {
                    $avisos[] = 'Línea ' . ($i + 1) . ': «' . $n . '» toma el concepto ' . $p['concepto']
                        . ', que se calcula después de este (los conceptos se resuelven en orden de código).';
                }
            }
        }
        return $avisos;
    }

    /* ==================================================================
     * Vista completa, copia y borrado
     * ================================================================== */

    /** Todo lo de un concepto o auxiliar, en palabras, para la vista de solo lectura. */
    public function resumen($cof, $cod)
    {
        $cab = $this->cabecera($cof, $cod);
        if (!$cab) {
            return null;
        }
        $mapa = $this->mapaOperadores();
        $lineas = array();
        $nivel = 0;
        foreach ($this->formula($cof, $cod) as $l) {
            $clase = ConceptosCatalogo::claseOperacion($l['ope']);
            if ($clase == 'fin' || $clase == 'no') {
                $nivel = max(0, $nivel - 1);
            }
            $lineas[] = array(
                'nivel' => $nivel,
                'op1' => $l['op1'],
                'op2' => $l['op2'],
                'simbolo' => ConceptosCatalogo::simboloOperacion($l['ope']),
                'clase' => $clase,
                'item2' => $l['item2'] == '1',
                'ayuda1' => $this->ayudaOperando($l['op1'], $mapa),
                'ayuda2' => $l['item2'] == '1' ? 'Valor de tabla' : $this->ayudaOperando($l['op2'], $mapa),
                'dest1' => $this->destinoDeOperando($l['op1'], $mapa),
                'dest2' => $l['item2'] == '1' ? null : $this->destinoDeOperando($l['op2'], $mapa),
            );
            if ($clase == 'comp' || $clase == 'no') {
                $nivel++;
            }
        }
        $datos = array('cabecera' => $cab, 'lineas' => $lineas, 'definicion' => null, 'atributos' => null, 'evaluacion' => null);
        if ($cof == 'C') {
            $datos['definicion'] = $this->definicion('C', $cod);
            $datos['atributos'] = $this->atributos($cod);
            $datos['evaluacion'] = $this->evaluacion($cod);
        }
        $datos['usadoPor'] = $this->operadoresQueApuntan($cof, (int) $cod);
        return $datos;
    }

    /** Texto corto que explica un operando (tooltip en la vista de solo lectura). */
    public function ayudaOperando($op, $mapa)
    {
        $tipo = FormulaValidador::tipoOperando($op);
        if ($tipo == 'const') {
            return 'Constante';
        }
        if ($tipo == 'sist') {
            $s = ConceptosCatalogo::valoresSistema(true);
            return isset($s[$op]) ? 'Valor del sistema: ' . $s[$op] : 'Valor del sistema';
        }
        if ($tipo == 'oper') {
            $n = Cc::mayus($op);
            if (!isset($mapa[$n])) {
                return 'Operador inexistente';
            }
            $tipos = ConceptosCatalogo::tiposOperador();
            return $tipos[$mapa[$n]['tipo']] . ': ' . OperadorCodec::describir($mapa[$n]['tipo'], $mapa[$n]['definicion']);
        }
        return '';
    }

    /**
     * Operadores que apuntan a un concepto (tipos 3 y 5) o a un auxiliar (tipo 6 y tipo 2 por auxiliar).
     * Devuelve lista de array('nombre', 'tipo', 'descripcion').
     */
    public function operadoresQueApuntan($cof, $cod)
    {
        $res = array();
        foreach ($this->repo->todosLosOperadores() as $o) {
            $tipo = trim($o['OPETIP']);
            $p = OperadorCodec::decodificar($tipo, $o['OPEDEF']);
            if (!$p['valido']) {
                continue;
            }
            $apunta = false;
            if ($cof == 'C' && ($tipo == '3' || $tipo == '5')) {
                $apunta = (int) $p['concepto'] == $cod;
            } elseif ($cof == 'X' && $tipo == '6') {
                $apunta = (int) $p['auxiliar'] == $cod;
            } elseif ($cof == 'X' && $tipo == '2' && $p['opcion'] == '1') {
                $apunta = (int) $p['auxiliar'] == $cod;
            }
            if ($apunta) {
                $res[] = array(
                    'nombre' => Cc::rt($o['OPEOPE']),
                    'tipo' => $tipo,
                    'descripcion' => OperadorCodec::describir($tipo, $o['OPEDEF']),
                );
            }
        }
        return $res;
    }

    /** Borra un concepto o auxiliar si ningún operador lo usa. Devuelve '' o el motivo del rechazo. */
    public function borrar($cof, $cod)
    {
        if (!$this->repo->existeConcepto($cof, $cod)) {
            return 'No existe.';
        }
        $usos = $this->operadoresQueApuntan($cof, (int) $cod);
        if (count($usos)) {
            $nombres = array();
            foreach ($usos as $u) {
                $nombres[] = $u['nombre'];
            }
            return 'No se puede borrar porque lo usan ' . count($usos) . ' operadores: ' . implode(', ', array_slice($nombres, 0, 6))
                . (count($nombres) > 6 ? '…' : '') . '. Borre o cambie esos operadores primero.';
        }
        $this->repo->borrarConcepto($cof, (int) $cod);
        return '';
    }

    /** Copia la definición y la forma de cálculo a un código nuevo. Devuelve los errores. */
    public function copiar($cof, $cod, $v)
    {
        $e = array();
        $origen = $this->repo->concepto($cof, $cod);
        if (!$origen) {
            return array('codigo' => 'No existe el original.');
        }
        $nuevo = trim($v['codigo']);
        if (!Cc::esEntero($nuevo) || (int) $nuevo < 1 || (int) $nuevo > 999) {
            $e['codigo'] = 'El código es un número de 1 a 999.';
        } elseif ($this->repo->existeConcepto($cof, (int) $nuevo)) {
            $e['codigo'] = 'Ese código ya existe.';
        }
        $desc = Cc::textoCargado($v['descripcion'], $origen['CONDES']);
        if ($desc === '') {
            $e['descripcion'] = 'Escriba la descripción.';
        } elseif (Cc::largo($desc) > 20) {
            $e['descripcion'] = 'La descripción tiene hasta 20 caracteres.';
        }
        if (count($e)) {
            return $e;
        }
        $datos = array();
        foreach (ConceptosRepositorio::columnasConcepto() as $col => $largo) {
            $datos[$col] = isset($origen[$col]) ? $origen[$col] : '';
        }
        $datos['CONCOD'] = (int) $nuevo;
        $datos['CONDES'] = $desc;
        $this->repo->insertarConcepto($datos);

        $lineas = array();
        foreach ($this->repo->formula($cof, $cod) as $f) {
            $lineas[] = array('op1' => $f['FOROP1'], 'ope' => trim($f['FOROPE']), 'op2' => $f['FOROP2']);
        }
        $this->repo->grabarFormula($cof, (int) $nuevo, $lineas);
        return array();
    }

    /* ==================================================================
     * Operadores
     * ================================================================== */

    public function listadoOperadores($tipo, $buscar, $pagina, $porPagina)
    {
        $pagina = max(1, (int) $pagina);
        $res = $this->repo->listarOperadores($tipo, $buscar, $pagina, $porPagina);
        $tipos = ConceptosCatalogo::tiposOperador();
        $filas = array();
        foreach ($res['filas'] as $o) {
            $t = trim($o['OPETIP']);
            $filas[] = array(
                'nombre' => Cc::rt($o['OPEOPE']),
                'tipo' => $t,
                'tipoNombre' => isset($tipos[$t]) ? $tipos[$t] : $t,
                'definicion' => Cc::rt($o['OPEDEF']),
                'descripcion' => OperadorCodec::describir($t, $o['OPEDEF']),
                'destino' => $this->destinoDeOperador($t, $o['OPEDEF']),
            );
        }
        $paginas = max(1, (int) ceil($res['total'] / $porPagina));
        return array('filas' => $filas, 'total' => $res['total'], 'pagina' => min($pagina, $paginas), 'paginas' => $paginas);
    }

    /** Detalle de un operador: partes, descripción con nombres y dónde se usa. */
    public function operador($nombre)
    {
        $o = $this->repo->operador($nombre);
        if (!$o) {
            return null;
        }
        $tipo = trim($o['OPETIP']);
        $p = OperadorCodec::decodificar($tipo, $o['OPEDEF']);
        $tipos = ConceptosCatalogo::tiposOperador();
        return array(
            'nombre' => Cc::rt($o['OPEOPE']),
            'tipo' => $tipo,
            'tipoNombre' => isset($tipos[$tipo]) ? $tipos[$tipo] : $tipo,
            'definicion' => Cc::rt($o['OPEDEF']),
            'partes' => $p,
            'descripcion' => OperadorCodec::describir($tipo, $o['OPEDEF'], $this->nombresDe($p)),
            'detalle' => $this->detalleOperador($p),
            'destino' => $this->destinoDeOperador($tipo, $o['OPEDEF']),
            'usos' => $this->repo->usosDeOperador($nombre),
        );
    }

    /** Busca las descripciones de lo que referencia un operador (estructura, campo, tabla, concepto, auxiliar). */
    protected function nombresDe($p)
    {
        $n = array();
        if (!$p['valido']) {
            return $n;
        }
        if (!empty($p['estructura'])) {
            $e = $this->repo->estructura($p['estructura']);
            $n['estructura'] = $e ? Cc::rt($e['ESTNOM']) : '';
        }
        if (!empty($p['campo'])) {
            $c = $this->repo->campo($p['campo']);
            $n['campo'] = $c ? Cc::rt($c['DDUNOM']) : '';
        }
        if (!empty($p['tabla'])) {
            $t = $this->repo->tabla($p['tabla']);
            $n['tabla'] = $t ? Cc::rt($t['TABDES']) : '';
        }
        if (!empty($p['concepto'])) {
            $c = $this->repo->concepto('C', (int) $p['concepto']);
            $n['concepto'] = $c ? Cc::rt($c['CONDES']) : 'no existe';
        }
        if (!empty($p['auxiliar'])) {
            $a = $this->repo->concepto('X', (int) $p['auxiliar']);
            $n['auxiliar'] = $a ? Cc::rt($a['CONDES']) : 'no existe';
        }
        return $n;
    }

    /** Filas "etiqueta => valor" para mostrar la definición como en la pantalla "Trabajar con operadores". */
    protected function detalleOperador($p)
    {
        $d = array();
        if (!$p['valido']) {
            return array('Definición' => $p['original']);
        }
        $nombres = $this->nombresDe($p);
        if ($p['tipo'] == '1') {
            $partes = ConceptosCatalogo::partesFecha();
            $d['Estructura'] = $this->conNombre($p['estructura'], $nombres, 'estructura');
            $d['Campo'] = $this->conNombre($p['campo'], $nombres, 'campo');
            if ($p['parteFecha'] !== '') {
                $d['Formato de la fecha'] = isset($partes[$p['parteFecha']]) ? $partes[$p['parteFecha']] : $p['parteFecha'];
            }
            $marcas = ConceptosCatalogo::marcasDatoLegajo();
            $d['Toma tabla o primario'] = isset($marcas[$p['marca']]) ? $marcas[$p['marca']] : $p['marca'];
        } elseif ($p['tipo'] == '2') {
            $ops = ConceptosCatalogo::opcionesTabla();
            $d['Código de tabla'] = $this->conNombre($p['tabla'], $nombres, 'tabla');
            $d['Opción para el ítem'] = $ops[$p['opcion']];
            if ($p['opcion'] == '1') {
                $d['Código de auxiliar'] = $this->conNombre($p['auxiliar'], $nombres, 'auxiliar');
            } elseif ($p['opcion'] == '2') {
                $d['Constante'] = $p['constante'];
                $item = $this->repo->itemDeTabla($p['tabla'], $p['constante']);
                if ($item) {
                    $d['Valor actual en la tabla'] = Cc::rt($item['TABNOM']) . ' · ' . $item['TABNUM'];
                }
            } elseif ($p['opcion'] == '3') {
                $d['Campo/estructura'] = $p['estructura'] . $p['campo'] . (isset($nombres['campo']) && $nombres['campo'] !== '' ? ' (' . $nombres['campo'] . ')' : '');
            } else {
                $d['Por importe concepto'] = 'Sí';
            }
        } elseif ($p['tipo'] == '3') {
            $tv = ConceptosCatalogo::tiposValorRetro();
            $d['Código de concepto'] = $this->conNombre($p['concepto'], $nombres, 'concepto');
            $d['Tipo de valor'] = $tv[$p['tipoValor']];
            $d['Período'] = Cc::ceros($p['periodo'], 2);
            $d['Quincena'] = $p['quincena'];
            $d['Obtiene valores acumulados'] = $p['acumulados'] == 'S' ? 'Sí' : 'No';
        } elseif ($p['tipo'] == '5') {
            $tv = ConceptosCatalogo::tiposValorConcepto();
            $d['Código de concepto'] = $this->conNombre($p['concepto'], $nombres, 'concepto');
            $d['Tipo de valor'] = $tv[$p['tipoValor']]['sigla'] . ' · ' . $tv[$p['tipoValor']]['nombre'];
        } elseif ($p['tipo'] == '6') {
            $d['Código de auxiliar'] = $this->conNombre($p['auxiliar'], $nombres, 'auxiliar');
        }
        return $d;
    }

    public function conNombre($valor, $nombres, $clave)
    {
        if (isset($nombres[$clave]) && $nombres[$clave] !== '') {
            return $valor . ' · ' . $nombres[$clave];
        }
        return (string) $valor;
    }

    /** Valores del formulario de operador (vacío para uno nuevo). */
    public function formularioOperador($nombre, $tipo)
    {
        $v = array(
            'nombre' => '', 'tipo' => $tipo,
            'estructura' => '', 'campo' => '', 'marca' => 'N', 'parteFecha' => '',
            'tabla' => '', 'opcion' => '2', 'auxiliar' => '', 'constante' => '', 'comillas' => '"',
            'concepto' => '', 'tipoValor' => '2', 'periodo' => '1', 'quincena' => '0', 'acumulados' => 'N',
            'concepto5' => '', 'tipoValor5' => '2', 'auxiliar6' => '',
        );
        if ($nombre === null) {
            return $v;
        }
        $o = $this->repo->operador($nombre);
        if (!$o) {
            return null;
        }
        $v['nombre'] = Cc::rt($o['OPEOPE']);
        $v['tipo'] = trim($o['OPETIP']);
        $p = OperadorCodec::decodificar($v['tipo'], $o['OPEDEF']);
        foreach ($p as $k => $valor) {
            if (isset($v[$k]) && $k != 'tipo') {
                $v[$k] = $valor;
            }
        }
        if ($v['tipo'] == '5') {
            $v['concepto5'] = $v['concepto'];
            $v['tipoValor5'] = $v['tipoValor'];
        } elseif ($v['tipo'] == '6') {
            $v['auxiliar6'] = $v['auxiliar'];
        }
        return $v;
    }

    /**
     * Crea ($nombreActual = null) o modifica un operador.
     * Devuelve array('errores' => array, 'avisos' => array, 'nombre' => string).
     */
    public function guardarOperador($nombreActual, $v)
    {
        $e = array();
        $avisos = array();
        $nombre = Cc::textoCargado(isset($v['nombre']) ? $v['nombre'] : '', $nombreActual);
        $tipo = trim(isset($v['tipo']) ? $v['tipo'] : '');

        if ($nombre === '') {
            $e['nombre'] = 'Escriba el nombre del operador.';
        } elseif (Cc::largo($nombre) > ConceptosCatalogo::LARGO_OPERANDO) {
            $e['nombre'] = 'El nombre tiene hasta ' . ConceptosCatalogo::LARGO_OPERANDO . ' caracteres.';
        } elseif (FormulaValidador::tipoOperando($nombre) != 'oper') {
            $e['nombre'] = 'El nombre no puede empezar con * ni con comillas, ni ser solo un número: se confundiría con un valor del sistema o una constante.';
        } else {
            $existente = $this->repo->operador($nombre);
            $mismo = $nombreActual !== null && Cc::mayus(Cc::rt($nombreActual)) == $nombre;
            if ($existente && !$mismo) {
                $e['nombre'] = 'Ya existe un operador con ese nombre.';
            }
            if ($nombreActual !== null && !$mismo && count($this->repo->usosDeOperador($nombreActual))) {
                $e['nombre'] = 'No se puede cambiar el nombre: el operador se usa en fórmulas. Cree uno nuevo con el nombre que quiere.';
            }
        }

        $tipos = ConceptosCatalogo::tiposOperadorEditables();
        if (!isset($tipos[$tipo])) {
            $e['tipo'] = 'Elija el tipo de operador.';
            return array('errores' => $e, 'avisos' => $avisos, 'nombre' => $nombre);
        }

        // En el formulario, los tipos 5 y 6 usan sus propios nombres de campo (para no chocar con los
        // del tipo 3 y del tipo 2 cuando se ven todos los grupos sin JavaScript).
        if ($tipo == '5') {
            $v['concepto'] = isset($v['concepto5']) ? $v['concepto5'] : '';
            $v['tipoValor'] = isset($v['tipoValor5']) ? $v['tipoValor5'] : '';
        } elseif ($tipo == '6') {
            $v['auxiliar'] = isset($v['auxiliar6']) ? $v['auxiliar6'] : '';
        }
        if (isset($v['constante']) && trim($v['constante']) !== '') {
            $anterior = null;
            if ($nombreActual !== null) {
                $o = $this->repo->operador($nombreActual);
                $pa = $o ? OperadorCodec::decodificar(trim($o['OPETIP']), $o['OPEDEF']) : null;
                $anterior = ($pa && isset($pa['constante'])) ? $pa['constante'] : null;
            }
            $v['constante'] = Cc::textoCargado($v['constante'], $anterior);
        }
        $cod = OperadorCodec::codificar($tipo, $v);
        foreach ($cod['errores'] as $k => $m) {
            $e[$k] = $m;
        }

        // Verificaciones contra el diccionario y la base.
        if (!count($cod['errores'])) {
            $p = OperadorCodec::decodificar($tipo, $cod['definicion']);
            if ($tipo == '1' || ($tipo == '2' && $p['opcion'] == '3')) {
                $this->validarEstructuraCampo($p['estructura'], $p['campo'], 'estructura', 'campo', $e);
                if (!isset($e['campo']) && $tipo == '1' && $p['parteFecha'] !== '') {
                    $c = $this->repo->campo($p['campo']);
                    if ($c && (int) $c['DDUFOR'] != 3) {
                        $e['parteFecha'] = 'Solo se puede tomar una parte de un campo de tipo fecha.';
                    }
                }
            }
            if ($tipo == '2' && !$this->repo->tabla($p['tabla'])) {
                $e['tabla'] = 'No existe la tabla ' . $p['tabla'] . '.';
            }
            if ($tipo == '2' && $p['opcion'] == '2' && !isset($e['tabla']) && !$this->repo->itemDeTabla($p['tabla'], $p['constante'])) {
                $avisos[] = 'La tabla ' . $p['tabla'] . ' no tiene el ítem ' . $p['constante'] . ' (por ahora).';
            }
            if (($tipo == '3' || $tipo == '5') && !$this->repo->existeConcepto('C', (int) $p['concepto'])) {
                $avisos[] = 'El concepto ' . $p['concepto'] . ' todavía no existe.';
            }
            if (($tipo == '6' || ($tipo == '2' && $p['opcion'] == '1')) && !$this->repo->existeConcepto('X', (int) $p['auxiliar'])) {
                $avisos[] = 'El auxiliar ' . $p['auxiliar'] . ' todavía no existe.';
            }
        }

        if (count($e)) {
            return array('errores' => $e, 'avisos' => array(), 'nombre' => $nombre);
        }
        if ($nombreActual === null) {
            $this->repo->insertarOperador($tipo, $nombre, $cod['definicion']);
        } else {
            $this->repo->actualizarOperador($nombreActual, $tipo, $nombre, $cod['definicion']);
        }
        return array('errores' => array(), 'avisos' => $avisos, 'nombre' => $nombre);
    }

    /** Borra un operador si ninguna fórmula lo usa. Devuelve '' o el motivo del rechazo. */
    public function borrarOperador($nombre)
    {
        if (!$this->repo->operador($nombre)) {
            return 'No existe el operador.';
        }
        $usos = $this->repo->usosDeOperador($nombre);
        if (count($usos)) {
            return 'No se puede borrar: se usa en ' . count($usos) . (count($usos) == 1 ? ' línea' : ' líneas') . ' de fórmulas.';
        }
        $this->repo->borrarOperador($nombre);
        return '';
    }

    /* ==================================================================
     * Diccionario (selectores)
     * ================================================================== */

    public function estructuras()
    {
        $res = array();
        foreach ($this->repo->estructuras() as $e) {
            $res[] = array('codigo' => trim($e['ESTCES']), 'nombre' => Cc::rt($e['ESTNOM']));
        }
        return $res;
    }

    public function campos($estructura)
    {
        $res = array();
        $estructura = strtoupper(trim((string) $estructura));
        if (!preg_match('/^[A-Z0-9#]{3}$/', $estructura)) {
            return $res;
        }
        $formatos = array(1 => 'numérico', 2 => 'alfanumérico', 3 => 'fecha');
        foreach ($this->repo->camposDeEstructura($estructura) as $c) {
            $f = (int) $c['DDUFOR'];
            $res[] = array(
                'codigo' => trim($c['DDUCOD']),
                'nombre' => Cc::rt($c['DDUNOM']),
                'formato' => isset($formatos[$f]) ? $formatos[$f] : '',
                'tabla' => trim($c['DDUTAB']),
            );
        }
        return $res;
    }

    public function tablas()
    {
        $res = array();
        foreach ($this->repo->tablas() as $t) {
            $res[] = array('codigo' => Cc::rt($t['TABCOD']), 'nombre' => Cc::rt($t['TABDES']));
        }
        return $res;
    }

    public function itemsDeTabla($tabla)
    {
        $res = array();
        foreach ($this->repo->itemsDeTabla(trim((string) $tabla), 500) as $i) {
            $item = Cc::rt($i['TABITE']);
            // Los ítems numéricos se guardan con ceros a la izquierda hasta 15 posiciones.
            $mostrar = preg_match('/^0+\d+$/', $item) ? ltrim($item, '0') : $item;
            $res[] = array('item' => $item, 'mostrar' => $mostrar, 'nombre' => Cc::rt($i['TABNOM']), 'numero' => $i['TABNUM']);
        }
        return $res;
    }

    /* ==================================================================
     * Ayudas de validación
     * ================================================================== */

    protected function validarCodigo($v, $clave, $lista, $mensaje, &$e)
    {
        $valor = isset($v[$clave]) ? trim((string) $v[$clave]) : '';
        if (!isset($lista[$valor])) {
            $e[$clave] = $mensaje;
        }
    }

    /** Verifica que la estructura exista y que el campo sea de esa estructura. */
    protected function validarEstructuraCampo($est, $cam, $claveEst, $claveCam, &$e)
    {
        if (!preg_match('/^[A-Z0-9#]{3}$/', $est) || !$this->repo->estructura($est)) {
            $e[$claveEst] = 'Elija una estructura existente.';
            return;
        }
        if (!preg_match('/^[A-Z0-9#]{3}$/', $cam)) {
            $e[$claveCam] = 'Elija el campo.';
            return;
        }
        $campos = $this->repo->camposDeEstructura($est);
        if (count($campos)) {
            foreach ($campos as $c) {
                if (trim($c['DDUCOD']) == $cam) {
                    return;
                }
            }
            $e[$claveCam] = 'El campo ' . $cam . ' no pertenece a la estructura ' . $est . '.';
        } elseif (!$this->repo->campo($cam)) {
            $e[$claveCam] = 'No existe el campo ' . $cam . ' en el diccionario.';
        }
    }
}
