<?php

class DatosService
{
    # Configuramos una conexion personalizada
    public static function getConnection($tablero = null)
    {
        $config = config('database.connections.' . config('database.default'));

        if ($tablero) {
            $datos = config('reposv.tableros.' . $tablero);
            //dd($datos);

            $config['host'] = $datos['ip'];
            $config['database'] = $datos['db'];
        }
        //dump($config);

        $driver = $config['driver'] == 'mysql' ? new PdoConnector($config) : new MysqliConnector($config);

        //dd($driver);

        return $driver;
    }


    # Agregamos datos a la query
    # Actualmente solo se usa en Avellaneda
    # Para otros organismos devolver la query directamente
    public static function processQuery(Builder $query)
    {
        /* $query = $query->addSelect(DB::raw('ma.MWAFEE, ma.MWAMAE'));

        $query = $query->leftJoin('migweba ma', 'ma.legajo', 'LIKE', 
            new Expression('(CASE WHEN CAST(BI.A01A01 AS UNSIGNED) < 900000 THEN CONCAT(LEFT(BI.A01A01, 5), "1") 
            ELSE BI.A01A01 END)')); */

        /* $query = $query->addSelect(DB::raw('nr_infinite_tabpdat2.TABNOM as SIT_CAR_DES'))
            ->addSelect(DB::raw('ma.MWAMAE'));

        $query = $query->leftJoin('nr_infinite_tabpdat2', function($q) {
                return $q->where('nr_infinite_tabpdat2.TABCOD', 'CAR')
                    ->whereColumn(new Expression('CAST(nr_infinite_tabpdat2.TABITE as UNSIGNED)'), 'BI.O10O08');
            });

        $query = $query->leftJoin('migweba ma', 'ma.legajo', '=', 'BI.A01A01'); */

        return $query;

        //Esto se dejó de usar porque Lisandro ya exporta el QRYDATOSBI con los datos
        $query = $query->addSelect(DB::raw('ma.nro_doc, ma.fecha_nacimiento, ma.dom_calle, ma.dom_nro_puerta, 
            ma.dom_piso, ma.dom_departamento, ma.dom_localidad, ma.dom_des_provincia, 
            ma.dom_codigo_postal, nr_infinite_tabpdat2.TABNOM as empresa, 
            nr_infinite_bror67web.`T08.TABNOM` as funcion, nr_infinite_usrpr72.R72B48, 
            nr_infinite_usrpr72.R72I37, nr_infinite_usrpr72.R72I38'));

        $query = $query->leftJoin(
            'migweba ma',
            'ma.legajo',
            'LIKE',
            new Expression('(CASE WHEN CAST(BI.A01A01 AS UNSIGNED) < 900000 THEN CONCAT(LEFT(BI.A01A01, 5), "1") ELSE BI.A01A01 END)')
        )
            ->leftJoin('nr_infinite_bror67web', new Expression('nr_infinite_bror67web.`T01.A01A01`'), 'ma.legajo')
            ->leftJoin('nr_infinite_usrpr72', 'nr_infinite_usrpr72.R72A01', 'ma.legajo')
            ->leftJoin('nr_infinite_tabpdat2', function ($q) {
                return $q->where('nr_infinite_tabpdat2.TABCOD', 'EMP')
                    ->whereColumn('nr_infinite_tabpdat2.TABITE', 'ma.empresa');
            });

        return $query;
    }

    public static function getPeriodos($tablero = null)
    {
        /* if (isset($_SESSION['periodos_' . $tablero])) {
            return $_SESSION['periodos_' . $tablero];
        } */

        $builder = Model::instance('DB', 'dummy')->toBase();
        $res = self::getConnection($tablero);

        $query = 'SELECT TABLE_SCHEMA, TABLE_NAME, TABLE_ROWS 
            FROM information_schema.TABLES WHERE TABLE_SCHEMA = "milegajo" 
            AND TABLE_NAME LIKE "datbi%" AND TABLE_ROWS > 0
            ORDER BY TABLE_NAME DESC';

        $res->execSQL($query, $builder, true);

        $resultado = [
            'qrydatosbi' => 'TIEMPO REAL'
        ];

        foreach ($builder->_collection as $item) {
            $resultado[$item->TABLE_NAME] = substr($item->TABLE_NAME, -2, 2) . '/20' . substr($item->TABLE_NAME, -4, 2);
        }

        $_SESSION['periodos_' . $tablero] = $resultado;

        return $resultado;
    }

    public static function getTiposPlanta($periodo, $tablero = null)
    {
        //return self::buildQuery($tablero, $periodo, 'tipo_planta', '(VACIA)', null, false);
        $titulos = config('reposv.relacion_tipo_planta');
        $datos = self::buildQuery($tablero, $periodo, 'tipo_planta', '(VACIA)', null, false);

        $res = [];
        foreach ($datos as $dato) {
            $res[] = [
                'value' => $dato == '(VACIA)' ? '' : $dato,
                'text' => $titulos[$dato] ? $titulos[$dato] : $dato
            ];
        }

        return $res;
    }

    public static function getDependencias($periodo, $tablero = null)
    {
        return self::buildQuery($tablero, $periodo, 'dependencia', '(VACIA)', 'dependencia_des');
    }

    public static function getUbicacion2($periodo, $tablero = null)
    {
        return self::buildQuery($tablero, $periodo, 'ubicacion2', '(VACIA)');
    }

    public static function getUbicacion3($periodo, $tablero = null)
    {
        return self::buildQuery($tablero, $periodo, 'ubicacion3', '(VACIA)');
    }

    public static function getSecretarias($periodo, $tablero = null)
    {
        return self::buildQuery($tablero, $periodo, 'secretaria', '(VACIA)', 'secretaria_des');
    }

    public static function getSubsecretarias($periodo, $tablero = null)
    {
        return self::buildQuery($tablero, $periodo, 'subsecretaria', '(VACIA)', 'subsecretaria_des');
    }

    public static function getDireccionesGenerales($periodo, $tablero = null)
    {
        return self::buildQuery($tablero, $periodo, 'dir_general', '(VACIA)', 'dir_general_des');
    }

    public static function getNivelesEstudio($periodo, $tablero = null)
    {
        return self::buildQuery($tablero, $periodo, 'nivel_estudio', '(VACIO)');
    }

    public static function getNivelesEstudioMayor($periodo, $tablero = null)
    {
        return array_values(config('reposv.relacion_estudio_mayor'));
    }

    public static function getGruposLiquidacion($periodo, $tablero = null)
    {
        return self::buildQuery($tablero, $periodo, 'grupo_liquidacion', '(VACIO)');
    }

    public static function getTotalAgentes($periodo, $tablero = null, $situacion = null)
    {
        $data = DB::table($periodo);

        if (isset($_SESSION['filtrar_dependencias'])) {
            $data = $data->whereIN('IDCDES', $_SESSION['filtrar_dependencias_array']);
        }

        if ($situacion == 'activo') {
            $data = $data->whereIn(config('reposv.columnas.situacion_personal'), [1, 2, 3, 4, 5, 6]);
        } elseif ($situacion == 'baja') {
            $data = $data->whereNotIn(config('reposv.columnas.situacion_personal'), [1, 2, 3, 4, 5, 6]);
        }

        return $data->whereBetween(config('reposv.columnas.antiguedad'), [0, 80])
            ->count();

        /*
        $builder = Model::instance('DB', 'dummy')->toBase();
        $res = self::getConnection($tablero);

        $query = 'SELECT COUNT(*) as total FROM ' . $periodo;

        if (isset($_SESSION['filtrar_dependencias'])) {
            $query .= " WHERE IDCDES IN (" . $_SESSION['filtrar_dependencias'] . ")";
        }

        $res->_execSQL($query, $builder, true);

        if ($builder->_collection->count() == 0) {
            return 0;
        }

        return $builder->_collection->first()->total;
        */
    }

    /**
     * Realiza la query para traer los datos de un filtro
     * 
     * @param string $tablero       La base de datos a consultar
     * @param string $periodo       La tabla a consultar
     * @param string $columna       La columna que usaremos para select distinct
     * @param string $vacio         Texto a utilizar para columnas vacías
     * @param string $columna_extra Columna para datos extra (ej: descripcion)
     * @param bool $ordenar         Especifica si se van a ordernar los resultados
     * 
     * return array 
     */
    private static function buildQuery($tablero, $periodo, $columna, $vacio, $columna_extra = null, $ordenar = true)
    {
        if (!config('reposv.filtros.' . $columna)) {
            return null;
        }

        $col_value = config('reposv.columnas.' . $columna);

        $query = 'SELECT DISTINCT ' . $col_value . ' AS nombre ';

        if ($columna_extra) {
            $col_value = config('reposv.columnas.' . $columna_extra);

            $query .= ', ' . $col_value . ' AS descripcion ';
        }

        $query .= ' FROM ' . $periodo;

        $where_usado = false;

        if (isset($_SESSION['filtrar_dependencias'])) {
            $query .= " WHERE IDCDES IN (" . $_SESSION['filtrar_dependencias'] . ")";
            $where_usado = true;
        }

        $situacion = isset($_GET['situacion_personal']) ? $_GET['situacion_personal'] : 'activo';
        if ($situacion == 'activo') {
            $query .= ($where_usado ? ' AND ' : ' WHERE ') . config('reposv.columnas.situacion_personal') . ' IN (1, 2, 3, 4, 5, 6)';
            $where_usado = true;
        } elseif ($situacion == 'baja') {
            $query .= ($where_usado ? ' AND ' : ' WHERE ') . config('reposv.columnas.situacion_personal') . ' NOT IN (1, 2, 3, 4, 5, 6)';
            $where_usado = true;
        }

        if ($ordenar) {
            $query .= ' ORDER BY nombre';
        }

        $builder = Model::instance('DB', 'dummy')->toBase();
        $res = self::getConnection($tablero);

        $res->execSQL($query, $builder, true);

        $resultado = [];

        foreach ($builder->_collection as $item) {

            if ($columna_extra) {
                $resultado[] = [
                    'value' => trim($item->nombre) == '' ? '(VACIA)' : $item->nombre,
                    'text'  => trim($item->nombre) == '' ? '(VACIA)' : $item->nombre . ' - ' . $item->descripcion
                ];
            } else {
                $resultado[] = trim($item->nombre) == '' ? $vacio : $item->nombre;
            }
        }

        return $resultado;
    }

    /**
     * Genera el array utilizado para filtrar la query
     * 
     * @param array $values  Valores que se traen del Request
     */
    public static function getArrayFromRequest($values, $tablero = null)
    {
        $resultado = [];

        foreach ($values as $val) {
            if ($val == '(VACIO)' || $val == '(VACIA)')
                $resultado[] = '';
            else
                $resultado[] = $val;
        }

        return $resultado;
    }
}
