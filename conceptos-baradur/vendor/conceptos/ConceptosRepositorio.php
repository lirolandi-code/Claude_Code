<?php

/**
 * Acceso a datos del Administrador de Conceptos de Cálculo.
 *
 * Todas las consultas SQL del módulo están en esta clase. Usa parámetros (?) en lugar de
 * concatenar valores; los únicos valores que se arman en el texto del SQL son enteros
 * forzados con (int) (LIMIT) y nombres de tabla que salen de una validación estricta.
 *
 * Tablas (base milegajo, charset latin1; la conexión de Baradur debe hacer SET NAMES utf8):
 *   sv_conpref0  conceptos (CONCOF='C') y auxiliares (CONCOF='X')
 *   sv_forpref0  líneas de la forma de cálculo
 *   sv_opepref0  operadores con nombre
 *   estpref0 / estpref1 / ddupref0          estructuras y diccionario de campos
 *   nr_infinite_tabpdat1 / nr_infinite_tabpdat2   tablas del sistema
 *
 * Compatible con PHP 5.1.6 y MySQL 5.7.
 */
class ConceptosRepositorio
{
    const T_CONCEPTOS = 'sv_conpref0';
    const T_FORMULAS = 'sv_forpref0';
    const T_OPERADORES = 'sv_opepref0';
    const T_ESTRUCTURAS = 'estpref0';
    const T_EST_CAMPOS = 'estpref1';
    const T_CAMPOS = 'ddupref0';
    const T_TABLAS = 'nr_infinite_tabpdat1';
    const T_ITEMS = 'nr_infinite_tabpdat2';
    const PREFIJO_ESTRUCTURA = 'sv_usrp';

    /** Columnas de sv_conpref0 con su largo (las de texto se graban rellenadas con espacios). */
    public static function columnasConcepto()
    {
        return array(
            'CONCOF' => 1, 'CONCOD' => 0, 'CONDES' => 20, 'CONTIP' => 1, 'CONASI' => 1, 'CONPER' => 1,
            'CONPTR' => 1, 'CONHIS' => 0, 'CONAGU' => 1, 'CONGAN' => 1, 'CONSIN' => 1, 'CONOBR' => 1,
            'CONTIE' => 3, 'CONTIC' => 3, 'CONOPI' => 1, 'CONTUE' => 3, 'CONTUC' => 3, 'CONOPU' => 1,
            'CONEVE' => 3, 'CONEVC' => 3, 'CONEVO' => 2, 'CONEVV' => 17, 'CONWUN' => 0,
        );
    }

    /* ---------------- infraestructura ---------------- */

    /** Ejecuta un SELECT y devuelve un array de arrays asociativos. */
    protected function filas($sql, $parametros)
    {
        $resultado = DB::select($sql, $parametros);
        $filas = array();
        if (!$resultado) {
            return $filas;
        }
        foreach ($resultado as $fila) {
            if (is_array($fila)) {
                $filas[] = $fila;
            } elseif (is_object($fila) && method_exists($fila, 'toArray')) {
                $filas[] = $fila->toArray();
            } else {
                $filas[] = get_object_vars($fila);
            }
        }
        return $filas;
    }

    protected function fila($sql, $parametros)
    {
        $filas = $this->filas($sql, $parametros);
        return count($filas) ? $filas[0] : null;
    }

    protected function valor($sql, $parametros)
    {
        $f = $this->fila($sql, $parametros);
        if (!$f) {
            return null;
        }
        $v = array_values($f);
        return $v[0];
    }

    protected function ejecutar($sql, $parametros)
    {
        return DB::statement($sql, $parametros);
    }

    /* ---------------- conceptos y auxiliares ---------------- */

    /**
     * Página del listado. $desde posiciona en un código; $buscar filtra por descripción o código.
     */
    public function listarConceptos($cof, $desde, $buscar, $pagina, $porPagina)
    {
        $where = 'CONCOF = ?';
        $par = array($cof);
        if ($desde !== '' && Cc::esEntero($desde)) {
            $where .= ' AND CONCOD >= ?';
            $par[] = (int) $desde;
        }
        if ($buscar !== '') {
            $where .= ' AND (CONDES LIKE ? OR CONCOD = ?)';
            $par[] = '%' . $buscar . '%';
            $par[] = Cc::esEntero($buscar) ? (int) $buscar : -1;
        }
        $total = (int) $this->valor('SELECT COUNT(*) FROM ' . self::T_CONCEPTOS . ' WHERE ' . $where, $par);
        $offset = max(0, ((int) $pagina - 1) * (int) $porPagina);
        $filas = $this->filas(
            'SELECT CONCOF, CONCOD, CONDES, CONTIP, CONASI, CONPER, CONPTR, CONHIS, CONAGU, CONGAN
             FROM ' . self::T_CONCEPTOS . ' WHERE ' . $where . '
             ORDER BY CONCOD LIMIT ' . (int) $offset . ', ' . (int) $porPagina,
            $par
        );
        return array('total' => $total, 'filas' => $filas);
    }

    public function concepto($cof, $cod)
    {
        return $this->fila(
            'SELECT * FROM ' . self::T_CONCEPTOS . ' WHERE CONCOF = ? AND CONCOD = ?',
            array($cof, (int) $cod)
        );
    }

    public function existeConcepto($cof, $cod)
    {
        return $this->concepto($cof, $cod) !== null;
    }

    /** Primer código libre a partir de $desde (para sugerir al crear o copiar). */
    public function codigoLibre($cof, $desde)
    {
        $usados = array();
        foreach ($this->filas('SELECT CONCOD FROM ' . self::T_CONCEPTOS . ' WHERE CONCOF = ?', array($cof)) as $f) {
            $usados[(int) $f['CONCOD']] = true;
        }
        for ($c = max(1, (int) $desde); $c <= 999; $c++) {
            if (!isset($usados[$c])) {
                return $c;
            }
        }
        return 0;
    }

    /** Graba un concepto nuevo. $datos: columna => valor (sin relleno; acá se rellena). */
    public function insertarConcepto($datos)
    {
        $cols = array();
        $marcas = array();
        $par = array();
        foreach (self::columnasConcepto() as $col => $largo) {
            $cols[] = $col;
            $marcas[] = '?';
            $par[] = $this->valorColumna($datos, $col, $largo);
        }
        return $this->ejecutar(
            'INSERT INTO ' . self::T_CONCEPTOS . ' (' . implode(', ', $cols) . ') VALUES (' . implode(', ', $marcas) . ')',
            $par
        );
    }

    /** Actualiza las columnas indicadas de un concepto existente. */
    public function actualizarConcepto($cof, $cod, $datos)
    {
        $cols = self::columnasConcepto();
        $sets = array();
        $par = array();
        foreach ($datos as $col => $v) {
            if (!isset($cols[$col]) || $col == 'CONCOF' || $col == 'CONCOD') {
                continue;
            }
            $sets[] = $col . ' = ?';
            $par[] = $this->valorColumna($datos, $col, $cols[$col]);
        }
        if (!count($sets)) {
            return true;
        }
        $par[] = $cof;
        $par[] = (int) $cod;
        return $this->ejecutar(
            'UPDATE ' . self::T_CONCEPTOS . ' SET ' . implode(', ', $sets) . ' WHERE CONCOF = ? AND CONCOD = ?',
            $par
        );
    }

    /** Borra el concepto o auxiliar y su forma de cálculo. */
    public function borrarConcepto($cof, $cod)
    {
        $this->borrarFormula($cof, $cod);
        return $this->ejecutar(
            'DELETE FROM ' . self::T_CONCEPTOS . ' WHERE CONCOF = ? AND CONCOD = ?',
            array($cof, (int) $cod)
        );
    }

    protected function valorColumna($datos, $col, $largo)
    {
        $v = isset($datos[$col]) ? $datos[$col] : '';
        if ($largo == 0) {
            return (int) $v;
        }
        return Cc::fijo($v, $largo);
    }

    /* ---------------- forma de cálculo ---------------- */

    /** Líneas de la fórmula, ordenadas. FORCOD y FORLIN son varchar: se comparan como número. */
    public function formula($cof, $cod)
    {
        return $this->filas(
            'SELECT FORLIN, FOROP1, FOROPE, FOROP2 FROM ' . self::T_FORMULAS . '
             WHERE FORCOF = ? AND FORCOD + 0 = ? ORDER BY FORLIN + 0',
            array($cof, (int) $cod)
        );
    }

    /** Cantidad de líneas de fórmula de cada código de la lista (para el listado). */
    public function cantidadLineas($cof, $codigos)
    {
        $res = array();
        if (!count($codigos)) {
            return $res;
        }
        $marcas = array();
        $par = array($cof);
        foreach ($codigos as $c) {
            $marcas[] = '?';
            $par[] = (int) $c;
        }
        $filas = $this->filas(
            'SELECT FORCOD + 0 AS cod, COUNT(*) AS n FROM ' . self::T_FORMULAS . '
             WHERE FORCOF = ? AND FORCOD + 0 IN (' . implode(', ', $marcas) . ') GROUP BY FORCOD + 0',
            $par
        );
        foreach ($filas as $f) {
            $res[(int) $f['cod']] = (int) $f['n'];
        }
        return $res;
    }

    public function borrarFormula($cof, $cod)
    {
        return $this->ejecutar(
            'DELETE FROM ' . self::T_FORMULAS . ' WHERE FORCOF = ? AND FORCOD + 0 = ?',
            array($cof, (int) $cod)
        );
    }

    /**
     * Reemplaza la fórmula completa. $lineas ya vienen en el formato de grabación
     * (array de array('op1' => , 'ope' => , 'op2' => ) con el relleno aplicado).
     * Se borra y se inserta todo en una sola sentencia INSERT (las tablas son MyISAM, sin transacciones).
     */
    public function grabarFormula($cof, $cod, $lineas)
    {
        $this->borrarFormula($cof, $cod);
        if (!count($lineas)) {
            return true;
        }
        $formatoCod = $this->formatoNumero('FORCOD', 3);
        $formatoLin = $this->formatoNumero('FORLIN', 2);
        $valores = array();
        $par = array();
        $n = 0;
        foreach ($lineas as $l) {
            $n++;
            $valores[] = '(?, ?, ?, ?, ?, ?)';
            $par[] = $cof;
            $par[] = $formatoCod ? Cc::ceros($cod, 3) : (string) (int) $cod;
            $par[] = $formatoLin ? Cc::ceros($n, 2) : (string) $n;
            $par[] = $l['op1'];
            $par[] = $l['ope'];
            $par[] = $l['op2'];
        }
        return $this->ejecutar(
            'INSERT INTO ' . self::T_FORMULAS . ' (FORCOF, FORCOD, FORLIN, FOROP1, FOROPE, FOROP2) VALUES ' . implode(', ', $valores),
            $par
        );
    }

    /**
     * Detecta si los datos existentes guardan FORCOD / FORLIN con ceros a la izquierda ('007' / '01')
     * para grabar los nuevos registros igual. Devuelve true si usan ceros.
     */
    protected function formatoNumero($columna, $largo)
    {
        static $cache = array();
        if (!isset($cache[$columna])) {
            $n = (int) $this->valor(
                'SELECT COUNT(*) FROM ' . self::T_FORMULAS . ' WHERE ' . $columna . " LIKE '0%' AND LENGTH(" . $columna . ') = ' . (int) $largo,
                array()
            );
            $cache[$columna] = $n > 0;
        }
        return $cache[$columna];
    }

    /** Todas las líneas que usan un operador (en el operador 1 o el 2). */
    public function usosDeOperador($nombre)
    {
        return $this->filas(
            'SELECT f.FORCOF, f.FORCOD + 0 AS FORCOD, f.FORLIN + 0 AS FORLIN, c.CONDES
             FROM ' . self::T_FORMULAS . ' f
             LEFT JOIN ' . self::T_CONCEPTOS . ' c ON c.CONCOF = f.FORCOF AND c.CONCOD = f.FORCOD + 0
             WHERE f.FOROP1 = ? OR f.FOROP2 = ?
             ORDER BY f.FORCOF, f.FORCOD + 0, f.FORLIN + 0',
            array($nombre, $nombre)
        );
    }

    /** Fórmulas de todos los auxiliares (para detectar referencias circulares). */
    public function formulasAuxiliares()
    {
        return $this->filas(
            'SELECT FORCOD + 0 AS FORCOD, FOROP1, FOROP2 FROM ' . self::T_FORMULAS . " WHERE FORCOF = 'X'",
            array()
        );
    }

    /* ---------------- operadores ---------------- */

    public function listarOperadores($tipo, $buscar, $pagina, $porPagina)
    {
        $where = '1 = 1';
        $par = array();
        if ($tipo !== '') {
            $where .= ' AND TRIM(OPETIP) = ?';
            $par[] = $tipo;
        }
        if ($buscar !== '') {
            $where .= ' AND (OPEOPE LIKE ? OR OPEDEF LIKE ?)';
            $par[] = '%' . $buscar . '%';
            $par[] = '%' . $buscar . '%';
        }
        $total = (int) $this->valor('SELECT COUNT(*) FROM ' . self::T_OPERADORES . ' WHERE ' . $where, $par);
        $offset = max(0, ((int) $pagina - 1) * (int) $porPagina);
        $filas = $this->filas(
            'SELECT TRIM(OPETIP) AS OPETIP, OPEOPE, OPEDEF FROM ' . self::T_OPERADORES . ' WHERE ' . $where . '
             ORDER BY OPEOPE LIMIT ' . (int) $offset . ', ' . (int) $porPagina,
            $par
        );
        return array('total' => $total, 'filas' => $filas);
    }

    /** Busca un operador por nombre (la comparación de MySQL ignora los espacios finales). */
    public function operador($nombre)
    {
        return $this->fila(
            'SELECT TRIM(OPETIP) AS OPETIP, OPEOPE, OPEDEF FROM ' . self::T_OPERADORES . ' WHERE OPEOPE = ?',
            array($nombre)
        );
    }

    /** Todos los operadores: lista de array(OPETIP, OPEOPE, OPEDEF). */
    public function todosLosOperadores()
    {
        return $this->filas('SELECT TRIM(OPETIP) AS OPETIP, OPEOPE, OPEDEF FROM ' . self::T_OPERADORES . ' ORDER BY OPEOPE', array());
    }

    public function insertarOperador($tipo, $nombre, $definicion)
    {
        return $this->ejecutar(
            'INSERT INTO ' . self::T_OPERADORES . ' (OPETIP, OPEOPE, OPEDEF) VALUES (?, ?, ?)',
            array($tipo, Cc::fijo($nombre, ConceptosCatalogo::LARGO_OPERANDO), OperadorCodec::paraGrabar($tipo, $definicion))
        );
    }

    public function actualizarOperador($nombreActual, $tipo, $nombre, $definicion)
    {
        return $this->ejecutar(
            'UPDATE ' . self::T_OPERADORES . ' SET OPETIP = ?, OPEOPE = ?, OPEDEF = ? WHERE OPEOPE = ?',
            array($tipo, Cc::fijo($nombre, ConceptosCatalogo::LARGO_OPERANDO), OperadorCodec::paraGrabar($tipo, $definicion), $nombreActual)
        );
    }

    public function borrarOperador($nombre)
    {
        return $this->ejecutar('DELETE FROM ' . self::T_OPERADORES . ' WHERE OPEOPE = ?', array($nombre));
    }

    /* ---------------- usuarios del sistema central ---------------- */

    /**
     * Nombre de la persona a partir del usuario de Equipe: sv_usrpr03 (R03X98 usuario -> R03A01
     * legajo) y sv_usrpa01 (A01A01 legajo -> A01A02 nombre), como en expedientes.
     * Si las tablas no existen o no hay datos, devuelve ''.
     */
    public function nombreDeUsuario($usuario)
    {
        try {
            $v = $this->valor(
                'SELECT a.A01A02 FROM sv_usrpr03 r JOIN sv_usrpa01 a ON a.A01A01 = r.R03A01 WHERE r.R03X98 = ?',
                array((string) $usuario)
            );
        } catch (Exception $e) {
            return '';
        }
        return $v === null ? '' : Cc::rt($v);
    }

    /* ---------------- estructuras, campos y tablas ---------------- */

    public function estructuras()
    {
        return $this->filas('SELECT ESTCES, ESTNOM, ESTCLR FROM ' . self::T_ESTRUCTURAS . ' ORDER BY ESTCES', array());
    }

    public function estructura($codigo)
    {
        return $this->fila('SELECT ESTCES, ESTNOM, ESTCLR FROM ' . self::T_ESTRUCTURAS . ' WHERE ESTCES = ?', array($codigo));
    }

    public function campo($codigo)
    {
        return $this->fila(
            'SELECT DDUCOD, DDUNOM, DDUDES, DDUFOR, DDULON, DDUDEC, DDUTAB FROM ' . self::T_CAMPOS . ' WHERE DDUCOD = ?',
            array($codigo)
        );
    }

    /**
     * Campos de una estructura. Usa estpref1 (estructura -> campos); si no tiene datos para esa
     * estructura, toma las columnas de la tabla física sv_usrp<estructura>.
     */
    public function camposDeEstructura($estructura)
    {
        $filas = $this->filas(
            'SELECT d.DDUCOD, d.DDUNOM, d.DDUDES, d.DDUFOR, d.DDULON, d.DDUDEC, d.DDUTAB
             FROM ' . self::T_EST_CAMPOS . ' e JOIN ' . self::T_CAMPOS . ' d ON d.DDUCOD = e.ESTCCA
             WHERE e.ESTCES = ? ORDER BY e.ESTSEC',
            array($estructura)
        );
        if (count($filas) || !preg_match('/^[A-Za-z0-9]{3}$/', $estructura)) {
            return $filas;
        }
        $tabla = self::PREFIJO_ESTRUCTURA . strtolower($estructura);
        $cols = $this->filas(
            'SELECT COLUMN_NAME FROM information_schema.COLUMNS
             WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? ORDER BY ORDINAL_POSITION',
            array($tabla)
        );
        $codigos = array();
        foreach ($cols as $c) {
            $nombre = strtoupper($c['COLUMN_NAME']);
            if (strlen($nombre) == 6 && substr($nombre, 0, 3) == strtoupper($estructura)) {
                $codigos[] = substr($nombre, 3, 3);
            }
        }
        if (!count($codigos)) {
            return array();
        }
        $marcas = implode(', ', array_fill(0, count($codigos), '?'));
        return $this->filas(
            'SELECT DDUCOD, DDUNOM, DDUDES, DDUFOR, DDULON, DDUDEC, DDUTAB FROM ' . self::T_CAMPOS . '
             WHERE DDUCOD IN (' . $marcas . ') ORDER BY DDUCOD',
            $codigos
        );
    }

    /** Tablas del sistema: usa la descripción de tabpdat1 si existe; si no, los códigos de tabpdat2. */
    public function tablas()
    {
        $filas = $this->filas('SELECT TABCOD, TABDES FROM ' . self::T_TABLAS . ' ORDER BY TABCOD', array());
        if (count($filas)) {
            return $filas;
        }
        return $this->filas('SELECT DISTINCT TABCOD, \'\' AS TABDES FROM ' . self::T_ITEMS . ' ORDER BY TABCOD', array());
    }

    public function tabla($codigo)
    {
        $f = $this->fila('SELECT TABCOD, TABDES FROM ' . self::T_TABLAS . ' WHERE TABCOD = ?', array($codigo));
        if ($f) {
            return $f;
        }
        $n = (int) $this->valor('SELECT COUNT(*) FROM ' . self::T_ITEMS . ' WHERE TABCOD = ?', array($codigo));
        return $n ? array('TABCOD' => $codigo, 'TABDES' => '') : null;
    }

    public function itemsDeTabla($codigo, $limite)
    {
        return $this->filas(
            'SELECT TABITE, TABNOM, TABNUM FROM ' . self::T_ITEMS . ' WHERE TABCOD = ? ORDER BY TABITE LIMIT ' . (int) $limite,
            array($codigo)
        );
    }

    public function itemDeTabla($codigo, $item)
    {
        return $this->fila(
            'SELECT TABITE, TABNOM, TABNUM FROM ' . self::T_ITEMS . ' WHERE TABCOD = ? AND TRIM(TABITE) = ?',
            array($codigo, trim((string) $item))
        );
    }
}
