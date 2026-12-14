<?php

/**
 * Catálogo de códigos del Administrador de Conceptos de Cálculo.
 *
 * Todos los códigos internos del sistema heredado están en esta clase. Si alguno resulta
 * distinto en el sistema actual, se corrige acá y el resto del módulo sigue funcionando.
 *
 * Marcas en los comentarios:
 *   [confirmado] sale de la documentación o de una correspondencia exacta en los datos.
 *   [a confirmar] se dedujo del uso en las fórmulas existentes; validar con el sistema actual.
 *
 * Compatible con PHP 5.1.6.
 */
class ConceptosCatalogo
{
    /* ------------------------------------------------------------------
     * Definición del concepto (sv_conpref0)
     * ------------------------------------------------------------------ */

    /** CONTIP. [confirmado] Ojo: no sigue el orden del combo de la pantalla actual. */
    public static function tiposConcepto()
    {
        return array(
            '1' => array('sigla' => '*HCA', 'nombre' => 'Haberes con aporte'),
            '2' => array('sigla' => '*HSA', 'nombre' => 'Haberes sin aporte'),
            '3' => array('sigla' => '*ASG', 'nombre' => 'Asignaciones familiares'),
            '4' => array('sigla' => '*RET', 'nombre' => 'Retenciones'),
            '5' => array('sigla' => '*APP', 'nombre' => 'Aportes patronales'),
            '6' => array('sigla' => '*OTS', 'nombre' => 'Otros'),
            '7' => array('sigla' => '*DED', 'nombre' => 'Deducciones'),
        );
    }

    /** CONASI. [confirmado] */
    public static function asignaciones()
    {
        return array(
            'F' => 'Asignación fija',
            'V' => 'Asignación variable',
            'A' => 'Asignación automática',
        );
    }

    /**
     * CONPER: permanencia. [confirmado por el usuario] Q quincenal, M mensual, A anual, F fija.
     * En los datos solo aparecen M y F (las más usadas) y vacío.
     */
    public static function permanencias()
    {
        return array(
            ' ' => 'Sin permanencia',
            'Q' => 'Quincenal',
            'M' => 'Mensual',
            'A' => 'Anual',
            'F' => 'Fija',
        );
    }

    /** CONPTR. [confirmado] */
    public static function modosImpresion()
    {
        return array(
            'I' => 'Solo importe',
            'A' => 'Unidades e importe',
            'N' => 'No se imprime',
        );
    }

    /**
     * CONSIN: se usa en informes especiales. [confirmado por haberes] Se guarda 'N' (no) o 'A' (sí);
     * el nombre de la columna viene de cuando se usaba para los listados de sindicatos.
     */
    public static function marcasSindicato()
    {
        return array(
            'N' => 'No',
            'A' => 'Sí',
        );
    }

    /** CONOBR. */
    public static function marcasObraSocial()
    {
        return array(
            'N' => 'No',
            'S' => 'Sí',
        );
    }

    /** CONOPI / CONOPU: operación de la transferencia a la base de datos. [confirmado] */
    public static function operacionesTransferencia()
    {
        return array(
            '+' => 'Suma al campo (+)',
            '-' => 'Resta del campo (-)',
            '=' => 'Reemplaza el campo (=)',
        );
    }

    /** Cantidad máxima de períodos retroactivos (CONHIS). */
    const MAX_HISTORIA = 24;

    /**
     * CONEVO: condición de la evaluación automática. [confirmado por el usuario]
     * No usa los mismos códigos que FOROPE.
     */
    public static function condicionesEvaluacion()
    {
        return array(
            '00' => '= Igual',
            '01' => '<> Distinto',
            '05' => '> Mayor',
            '02' => '>= Mayor o igual',
            '04' => '< Menor',
            '03' => '<= Menor o igual',
        );
    }

    /* ------------------------------------------------------------------
     * Fórmulas (sv_forpref0)
     * ------------------------------------------------------------------ */

    /** Cantidad máxima de líneas de una fórmula. [confirmado] */
    const MAX_LINEAS = 12;

    /** Largo de los operandos FOROP1 / FOROP2 y del nombre de operador OPEOPE. [confirmado] */
    const LARGO_OPERANDO = 17;

    /**
     * Largo de un valor de tabla usado como constante sin comillas en una comparación
     * (por ejemplo COBRA CTO133 = N). Se guarda rellenado a 15, el largo de TABITE. [confirmado por datos]
     */
    const LARGO_ITEM = 15;

    /**
     * FOROPE: código de operación.
     * clase: 'arit' (opera sobre el acumulado), 'comp' (abre un bloque), 'no', 'fin'.
     * Todos confirmados por el usuario (1 a 12).
     */
    public static function operaciones()
    {
        return array(
            '1' => array('simbolo' => '+', 'clase' => 'arit', 'nombre' => 'Suma'),
            '2' => array('simbolo' => '-', 'clase' => 'arit', 'nombre' => 'Resta'),
            '4' => array('simbolo' => 'x', 'clase' => 'arit', 'nombre' => 'Multiplica'),
            '3' => array('simbolo' => '/', 'clase' => 'arit', 'nombre' => 'Divide'),
            '5' => array('simbolo' => '=', 'clase' => 'comp', 'nombre' => 'Si es igual'),
            '10' => array('simbolo' => '<>', 'clase' => 'comp', 'nombre' => 'Si es distinto'),
            '6' => array('simbolo' => '>', 'clase' => 'comp', 'nombre' => 'Si es mayor'),
            '11' => array('simbolo' => '>=', 'clase' => 'comp', 'nombre' => 'Si es mayor o igual'),
            '7' => array('simbolo' => '<', 'clase' => 'comp', 'nombre' => 'Si es menor'),
            '12' => array('simbolo' => '<=', 'clase' => 'comp', 'nombre' => 'Si es menor o igual'),
            '8' => array('simbolo' => 'NO', 'clase' => 'no', 'nombre' => 'Si no (rama alternativa)'),
            '9' => array('simbolo' => 'FIN', 'clase' => 'fin', 'nombre' => 'Fin del bloque'),
        );
    }

    /** Clase de una operación ('arit', 'comp', 'no', 'fin') o '' si el código no existe. */
    public static function claseOperacion($codigo)
    {
        $ops = self::operaciones();
        $codigo = trim((string) $codigo);
        return isset($ops[$codigo]) ? $ops[$codigo]['clase'] : '';
    }

    public static function simboloOperacion($codigo)
    {
        $ops = self::operaciones();
        $codigo = trim((string) $codigo);
        return isset($ops[$codigo]) ? $ops[$codigo]['simbolo'] : $codigo;
    }

    /* ------------------------------------------------------------------
     * Operadores (sv_opepref0)
     * ------------------------------------------------------------------ */

    /** OPETIP. [confirmado] El tipo 4 no se guarda en la tabla: son las palabras reservadas *. */
    public static function tiposOperador()
    {
        return array(
            '1' => 'Datos del legajo',
            '2' => 'Valores de tabla',
            '3' => 'Período retroactivo',
            '4' => 'Valores del sistema',
            '5' => 'Conceptos',
            '6' => 'Auxiliares',
        );
    }

    /** Tipos de operador que se crean y guardan en sv_opepref0. */
    public static function tiposOperadorEditables()
    {
        $t = self::tiposOperador();
        unset($t['4']);
        return $t;
    }

    /** Largo de OPEDEF. */
    const LARGO_DEFINICION = 25;

    /**
     * Tipo 1: formato para una fecha recuperada (dígito al final de OPEDEF). [confirmado por haberes]
     * Sin dígito = año, mes y día. Solo para campos de tipo fecha.
     */
    public static function partesFecha()
    {
        return array(
            '' => 'Año, mes y día (AAMMDD)',
            '1' => 'Año y mes (AAMM)',
            '2' => 'Mes y día (MMDD)',
            '3' => 'Solo el año (AA)',
            '4' => 'Solo el mes (MM)',
            '5' => 'Solo el día (DD)',
        );
    }

    /**
     * Tipo 1: "Toma tabla o primario" (letra después del campo). [confirmado por haberes]
     *   *NO: el código del legajo que se está valorizando ('N', casi todos).
     *   *PR: el código del legajo primario ('P', operador CODIGO O.SOCIAL.).
     *   *SI: el valor numérico de la tabla vinculada al campo en el diccionario. Ningún operador
     *        lo usa hoy; la letra 'S' está [a confirmar] con el sistema actual.
     */
    public static function marcasDatoLegajo()
    {
        return array(
            'N' => '*NO · Código del legajo que se valoriza',
            'P' => '*PR · Código del legajo primario',
            'S' => '*SI · Valor numérico de la tabla vinculada',
        );
    }

    /** Tipo 2: opción para establecer el ítem de la tabla. [confirmado] */
    public static function opcionesTabla()
    {
        return array(
            '1' => 'Por código de auxiliar',
            '2' => 'Por constante',
            '3' => 'Por campo/estructura',
            '4' => 'Por importe del concepto',
        );
    }

    /** Tipo 3: tipo de valor del período retroactivo. [confirmado] */
    public static function tiposValorRetro()
    {
        return array(
            '1' => '*UNI · Unidades',
            '2' => '*IMP · Importe',
        );
    }

    /** Tipo 3: quincena. [confirmado] */
    public static function quincenas()
    {
        return array(
            '0' => '0 · Mes completo',
            '1' => '1 · Primera quincena',
            '2' => '2 · Segunda quincena',
        );
    }

    /** Tipo 5: tipo de valor de un concepto calculado en la misma liquidación. [confirmado] */
    public static function tiposValorConcepto()
    {
        return array(
            '1' => array('sigla' => '*UNI', 'nombre' => 'Todas las unidades, sin importar el mes'),
            '2' => array('sigla' => '*IMP', 'nombre' => 'Todos los importes, sin importar el mes'),
            '3' => array('sigla' => '*UNIMES', 'nombre' => 'Unidades del MMAA de la carátula'),
            '4' => array('sigla' => '*IMPMES', 'nombre' => 'Importes del MMAA de la carátula'),
            '5' => array('sigla' => '*MMAARE', 'nombre' => 'MMAA retroactivo del concepto'),
            '6' => array('sigla' => '*UNMAS', 'nombre' => 'Unidades con el mismo MMAA retro y la misma secuencia'),
            '7' => array('sigla' => '*IMMAS', 'nombre' => 'Importe con el mismo MMAA retro y la misma secuencia'),
            '8' => array('sigla' => '*UNMAT', 'nombre' => 'Unidades totales con el mismo MMAA retro'),
            '9' => array('sigla' => '*IMMAT', 'nombre' => 'Importes totales con el mismo MMAA retro'),
        );
    }

    /**
     * Tipo 4: grupos de valores del sistema (TAB1/TAB1A del sistema actual). [confirmado por haberes]
     */
    public static function gruposValoresSistema()
    {
        return array(
            '01' => 'Acumuladores por tipo de concepto',
            '02' => 'Cálculos asociados al legajo',
            '03' => 'Valores asociados a conceptos/auxiliares',
            '04' => 'Valores asociados al tipo de proceso',
            '05' => 'Fechas asociadas a la habilitación',
            '06' => 'Fechas asociadas al legajo',
            '07' => 'Tiempo: días corridos en el año',
            '08' => 'Tiempo: días hábiles en el año',
            '09' => 'Tiempo: días corridos en el semestre',
            '10' => 'Tiempo: días hábiles en el semestre',
            '11' => 'Tiempo: días corridos/hábiles en el mes',
            '12' => 'Tiempo: meses en el año',
            '13' => 'Tiempo: meses en el semestre',
            '14' => 'Tiempo: años trabajados',
            '15' => 'Tiempo: años trabajados para indemnizar',
            '16' => 'Tiempo: meses trabajados',
            '17' => 'Tiempo: días trabajados',
            '18' => 'Tiempo: vacaciones',
        );
    }

    /**
     * Tipo 4: todos los valores del sistema (palabras reservadas), con su código de la TAB1A.
     * 'uso' => true: los que se usan y devuelven un valor correcto (marcados por haberes). Son los
     * que se ofrecen al elegir; los demás se aceptan en las fórmulas, pero no se sugieren.
     * En el sistema actual la Ñ se escribe # (*A#O LIQ = año de la liquidación).
     */
    public static function valoresSistemaCompleto()
    {
        $v = array();
        $lista = array(
            // 01 Acumuladores por tipo de concepto
            array('0101', '*SUMA HCA', 'Suma de haberes con aporte', true),
            array('0102', '*SUMA HSA', 'Suma de haberes sin aporte', true),
            array('0103', '*SUMA RET', 'Suma de retenciones', true),
            array('0104', '*SUMA DED', 'Suma de deducciones', true),
            array('0105', '*SUMA AGU', 'Suma de conceptos que participan en el tope de aportes', true),
            array('0106', '*SUMA APP', 'Suma de aportes patronales', true),
            array('0107', '*SUMA ASG', 'Suma de asignaciones familiares', true),
            array('0108', '*SUMA BSF', 'Suma BSF', true),
            array('0109', '*SUMA HCA MES', 'Suma de haberes con aporte del mes de la carátula', true),
            array('0110', '*SUMA HSA MES', 'Suma de haberes sin aporte del mes de la carátula', true),
            array('0111', '*SUMA RET MES', 'Suma de retenciones del mes de la carátula', true),
            array('0112', '*SUMA DED MES', 'Suma de deducciones del mes de la carátula', true),
            array('0113', '*SUMA AGU MES', 'Suma tope de aportes del mes de la carátula', true),
            array('0114', '*SUMA APP MES', 'Suma de aportes patronales del mes de la carátula', true),
            array('0115', '*SUMA ASG MES', 'Suma de asignaciones familiares del mes de la carátula', true),
            array('0116', '*SUMA BSF MES', 'Suma BSF del mes de la carátula', true),
            array('0117', '*SUMA HCA RET', 'Suma de haberes con aporte con el mismo MMAA retroactivo', true),
            // 02 Cálculos asociados al legajo
            array('0201', '*GANANCIAS', 'Cálculo del Impuesto a las Ganancias', true),
            array('0202', '*AJUSTE GCIAS', 'Ajuste de Ganancias', true),
            array('0203', '*MEJOR SALARIO', 'Mejor salario', false),
            array('0204', '*MEJOR SAL. A#O', 'Mejor salario del año', false),
            // 03 Valores asociados a conceptos/auxiliares
            array('0301', '*IMPORTE', 'Importe calculado hasta este momento en el concepto', true),
            array('0302', '*UNIDADES', 'Unidades informadas para el concepto', true),
            array('0303', '*VALOR', 'Valor calculado hasta este momento en el auxiliar', true),
            array('0304', '*MMAA RETRO', 'MMAA retroactivo del concepto', true),
            // 04 Valores asociados al tipo de proceso
            array('0401', '*QUINCENA', 'Quincena', false),
            array('0402', '*LIQUIDACION', 'Liquidación', true),
            array('0403', '*FECHA PROCESO', 'Fecha del proceso', true),
            array('0404', '*DIA PROCESO', 'Día del proceso', true),
            array('0405', '*MES PROCESO', 'Mes del proceso', true),
            array('0406', '*A#O PROCESO', 'Año del proceso', true),
            // 05 Fechas asociadas a la habilitación
            array('0501', '*FECHA LIQ', 'Fecha de la liquidación', true),
            array('0502', '*DIA LIQ', 'Día de la liquidación', true),
            array('0503', '*MES LIQ', 'Mes de la liquidación', true),
            array('0504', '*A#O LIQ', 'Año de la liquidación', true),
            array('0505', '*ULT HAB LIQ', 'Último día hábil de la liquidación', true),
            array('0506', '*CANT DS HAB LQ', 'Cantidad de días hábiles de la liquidación', true),
            array('0507', '*FECHA SOBRE', 'Fecha del sobre', true),
            array('0508', '*DIA SOBRE', 'Día del sobre', true),
            array('0509', '*MES SOBRE', 'Mes del sobre', true),
            array('0510', '*A#O SOBRE', 'Año del sobre', true),
            // 06 Fechas asociadas al legajo
            array('0601', '*FECHA INGRESO', 'Fecha de ingreso', true),
            array('0602', '*DIA INGRESO', 'Día de ingreso', true),
            array('0603', '*MES INGRESO', 'Mes de ingreso', true),
            array('0604', '*A#O INGRESO', 'Año de ingreso', true),
            array('0605', '*FECHA EGRESO', 'Fecha de egreso', true),
            array('0606', '*DIA EGRESO', 'Día de egreso', true),
            array('0607', '*MES EGRESO', 'Mes de egreso', true),
            array('0608', '*A#O EGRESO', 'Año de egreso', true),
            array('0609', '*FECH ING CPTDA', 'Fecha de ingreso computada', false),
            array('0610', '*DIA ING CPTDA', 'Día de ingreso computado', false),
            array('0611', '*MES ING CPTDA', 'Mes de ingreso computado', false),
            array('0612', '*A#O ING CPTDA', 'Año de ingreso computado', false),
            // 07 a 18 Acumuladores de tiempo
            array('0701', '*D COR/A#', 'Días corridos en el año', false),
            array('0702', '*D COR/A#/12', 'Días corridos en el año / 12', false),
            array('0703', '*D COR/A#/FC', 'Días corridos en el año / FC', false),
            array('0704', '*D COR/A#/12/FC', 'Días corridos en el año / 12 / FC', false),
            array('0801', '*D HAB/A#', 'Días hábiles en el año', false),
            array('0802', '*D HAB/A#/12', 'Días hábiles en el año / 12', false),
            array('0803', '*D HAB/A#/FC', 'Días hábiles en el año / FC', false),
            array('0804', '*D HAB/A#/12/FC', 'Días hábiles en el año / 12 / FC', false),
            array('0901', '*DIAS TRAB SEM', 'Días trabajados en el semestre', false),
            array('0902', '*D COR/SE/12', 'Días corridos en el semestre / 12', false),
            array('0903', '*D COR/SE/FC', 'Días corridos en el semestre / FC', false),
            array('0904', '*D COR/SE/12/FC', 'Días corridos en el semestre / 12 / FC', false),
            array('1001', '*D HAB/SE', 'Días hábiles en el semestre', false),
            array('1002', '*D HAB/SE/12', 'Días hábiles en el semestre / 12', false),
            array('1003', '*D HAB/SE/FC', 'Días hábiles en el semestre / FC', false),
            array('1004', '*D HAB/SE/12/FC', 'Días hábiles en el semestre / 12 / FC', false),
            array('1101', '*DIAS TRAB MES', 'Días trabajados en el mes', false),
            array('1102', '*D COR/ME/FC', 'Días corridos en el mes / FC', false),
            array('1103', '*D HAB/ME', 'Días hábiles en el mes', false),
            array('1104', '*D HAB/ME/FC', 'Días hábiles en el mes / FC', false),
            array('1201', '*MESES/A#', 'Meses en el año', false),
            array('1202', '*MESES/A#/12', 'Meses en el año / 12', false),
            array('1203', '*MESES/A#/FC', 'Meses en el año / FC', false),
            array('1204', '*MESES/A#/12/FC', 'Meses en el año / 12 / FC', false),
            array('1301', '*MESES/SE', 'Meses en el semestre', false),
            array('1302', '*MESES/SE/12', 'Meses en el semestre / 12', false),
            array('1303', '*MESES/SE/FC', 'Meses en el semestre / FC', false),
            array('1304', '*MESES/SE/12/FC', 'Meses en el semestre / 12 / FC', false),
            array('1401', '*ANTIGUEDAD', 'Antigüedad', false),
            array('1402', '*ANT/12', 'Antigüedad / 12', false),
            array('1403', '*ANT/FC', 'Antigüedad / FC', false),
            array('1404', '*ANT/12/FC', 'Antigüedad / 12 / FC', false),
            array('1405', '*COEF ANT', 'Coeficiente de antigüedad', false),
            array('1406', '*COEF ANT/12', 'Coeficiente de antigüedad / 12', false),
            array('1407', '*COEF ANT/FC', 'Coeficiente de antigüedad / FC', false),
            array('1408', '*COEF ANT/12/FC', 'Coeficiente de antigüedad / 12 / FC', false),
            array('1501', '*A#OS ANT DES', 'Años de antigüedad para indemnizar', false),
            array('1502', '*A#/DES/12', 'Años para indemnizar / 12', false),
            array('1503', '*A#/DES/FC', 'Años para indemnizar / FC', false),
            array('1504', '*A#/DES/12/FC', 'Años para indemnizar / 12 / FC', false),
            array('1601', '*MS TRA', 'Meses trabajados', false),
            array('1602', '*MS TRA/12', 'Meses trabajados / 12', false),
            array('1603', '*MS TRA/FC', 'Meses trabajados / FC', false),
            array('1604', '*MS TRA/12/FC', 'Meses trabajados / 12 / FC', false),
            // En el documento figuran como 1601 a 1604; por el grupo, son los 17xx.
            array('1701', '*D COR/TR', 'Días corridos trabajados', false),
            array('1702', '*D COR/TR/12', 'Días corridos trabajados / 12', false),
            array('1703', '*D COR/TR/FC', 'Días corridos trabajados / FC', false),
            array('1704', '*D COR/TR/12/FC', 'Días corridos trabajados / 12 / FC', false),
            array('1801', '*A#OS ANT VAC', 'Años de antigüedad para vacaciones', false),
        );
        foreach ($lista as $f) {
            $v[$f[1]] = array('codigo' => $f[0], 'grupo' => substr($f[0], 0, 2), 'nombre' => $f[2], 'uso' => $f[3]);
        }
        return $v;
    }

    /**
     * Valores del sistema que se ofrecen al armar una fórmula (los que se usan): valor => descripción.
     * Con $todos = true, todos los conocidos (para validar y explicar fórmulas existentes).
     */
    public static function valoresSistema($todos = false)
    {
        $res = array();
        foreach (self::valoresSistemaCompleto() as $valor => $d) {
            if ($todos || $d['uso']) {
                $res[$valor] = $d['nombre'] . ($d['uso'] ? '' : ' (en desuso)');
            }
        }
        return $res;
    }

    /** Etiquetas cortas para mostrar códigos (por ejemplo en el listado). */
    public static function etiqueta($lista, $codigo)
    {
        $codigo = (string) $codigo;
        if (isset($lista[$codigo])) {
            return is_array($lista[$codigo]) ? $lista[$codigo]['nombre'] : $lista[$codigo];
        }
        $t = trim($codigo);
        if (isset($lista[$t])) {
            return is_array($lista[$t]) ? $lista[$t]['nombre'] : $lista[$t];
        }
        return $t;
    }
}
