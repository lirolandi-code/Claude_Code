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
     * CONPER: permanencia. [confirmado por el usuario] Se usan 'M' (mensual) y 'F' (fija).
     * El sistema admite también quincenal y anual, pero no se usan y no se conoce su letra:
     * no se ofrecen para no grabar un código que el liquidador no reconozca. Si se confirma
     * la letra, basta con agregarla acá.
     */
    public static function permanencias()
    {
        return array(
            ' ' => 'Sin permanencia',
            'M' => 'Mensual',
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

    /** CONSIN. 'N' [confirmado]; el significado de 'A' está [a confirmar]. */
    public static function marcasSindicato()
    {
        return array(
            'N' => 'No',
            'A' => 'Sí (A)',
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

    /** Tipo 1: parte de una fecha (sufijo de OPEDEF). '' = valor completo. 1, 3, 4, 5 [a confirmar]. */
    public static function partesFecha()
    {
        return array(
            '' => 'Valor completo',
            '1' => 'Año y mes (AAMM)',
            '3' => 'Año',
            '4' => 'Mes',
            '5' => 'Día',
        );
    }

    /** Tipo 1: marca después del campo. 'N' en casi todos; 'P' en un caso [a confirmar]. */
    public static function marcasDatoLegajo()
    {
        return array(
            'N' => 'N (normal)',
            'P' => 'P (a confirmar)',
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
     * Tipo 4: valores del sistema (palabras reservadas). No están en ninguna tabla.
     * Esta lista sale de las fórmulas existentes; agregue acá los que falten.
     */
    public static function valoresSistema()
    {
        return array(
            '*IMPORTE' => 'Importe calculado hasta este momento en el concepto',
            '*UNIDADES' => 'Unidades informadas para el concepto',
            '*VALOR' => 'Valor calculado hasta este momento en el auxiliar',
            '*MMAA RETRO' => 'MMAA retroactivo del concepto que llama al auxiliar',
            '*SUMA HCA' => 'Suma de haberes con aporte',
            '*SUMA HSA' => 'Suma de haberes sin aporte',
            '*SUMA ASG' => 'Suma de asignaciones familiares',
            '*SUMA RET' => 'Suma de retenciones',
            '*SUMA DED' => 'Suma de deducciones',
            '*SUMA HCA RET' => 'Suma de HCA con aguinaldo S y el mismo MMAA retroactivo',
            '*SUMA HCA MES' => 'Suma de HCA del mes de la carátula',
            '*SUMA HSA MES' => 'Suma de HSA del mes de la carátula',
            '*SUMA BSF MES' => 'Suma BSF del mes de la carátula',
            '*MES LIQ' => 'Mes de la liquidación',
            '*A#O LIQ' => 'Año de la liquidación',
            '*FECHA LIQ' => 'Fecha de la liquidación',
            '*LIQUIDACION' => 'Liquidación (a confirmar)',
            '*GANANCIAS' => 'Cálculo de Impuesto a las Ganancias (a confirmar)',
            '*AJUSTE GCIAS' => 'Ajuste anual de Ganancias (a confirmar)',
            '*D COR/A#' => 'Días corridos del año (a confirmar)',
        );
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
