<?php

/**
 * Administrador de Conceptos de Cálculo (conceptos, auxiliares y operadores).
 *
 * Capa fina: valida la sesión y el permiso, lee la entrada y arma la vista. La lógica está en
 * vendor/conceptos/ConceptosServicio.php y las consultas en ConceptosRepositorio.php.
 *
 * Compatible con PHP 5.1.6 (se escribió sin sintaxis moderna, así no depende del conversor de Baradur).
 */
class ConceptosController extends Controller
{
    /** @return ConceptosServicio */
    protected function servicio()
    {
        return new ConceptosServicio();
    }

    /** Arma una pantalla con los datos comunes + los propios. */
    protected function pantalla($vista, $seccion, $titulo, $migas, $datos)
    {
        $comun = $this->servicio()->comun($seccion, $titulo, $migas);
        return view('conceptos.' . $vista, array_merge($comun, $datos));
    }

    /** Error de la última clave de Equipe recibida ('' si no hubo o era válida). */
    protected $errorClave = '';

    /**
     * true si no hay usuario. Antes procesa la clave de Equipe (?key=), si vino en la URL:
     * así el menú de Equipe puede abrir cualquier pantalla del módulo.
     */
    protected function sinSesion()
    {
        $this->errorClave = Cc::tomarClave();
        return !Cc::hayUsuario();
    }

    /** Sin usuario: con la clave de Equipe, página de acceso; dentro de otro proyecto, su login. */
    protected function alIngreso()
    {
        if (Cc::modoClave()) {
            return $this->sinAcceso($this->errorClave);
        }
        return redirect(Cc::urlIngreso());
    }

    protected function sinAcceso($error, $cerrada = false)
    {
        return view('conceptos.sin-acceso', array(
            'error' => $error,
            'cerrada' => $cerrada,
            'tema' => Cc::tema(),
        ));
    }

    /**
     * Punto de entrada del menú de Equipe: /index?key=...&tema=light. Valida la clave y lleva
     * al listado con una URL limpia (sin la clave a la vista ni en el historial).
     */
    public function ingreso()
    {
        if ($this->sinSesion()) {
            return $this->alIngreso();
        }
        return redirect(Cc::url());
    }

    /** Cierra la sesión del módulo. */
    public function salir()
    {
        Cc::cerrarSesion();
        if (Cc::modoClave()) {
            return $this->sinAcceso('', true);
        }
        return redirect(Cc::urlSalida());
    }

    /** Respuesta para quien no tiene permiso de modificar. */
    protected function sinPermiso($volverA)
    {
        Cc::flash('danger', 'Su usuario no tiene permiso para modificar conceptos.');
        return redirect($volverA);
    }

    protected function entrada($clave, $porDefecto = '')
    {
        if (isset($_POST[$clave])) {
            return is_array($_POST[$clave]) ? $porDefecto : (string) $_POST[$clave];
        }
        if (isset($_GET[$clave])) {
            return is_array($_GET[$clave]) ? $porDefecto : (string) $_GET[$clave];
        }
        return $porDefecto;
    }

    /** Todos los campos de texto enviados por POST (los arrays se descartan). */
    protected function formulario()
    {
        $v = array();
        foreach ($_POST as $k => $valor) {
            if (!is_array($valor)) {
                $v[$k] = (string) $valor;
            }
        }
        return $v;
    }

    /** Valida el segmento (concepto|auxiliar) y el código. Devuelve 'C'/'X' o null. */
    protected function cof($segmento)
    {
        return Cc::cofDeSegmento($segmento);
    }

    protected function nombreTipo($cof)
    {
        return $cof == 'X' ? 'Auxiliar' : 'Concepto';
    }

    protected function urlConcepto($cof, $cod, $pestana = '')
    {
        return Cc::url(Cc::segmento($cof) . '/' . (int) $cod . ($pestana === '' ? '' : '/' . $pestana));
    }

    protected function alListado($cof, $mensaje = '')
    {
        if ($mensaje !== '') {
            Cc::flash('danger', $mensaje);
        }
        return redirect(Cc::url($cof == 'X' ? '?tipo=X' : ''));
    }

    /* ==================================================================
     * Listado
     * ================================================================== */

    /** Destino después del ingreso ('home'): el listado de conceptos. */
    public function inicio()
    {
        return redirect(Cc::url());
    }

    public function listado()
    {
        if ($this->sinSesion()) {
            return $this->alIngreso();
        }
        $cof = $this->entrada('tipo') == 'X' ? 'X' : 'C';
        $datos = $this->servicio()->listado($cof, trim($this->entrada('desde')), trim($this->entrada('q')), (int) $this->entrada('pagina', '1'));
        $titulo = $cof == 'X' ? 'Auxiliares' : 'Conceptos';
        return $this->pantalla('listado', $cof == 'X' ? 'auxiliares' : 'conceptos', $titulo, array($titulo), $datos);
    }

    /* ==================================================================
     * Definición
     * ================================================================== */

    public function nuevo($segmento)
    {
        if ($this->sinSesion()) {
            return $this->alIngreso();
        }
        $cof = $this->cof($segmento);
        if ($cof === null) {
            return redirect(Cc::url());
        }
        if (!Cc::puedeEditar()) {
            return $this->sinPermiso(Cc::url());
        }
        $valores = $this->servicio()->definicion($cof, null);
        return $this->vistaDefinicion($cof, null, $valores, array());
    }

    public function crear($segmento)
    {
        if ($this->sinSesion()) {
            return $this->alIngreso();
        }
        $cof = $this->cof($segmento);
        if ($cof === null) {
            return redirect(Cc::url());
        }
        if (!Cc::puedeEditar()) {
            return $this->sinPermiso(Cc::url());
        }
        $v = $this->formulario();
        $res = $this->servicio()->guardarDefinicion($cof, null, $v);
        if (count($res['errores'])) {
            return $this->vistaDefinicion($cof, null, array_merge($this->servicio()->definicion($cof, null), $v), $res['errores']);
        }
        Cc::flash('ok', $this->nombreTipo($cof) . ' ' . $res['codigo'] . ' creado. Ahora complete la forma de cálculo.');
        return redirect($this->siguientePaso($cof, $res['codigo'], $v));
    }

    public function definicion($segmento, $cod)
    {
        if ($this->sinSesion()) {
            return $this->alIngreso();
        }
        $cof = $this->cof($segmento);
        if ($cof === null) {
            return redirect(Cc::url());
        }
        $valores = $this->servicio()->definicion($cof, (int) $cod);
        if ($valores === null) {
            return $this->alListado($cof, 'No existe el ' . strtolower($this->nombreTipo($cof)) . ' ' . (int) $cod . '.');
        }
        return $this->vistaDefinicion($cof, (int) $cod, $valores, array());
    }

    public function guardarDefinicion($segmento, $cod)
    {
        if ($this->sinSesion()) {
            return $this->alIngreso();
        }
        $cof = $this->cof($segmento);
        if ($cof === null) {
            return redirect(Cc::url());
        }
        if (!Cc::puedeEditar()) {
            return $this->sinPermiso($this->urlConcepto($cof, $cod));
        }
        if (!$this->servicio()->cabecera($cof, (int) $cod)) {
            return $this->alListado($cof, 'No existe.');
        }
        $v = $this->formulario();
        $res = $this->servicio()->guardarDefinicion($cof, (int) $cod, $v);
        if (count($res['errores'])) {
            return $this->vistaDefinicion($cof, (int) $cod, array_merge($this->servicio()->definicion($cof, (int) $cod), $v), $res['errores']);
        }
        Cc::flash('ok', 'Se guardó la definición.');
        return redirect($this->siguientePaso($cof, (int) $cod, $v));
    }

    /** Después de confirmar la definición: evaluación automática o forma de cálculo (como el sistema actual). */
    protected function siguientePaso($cof, $cod, $v)
    {
        if ($cof == 'C' && isset($v['asignacion']) && $v['asignacion'] == 'A') {
            return $this->urlConcepto($cof, $cod, 'evaluacion');
        }
        return $this->urlConcepto($cof, $cod, 'formula');
    }

    protected function vistaDefinicion($cof, $cod, $valores, $errores)
    {
        $nuevo = $cod === null;
        $cab = $nuevo ? null : $this->servicio()->cabecera($cof, $cod);
        $nombre = $this->nombreTipo($cof);
        $titulo = $nuevo ? ($cof == 'X' ? 'Nuevo auxiliar' : 'Nuevo concepto') : $nombre . ' ' . $cod;
        $datos = array(
            'cof' => $cof,
            'nuevo' => $nuevo,
            'cabecera' => $cab,
            'pestana' => 'definicion',
            'valores' => $valores,
            'errores' => $errores,
            'tipos' => ConceptosCatalogo::tiposConcepto(),
            'asignaciones' => ConceptosCatalogo::asignaciones(),
            'permanencias' => ConceptosCatalogo::permanencias(),
            'impresiones' => ConceptosCatalogo::modosImpresion(),
            'maxHistoria' => ConceptosCatalogo::MAX_HISTORIA,
        );
        return $this->pantalla('definicion', $cof == 'X' ? 'auxiliares' : 'conceptos', $titulo, array($cof == 'X' ? 'Auxiliares' : 'Conceptos', $titulo), $datos);
    }

    /* ==================================================================
     * Atributos
     * ================================================================== */

    public function atributos($segmento, $cod)
    {
        if ($this->sinSesion()) {
            return $this->alIngreso();
        }
        if ($this->cof($segmento) != 'C') {
            return redirect(Cc::url());
        }
        $valores = $this->servicio()->atributos((int) $cod);
        if ($valores === null) {
            return $this->alListado('C', 'No existe el concepto ' . (int) $cod . '.');
        }
        return $this->vistaAtributos((int) $cod, $valores, array());
    }

    public function guardarAtributos($segmento, $cod)
    {
        if ($this->sinSesion()) {
            return $this->alIngreso();
        }
        if ($this->cof($segmento) != 'C') {
            return redirect(Cc::url());
        }
        if (!Cc::puedeEditar()) {
            return $this->sinPermiso($this->urlConcepto('C', $cod, 'atributos'));
        }
        if (!$this->servicio()->cabecera('C', (int) $cod)) {
            return $this->alListado('C', 'No existe.');
        }
        $v = $this->formulario();
        $errores = $this->servicio()->guardarAtributos((int) $cod, $v);
        if (count($errores)) {
            return $this->vistaAtributos((int) $cod, array_merge($this->servicio()->atributos((int) $cod), $v), $errores);
        }
        Cc::flash('ok', 'Se guardaron los atributos.');
        return redirect($this->urlConcepto('C', $cod, 'atributos'));
    }

    protected function vistaAtributos($cod, $valores, $errores)
    {
        $s = $this->servicio();
        $datos = array(
            'cof' => 'C',
            'cabecera' => $s->cabecera('C', $cod),
            'pestana' => 'atributos',
            'valores' => $valores,
            'errores' => $errores,
            'sindicatos' => ConceptosCatalogo::marcasSindicato(),
            'obrasSociales' => ConceptosCatalogo::marcasObraSocial(),
            'operacionesTransf' => ConceptosCatalogo::operacionesTransferencia(),
            'estructuras' => $s->estructuras(),
            'camposImp' => $s->campos($valores['impEstructura']),
            'camposUni' => $s->campos($valores['uniEstructura']),
        );
        return $this->pantalla('atributos', 'conceptos', 'Concepto ' . $cod, array('Conceptos', 'Concepto ' . $cod, 'Atributos'), $datos);
    }

    /* ==================================================================
     * Evaluación automática
     * ================================================================== */

    public function evaluacion($segmento, $cod)
    {
        if ($this->sinSesion()) {
            return $this->alIngreso();
        }
        if ($this->cof($segmento) != 'C') {
            return redirect(Cc::url());
        }
        $valores = $this->servicio()->evaluacion((int) $cod);
        if ($valores === null) {
            return $this->alListado('C', 'No existe el concepto ' . (int) $cod . '.');
        }
        return $this->vistaEvaluacion((int) $cod, $valores, array());
    }

    public function guardarEvaluacion($segmento, $cod)
    {
        if ($this->sinSesion()) {
            return $this->alIngreso();
        }
        if ($this->cof($segmento) != 'C') {
            return redirect(Cc::url());
        }
        if (!Cc::puedeEditar()) {
            return $this->sinPermiso($this->urlConcepto('C', $cod, 'evaluacion'));
        }
        $actual = $this->servicio()->evaluacion((int) $cod);
        if ($actual === null) {
            return $this->alListado('C', 'No existe.');
        }
        $v = array(
            'estructura' => $this->entrada('estructura'),
            'campo' => $this->entrada('campo'),
            'condicion' => $this->entrada('condicion'),
            'valor' => $this->entrada('valor'),
        );
        $errores = $this->servicio()->guardarEvaluacion((int) $cod, $v);
        if (count($errores)) {
            return $this->vistaEvaluacion((int) $cod, array_merge($actual, $v), $errores);
        }
        Cc::flash('ok', 'Se guardó la evaluación automática. Ahora revise la forma de cálculo.');
        return redirect($this->urlConcepto('C', $cod, 'formula'));
    }

    protected function vistaEvaluacion($cod, $valores, $errores)
    {
        $s = $this->servicio();
        $campos = $s->campos($valores['estructura']);
        $tablaCampo = '';
        foreach ($campos as $c) {
            if ($c['codigo'] == strtoupper(trim($valores['campo']))) {
                $tablaCampo = $c['tabla'];
            }
        }
        $datos = array(
            'cof' => 'C',
            'cabecera' => $s->cabecera('C', $cod),
            'pestana' => 'evaluacion',
            'valores' => $valores,
            'errores' => $errores,
            'condiciones' => ConceptosCatalogo::condicionesEvaluacion(),
            'estructuras' => $s->estructuras(),
            'campos' => $campos,
            'items' => $tablaCampo !== '' ? $s->itemsDeTabla($tablaCampo) : array(),
            'tablaCampo' => $tablaCampo,
        );
        return $this->pantalla('evaluacion', 'conceptos', 'Concepto ' . $cod, array('Conceptos', 'Concepto ' . $cod, 'Evaluación automática'), $datos);
    }

    /* ==================================================================
     * Forma de cálculo
     * ================================================================== */

    public function formula($segmento, $cod)
    {
        if ($this->sinSesion()) {
            return $this->alIngreso();
        }
        $cof = $this->cof($segmento);
        if ($cof === null) {
            return redirect(Cc::url());
        }
        if (!$this->servicio()->cabecera($cof, (int) $cod)) {
            return $this->alListado($cof, 'No existe el ' . strtolower($this->nombreTipo($cof)) . ' ' . (int) $cod . '.');
        }
        $lineas = $this->servicio()->formula($cof, (int) $cod);
        return $this->vistaFormula($cof, (int) $cod, $lineas, array(), array(), array());
    }

    public function guardarFormula($segmento, $cod)
    {
        if ($this->sinSesion()) {
            return $this->alIngreso();
        }
        $cof = $this->cof($segmento);
        if ($cof === null) {
            return redirect(Cc::url());
        }
        if (!Cc::puedeEditar()) {
            return $this->sinPermiso($this->urlConcepto($cof, $cod, 'formula'));
        }
        if (!$this->servicio()->cabecera($cof, (int) $cod)) {
            return $this->alListado($cof, 'No existe.');
        }
        $lineas = $this->lineasEnviadas();
        $res = $this->servicio()->guardarFormula($cof, (int) $cod, $lineas);
        if (!$res['grabado']) {
            return $this->vistaFormula($cof, (int) $cod, $lineas, $res['errores'], $res['generales'], $res['avisos'], $res['lineas']);
        }
        $msg = 'Se guardó la forma de cálculo (' . count($res['lineas']) . (count($res['lineas']) == 1 ? ' línea).' : ' líneas).');
        if (count($res['avisos'])) {
            $msg .= ' Atención: ' . implode(' ', $res['avisos']);
        }
        Cc::flash(count($res['avisos']) ? 'warn' : 'ok', $msg);
        return redirect(Cc::urlFormula($cof, $cod, Cc::recorridoHasta(Cc::recorrido(), $cof, (int) $cod)));
    }

    /** Lee las líneas del editor: op1[], ope[], op2[], item2[]. */
    protected function lineasEnviadas()
    {
        $campos = array('op1', 'ope', 'op2', 'item2');
        $cant = 0;
        foreach ($campos as $c) {
            if (isset($_POST[$c]) && is_array($_POST[$c])) {
                $cant = max($cant, count($_POST[$c]));
            }
        }
        $cant = min($cant, 50);
        $lineas = array();
        for ($i = 0; $i < $cant; $i++) {
            $l = array();
            foreach ($campos as $c) {
                $l[$c] = (isset($_POST[$c][$i]) && !is_array($_POST[$c][$i])) ? (string) $_POST[$c][$i] : '';
            }
            $lineas[] = $l;
        }
        return $lineas;
    }

    /**
     * $lineas son las que se muestran. Si la validación descartó líneas vacías, los errores vienen
     * indexados sobre $normalizadas: en ese caso se muestran esas.
     */
    protected function vistaFormula($cof, $cod, $lineas, $errores, $generales, $avisos, $normalizadas = null)
    {
        if ($normalizadas !== null && (count($errores) || count($generales))) {
            $lineas = array();
            foreach ($normalizadas as $l) {
                $lineas[] = array('op1' => $l['op1'], 'ope' => $l['ope'], 'op2' => $l['op2'], 'item2' => !empty($l['item2']) ? '1' : '');
            }
        }
        // Siempre se muestran las 12 líneas del sistema actual (o más, si se cargaron de más).
        $total = max(ConceptosCatalogo::MAX_LINEAS, count($lineas));
        for ($i = count($lineas); $i < $total; $i++) {
            $lineas[] = array('op1' => '', 'ope' => '', 'op2' => '', 'item2' => '');
        }
        $servicio = $this->servicio();
        $nombre = $this->nombreTipo($cof);
        $cabecera = $servicio->cabecera($cof, $cod);

        // Recorrido: de qué fórmulas se vino (concepto -> auxiliar -> auxiliar...).
        $recorrido = Cc::recorridoHasta(Cc::recorrido(), $cof, $cod);
        $aqui = $recorrido;
        $aqui[] = array('cof' => $cof, 'cod' => $cod);

        // Auxiliares que usa cada línea, para ir a su fórmula.
        $mapa = $servicio->mapaOperadores();
        foreach ($lineas as $i => $l) {
            $lineas[$i]['aux1'] = $servicio->auxiliarDeOperando($l['op1'], $mapa);
            $lineas[$i]['aux2'] = $servicio->auxiliarDeOperando($l['op2'], $mapa);
        }

        $datos = array(
            'cof' => $cof,
            'cabecera' => $cabecera,
            'pestana' => 'formula',
            'lineas' => $lineas,
            'errores' => $errores,
            'generales' => $generales,
            'avisos' => $avisos,
            'operaciones' => ConceptosCatalogo::operaciones(),
            'tiposOperador' => ConceptosCatalogo::tiposOperador(),
            'maxLineas' => ConceptosCatalogo::MAX_LINEAS,
            'sugerencias' => array_merge(array_keys(ConceptosCatalogo::valoresSistema()), array_keys($mapa)),
            'desde' => Cc::textoRecorrido($recorrido),
            'desdeAqui' => Cc::textoRecorrido($aqui),
        );

        $migas = array($cof == 'X' ? 'Auxiliares' : 'Conceptos', $nombre . ' ' . $cod, 'Forma de cálculo');
        if (count($recorrido)) {
            $migas = $this->migasRecorrido($recorrido);
            $migas[] = 'Fórmula ' . strtolower($nombre) . ' ' . $cod . ($cabecera ? ' · ' . $cabecera['descripcion'] : '');
            $ultimo = $recorrido[count($recorrido) - 1];
            $datos['volver'] = array(
                'url' => Cc::urlFormula($ultimo['cof'], $ultimo['cod'], array_slice($recorrido, 0, count($recorrido) - 1)),
                'texto' => 'Volver a la fórmula del ' . strtolower($this->nombreTipo($ultimo['cof'])) . ' ' . $ultimo['cod'],
            );
        }
        return $this->pantalla('formula', $cof == 'X' ? 'auxiliares' : 'conceptos', $nombre . ' ' . $cod, $migas, $datos);
    }

    /**
     * Migas de las fórmulas anteriores, con enlaces: Conceptos > Concepto 1 > Forma de cálculo >
     * Fórmula auxiliar 185 · DESCRIPCIÓN > ...
     */
    protected function migasRecorrido($recorrido)
    {
        $primero = $recorrido[0];
        $migas = array(
            array('texto' => $primero['cof'] == 'X' ? 'Auxiliares' : 'Conceptos', 'url' => Cc::url($primero['cof'] == 'X' ? '?tipo=X' : '')),
            array('texto' => $this->nombreTipo($primero['cof']) . ' ' . $primero['cod'], 'url' => $this->urlConcepto($primero['cof'], $primero['cod'])),
            array('texto' => 'Forma de cálculo', 'url' => Cc::urlFormula($primero['cof'], $primero['cod'])),
        );
        for ($i = 1; $i < count($recorrido); $i++) {
            $paso = $recorrido[$i];
            $cab = $this->servicio()->cabecera($paso['cof'], $paso['cod']);
            $migas[] = array(
                'texto' => 'Fórmula ' . strtolower($this->nombreTipo($paso['cof'])) . ' ' . $paso['cod'] . ($cab ? ' · ' . $cab['descripcion'] : ''),
                'url' => Cc::urlFormula($paso['cof'], $paso['cod'], array_slice($recorrido, 0, $i)),
            );
        }
        return $migas;
    }

    /* ==================================================================
     * Ver, copiar y borrar
     * ================================================================== */

    public function ver($segmento, $cod)
    {
        if ($this->sinSesion()) {
            return $this->alIngreso();
        }
        $cof = $this->cof($segmento);
        if ($cof === null) {
            return redirect(Cc::url());
        }
        $datos = $this->servicio()->resumen($cof, (int) $cod);
        if ($datos === null) {
            return $this->alListado($cof, 'No existe.');
        }
        $datos['cof'] = $cof;
        $datos['pestana'] = 'ver';
        $datos['catalogo'] = array(
            'tipos' => ConceptosCatalogo::tiposConcepto(),
            'asignaciones' => ConceptosCatalogo::asignaciones(),
            'permanencias' => ConceptosCatalogo::permanencias(),
            'impresiones' => ConceptosCatalogo::modosImpresion(),
            'condiciones' => ConceptosCatalogo::condicionesEvaluacion(),
            'transferencias' => ConceptosCatalogo::operacionesTransferencia(),
        );
        $nombre = $this->nombreTipo($cof) . ' ' . (int) $cod;
        return $this->pantalla('ver', $cof == 'X' ? 'auxiliares' : 'conceptos', $nombre, array($cof == 'X' ? 'Auxiliares' : 'Conceptos', $nombre), $datos);
    }

    public function copiar($segmento, $cod)
    {
        if ($this->sinSesion()) {
            return $this->alIngreso();
        }
        $cof = $this->cof($segmento);
        if ($cof === null) {
            return redirect(Cc::url());
        }
        if (!Cc::puedeEditar()) {
            return $this->sinPermiso($this->urlConcepto($cof, $cod, 'ver'));
        }
        $cab = $this->servicio()->cabecera($cof, (int) $cod);
        if (!$cab) {
            return $this->alListado($cof, 'No existe.');
        }
        $repo = new ConceptosRepositorio();
        $valores = array('codigo' => (string) $repo->codigoLibre($cof, (int) $cod + 1), 'descripcion' => $cab['descripcion']);
        return $this->vistaCopiar($cof, $cab, $valores, array());
    }

    public function guardarCopia($segmento, $cod)
    {
        if ($this->sinSesion()) {
            return $this->alIngreso();
        }
        $cof = $this->cof($segmento);
        if ($cof === null) {
            return redirect(Cc::url());
        }
        if (!Cc::puedeEditar()) {
            return $this->sinPermiso($this->urlConcepto($cof, $cod, 'ver'));
        }
        $cab = $this->servicio()->cabecera($cof, (int) $cod);
        if (!$cab) {
            return $this->alListado($cof, 'No existe.');
        }
        $v = array('codigo' => $this->entrada('codigo'), 'descripcion' => $this->entrada('descripcion'));
        $errores = $this->servicio()->copiar($cof, (int) $cod, $v);
        if (count($errores)) {
            return $this->vistaCopiar($cof, $cab, $v, $errores);
        }
        Cc::flash('ok', 'Se copió ' . strtolower($this->nombreTipo($cof)) . ' ' . (int) $cod . ' al código ' . (int) $v['codigo'] . '.');
        return redirect($this->urlConcepto($cof, (int) $v['codigo'], $cof == 'X' ? 'formula' : ''));
    }

    protected function vistaCopiar($cof, $cab, $valores, $errores)
    {
        $nombre = $this->nombreTipo($cof) . ' ' . $cab['codigo'];
        return $this->pantalla('copiar', $cof == 'X' ? 'auxiliares' : 'conceptos', 'Copiar ' . strtolower($nombre),
            array($cof == 'X' ? 'Auxiliares' : 'Conceptos', $nombre, 'Copiar'),
            array('cof' => $cof, 'cabecera' => $cab, 'valores' => $valores, 'errores' => $errores));
    }

    public function borrar($segmento, $cod)
    {
        if ($this->sinSesion()) {
            return $this->alIngreso();
        }
        $cof = $this->cof($segmento);
        if ($cof === null) {
            return redirect(Cc::url());
        }
        if (!Cc::puedeEditar()) {
            return $this->sinPermiso(Cc::url());
        }
        $motivo = $this->servicio()->borrar($cof, (int) $cod);
        if ($motivo !== '') {
            Cc::flash('danger', $motivo);
            return redirect($this->urlConcepto($cof, $cod, 'ver'));
        }
        Cc::flash('ok', 'Se borró ' . strtolower($this->nombreTipo($cof)) . ' ' . (int) $cod . ' y su forma de cálculo.');
        return redirect(Cc::url($cof == 'X' ? '?tipo=X' : ''));
    }

    /* ==================================================================
     * Operadores
     * ================================================================== */

    public function operadores()
    {
        if ($this->sinSesion()) {
            return $this->alIngreso();
        }
        $tipo = $this->entrada('tipo');
        $tipos = ConceptosCatalogo::tiposOperadorEditables();
        if (!isset($tipos[$tipo])) {
            $tipo = '';
        }
        $buscar = trim($this->entrada('q'));
        $datos = $this->servicio()->listadoOperadores($tipo, $buscar, (int) $this->entrada('pagina', '1'), Cc::POR_PAGINA);
        $datos['tipo'] = $tipo;
        $datos['buscar'] = $buscar;
        $datos['tipos'] = $tipos;
        $datos['valoresSistema'] = ConceptosCatalogo::valoresSistemaCompleto();
        $datos['gruposSistema'] = ConceptosCatalogo::gruposValoresSistema();
        return $this->pantalla('operadores', 'operadores', 'Operadores', array('Operadores'), $datos);
    }

    public function verOperador()
    {
        if ($this->sinSesion()) {
            return $this->alIngreso();
        }
        $op = $this->servicio()->operador($this->entrada('n'));
        if ($op === null) {
            Cc::flash('danger', 'No existe el operador.');
            return redirect(Cc::url('operadores'));
        }
        return $this->pantalla('operador-ver', 'operadores', $op['nombre'], array('Operadores', $op['nombre']), array('op' => $op));
    }

    public function nuevoOperador()
    {
        if ($this->sinSesion()) {
            return $this->alIngreso();
        }
        if (!Cc::puedeEditar()) {
            return $this->sinPermiso(Cc::url('operadores'));
        }
        $tipo = $this->entrada('tipo', '1');
        $valores = $this->servicio()->formularioOperador(null, $tipo);
        $valores['nombre'] = Cc::mayus($this->entrada('nombre'));
        return $this->vistaOperador(null, $valores, array(), $this->entrada('volver'));
    }

    public function crearOperador()
    {
        if ($this->sinSesion()) {
            return $this->alIngreso();
        }
        if (!Cc::puedeEditar()) {
            return $this->sinPermiso(Cc::url('operadores'));
        }
        $v = $this->formulario();
        $res = $this->servicio()->guardarOperador(null, $v);
        if (count($res['errores'])) {
            return $this->vistaOperador(null, array_merge($this->servicio()->formularioOperador(null, '1'), $v), $res['errores'], $this->entrada('volver'));
        }
        $this->flashOperador('Se creó el operador ' . $res['nombre'] . '.', $res['avisos']);
        return redirect($this->volverDeOperador($res['nombre']));
    }

    public function editarOperador()
    {
        if ($this->sinSesion()) {
            return $this->alIngreso();
        }
        if (!Cc::puedeEditar()) {
            return $this->sinPermiso(Cc::url('operadores'));
        }
        $nombre = $this->entrada('n');
        $valores = $this->servicio()->formularioOperador($nombre, '');
        if ($valores === null) {
            Cc::flash('danger', 'No existe el operador.');
            return redirect(Cc::url('operadores'));
        }
        return $this->vistaOperador($valores['nombre'], $valores, array(), $this->entrada('volver'));
    }

    public function guardarOperador()
    {
        if ($this->sinSesion()) {
            return $this->alIngreso();
        }
        if (!Cc::puedeEditar()) {
            return $this->sinPermiso(Cc::url('operadores'));
        }
        $actual = $this->entrada('n');
        $existente = $this->servicio()->formularioOperador($actual, '');
        if ($existente === null) {
            Cc::flash('danger', 'No existe el operador.');
            return redirect(Cc::url('operadores'));
        }
        $v = $this->formulario();
        $res = $this->servicio()->guardarOperador($existente['nombre'], $v);
        if (count($res['errores'])) {
            return $this->vistaOperador($existente['nombre'], array_merge($existente, $v), $res['errores'], $this->entrada('volver'));
        }
        $this->flashOperador('Se guardó el operador ' . $res['nombre'] . '.', $res['avisos']);
        return redirect($this->volverDeOperador($res['nombre']));
    }

    public function borrarOperador()
    {
        if ($this->sinSesion()) {
            return $this->alIngreso();
        }
        if (!Cc::puedeEditar()) {
            return $this->sinPermiso(Cc::url('operadores'));
        }
        $nombre = $this->entrada('n');
        $motivo = $this->servicio()->borrarOperador($nombre);
        if ($motivo !== '') {
            Cc::flash('danger', $motivo);
            return redirect(Cc::url('operadores/ver' . Cc::query(array('n' => $nombre))));
        }
        Cc::flash('ok', 'Se borró el operador ' . Cc::mayus(trim($nombre)) . '.');
        return redirect(Cc::url('operadores'));
    }

    protected function flashOperador($mensaje, $avisos)
    {
        if (count($avisos)) {
            Cc::flash('warn', $mensaje . ' Atención: ' . implode(' ', $avisos));
        } else {
            Cc::flash('ok', $mensaje);
        }
    }

    /** Si el operador se creó desde el editor de fórmulas, se vuelve ahí; si no, a su ficha. */
    protected function volverDeOperador($nombre)
    {
        $volver = $this->entrada('volver');
        if (preg_match('#^(concepto|auxiliar)/\d{1,3}/formula$#', $volver)) {
            return Cc::url($volver);
        }
        return Cc::url('operadores/ver' . Cc::query(array('n' => $nombre)));
    }

    protected function vistaOperador($nombreActual, $valores, $errores, $volver)
    {
        $s = $this->servicio();
        $nuevo = $nombreActual === null;
        $titulo = $nuevo ? 'Nuevo operador' : $nombreActual;
        $estructura = '';
        if (isset($valores['estructura'])) {
            $estructura = $valores['estructura'];
        }
        $datos = array(
            'nuevo' => $nuevo,
            'nombreActual' => $nombreActual,
            'valores' => $valores,
            'errores' => $errores,
            'volver' => preg_match('#^(concepto|auxiliar)/\d{1,3}/formula$#', (string) $volver) ? $volver : '',
            'tipos' => ConceptosCatalogo::tiposOperadorEditables(),
            'partesFecha' => ConceptosCatalogo::partesFecha(),
            'marcas' => ConceptosCatalogo::marcasDatoLegajo(),
            'opcionesTabla' => ConceptosCatalogo::opcionesTabla(),
            'tiposValorRetro' => ConceptosCatalogo::tiposValorRetro(),
            'quincenas' => ConceptosCatalogo::quincenas(),
            'tiposValorConcepto' => ConceptosCatalogo::tiposValorConcepto(),
            'maxHistoria' => ConceptosCatalogo::MAX_HISTORIA,
            'estructuras' => $s->estructuras(),
            'campos' => $s->campos($estructura),
            'tablas' => $s->tablas(),
        );
        return $this->pantalla('operador', 'operadores', $titulo, array('Operadores', $titulo), $datos);
    }

    /* ==================================================================
     * Fragmentos HTML para las ventanas del editor (se piden con JavaScript)
     * ================================================================== */

    /** Lista de operadores de un tipo para elegir uno ("lupa" del editor). */
    public function elegirOperador()
    {
        if ($this->sinSesion()) {
            return '';
        }
        $tipo = $this->entrada('tipo');
        $buscar = trim($this->entrada('q'));
        $datos = array('tipo' => $tipo, 'buscar' => $buscar, 'volver' => $this->entrada('volver'), 'filas' => array(), 'sistema' => array());
        if ($tipo == '4') {
            foreach (ConceptosCatalogo::valoresSistema() as $valor => $desc) {
                if ($buscar === '' || stripos($valor . ' ' . $desc, $buscar) !== false) {
                    $datos['sistema'][$valor] = $desc;
                }
            }
        } else {
            $tipos = ConceptosCatalogo::tiposOperadorEditables();
            if (!isset($tipos[$tipo])) {
                $tipo = '';
            }
            $res = $this->servicio()->listadoOperadores($tipo, $buscar, 1, 60);
            $datos['filas'] = $res['filas'];
            $datos['total'] = $res['total'];
        }
        $datos['tipos'] = ConceptosCatalogo::tiposOperador();
        $datos['puedeEditar'] = Cc::puedeEditar();
        return view('conceptos.parciales.elegir', $datos);
    }

    /** Definición de un operador ("manito" del editor). */
    public function detalleOperador()
    {
        if ($this->sinSesion()) {
            return '';
        }
        $nombre = $this->entrada('n');
        $datos = array('op' => null, 'nombre' => Cc::mayus(trim($nombre)), 'texto' => '', 'auxiliar' => 0,
            'desde' => Cc::textoRecorrido(Cc::recorrido()));
        $tipo = FormulaValidador::tipoOperando(FormulaValidador::normalizarOperando($nombre));
        if ($tipo == 'oper') {
            $datos['op'] = $this->servicio()->operador($nombre);
            if ($datos['op']) {
                $datos['auxiliar'] = $this->servicio()->auxiliarDeOperando($nombre, $this->servicio()->mapaOperadores());
            }
        } elseif ($tipo == 'sist') {
            $s = ConceptosCatalogo::valoresSistema(true);
            $n = FormulaValidador::normalizarOperando($nombre);
            $datos['texto'] = 'Valor del sistema. ' . (isset($s[$n]) ? $s[$n] : 'No está en la lista de valores conocidos.');
        } elseif ($tipo == 'const') {
            $datos['texto'] = 'Constante.';
        }
        return view('conceptos.parciales.detalle', $datos);
    }

    /** <option> de los campos de una estructura (para los selectores dependientes). */
    public function camposEstructura()
    {
        if ($this->sinSesion()) {
            return '';
        }
        return view('conceptos.parciales.campos', array('campos' => $this->servicio()->campos($this->entrada('estructura')), 'actual' => ''));
    }
}
