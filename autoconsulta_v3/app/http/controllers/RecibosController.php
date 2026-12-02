        <?php

/**
 * @Author: Romeo Brian
 * @Date:   2024-04-18 16:47:53
 * @Last Modified by:  Romeo Brian
 * @Last Modified time: 2024-04-18 16:51:39
 * @Description:""
 */

class PDF extends FPDF {
            // Add a custom header
            function Header() {
                $this->SetFont('Arial', 'B', 12);
                $this->Cell(0, 10, utf8_decode('LIQUIDACIÓN DE IMPUESTO A LAS GANANCIAS - 4TA. CATEGORÍA RELACIÓN DE DEPENDENCIA'), 0, 1, 'C');
                $this->Ln(5);
            }

            // Add a custom footer
            function Footer() {
                $this->SetY(-15);
                $this->SetFont('Arial', 'I', 8);
                $this->Cell(0, 10, 'Pagina ' . $this->PageNo(), 0, 0, 'C');
            }
}


class RecibosController extends Controller
{
    /**
     * Display a listing of the resource.
     */
    public function show(Request $request)
    {
        $legajo = $request->legajo ? substr(base64_decode($request->legajo), 0, 6) : Auth::user()->primario()->first()->A01A01;
        $infoUsuario  = Migweba::where('A01A01', $legajo)
                    ->first();
        
        
        $Log = new Log();
        $Log->usuario = Auth::user()->Usuarios;  // o como lo tengas
        $Log->dni     = Auth::user()->dni;
        $Log->menu    = 'Haberes';
        $Log->accion  = 'acceso a menu de recibos';
        $Log->fecha   = date('Y-m-d H:i:s');
        $Log->save();
        
        
        //$migweblq = $infoUsuario->liquidaciones()->where('HABANIO',date('y'))->get();
        //dd($migweblq->unique('HABLIQ'));
        
        
        
        // $anios = range(date('y'),15);

        $anios = Migweblq::where('A01A22', $infoUsuario->A01A22)
            ->select('HABANIO')
            ->distinct()
            ->orderBy('HABANIO', 'desc')
            ->get();
        
        //$anios = $migweblq->unique('HABANIO')->sortByDesc('HABANIO');

        $anioRequest = $request->seleccionAnio;

        $anioSeleccion = $anioRequest ? $anioRequest : $anios->first()->HABANIO;

        $perPage = 4;
        $currentPage = Paginator::resolveCurrentPage();

        //tomamos todas las liquidaciones del año seleccionado, en principio se trae el año actual
        //$liquidaciones = $anioRequest ? $infoUsuario->liquidaciones->unique('HABLIQ')->where('HABANIO',$anioRequest) : $infoUsuario->liquidaciones->unique('HABLIQ')->Migweblq::where('HABANIO',date('y'));
        // if($anioRequest && $currentPage == 1)
        // {
        //     Cache::forget('liquidaciones');
        //     $liquidaciones = Cache::remember('liquidaciones', 60, function () use ($infoUsuario, $anioRequest) {
        //         return $infoUsuario->liquidacionesListado()->where('HABANIO',$anioRequest)->get();
        //     });
        // }elseif(!$anioRequest){
        //     Cache::forget('liquidaciones');
        //     $liquidaciones = Cache::remember('liquidaciones', 60, function () use ($infoUsuario) {
        //         return $infoUsuario->liquidacionesListado()->where('HABANIO',date('y'))->get();
        //     });
        // }

        $liquidaciones = Cache::remember('liquidaciones_'.$infoUsuario->A01A22, 60, function () use ($infoUsuario) {
            return $infoUsuario->liquidacionesListado()->get();
        });

        if($liquidacionChek = Cache::get('liquidaciones_'.$infoUsuario->A01A22)){
            $liquidaciones = $liquidacionChek;
        }
        else{
            $liquidaciones = Cache::remember('liquidaciones_'.$infoUsuario->A01A22, 60, function () use ($infoUsuario) {
                return $infoUsuario->liquidacionesListado()->get();
            });
        }

        $listadoLiquidaciones = $anioRequest ? $liquidaciones->where('HABANIO',$anioRequest) : $liquidaciones->where('HABANIO',$anios->first()->HABANIO);
        

        // $liquidaciones = $anioRequest ? Cache::remember('liquidaciones', 60, function () use ($infoUsuario, $anioRequest) {
        //     return $infoUsuario->liquidacionesListado()->where('HABANIO',$anioRequest)->get();
        // }) : Cache::remember('liquidaciones', 60, function () use ($infoUsuario) {
        //     return $infoUsuario->liquidacionesListado()->where('HABANIO',date('y'))->get();
        // });
        
        //$infoUsuario->liquidacionesListado()->where('HABANIO',$anioRequest)->get() : $infoUsuario->liquidacionesListado()->where('HABANIO',date('y'))->get();

        //$ganancias = $anioRequest ? $migweblg->where('HABAÑO',$anioRequest)->unique('HABLIQ') : $migweblg->where('HABAÑO',date('y'))->unique('HABLIQ');

        // $ganancias = Cache::remember('ganancias_'.Auth::user()->dni, 60 * 60 * 24, function () use ($infoUsuario) {
        //     return  $infoUsuario->ganancias->unique('HABLIQ');
        // });

        // $listadoGanancias = $anioRequest ? $ganancias->where('HABAÑO',$anioRequest) : $ganancias->where('HABAÑO',date('y'));
        
        
        
        //dd($liquidaciones);

        $ganancias = Cache::remember('ganancias_'.$infoUsuario->A01A22, 60, function () use ($infoUsuario) {
            return $infoUsuario->ganancias()->get();
        });

        if($gananciasChek = Cache::get('ganancias_'.$infoUsuario->A01A22)){
            $ganancias = $gananciasChek;
        }
        else{
            $ganancias = Cache::remember('ganancias_'.$infoUsuario->A01A22, 60, function () use ($infoUsuario) {
                return $infoUsuario->ganancias()->get();
            });
        }
        
        $listadoGanancias = $anioRequest ? $ganancias->where('HABAÑO',$anioRequest) : $ganancias->where('HABAÑO',$anios->first()->HABANIO);

        // dd($listadoGanancias);

        $paginatedLiq = new LengthAwarePaginator(
            $listadoLiquidaciones->forPage($currentPage, $perPage),
            $listadoLiquidaciones->count(),
            $perPage,
            $currentPage,
            [
                'path' => LengthAwarePaginator::resolveCurrentPath(),
                'pageName' => 'page'
            ]
        );

        Paginator::useBootstrapFour();
        if($request->legajo){
            $legajo_coded = $request->legajo;
            return view('gerencial.recibos', compact("infoUsuario","anios", "paginatedLiq", "anioSeleccion","listadoGanancias","legajo_coded"));
        }
        return view('recibos', compact("infoUsuario","anios", "paginatedLiq", "anioSeleccion","listadoGanancias"));
    }
    
    public function generarRecibo (Request $request, $liq, $descarga)
    {
        $legajo = $request->legajo ? substr(base64_decode($request->legajo), 0, 6) : Auth::user()->primario()->first()->A01A01;
        $infoUsuario  = Migweba::where('A01A01', $legajo)
                    ->first();
        
        $Log = new Log();
        $Log->usuario = Auth::user()->Usuarios;  // o como lo tengas
        $Log->dni     = Auth::user()->dni;
        $Log->menu    = 'Haberes - visualizacion de recibo';
        $Log->accion  = $liq;
        $Log->fecha   = date('Y-m-d H:i:s');
        $Log->save();
        
        $migweblq = $infoUsuario->liquidaciones()->where('HABLIQ',$liq)->get();
        // $dependencia = Usrpp20::selectRaw('sv_dpnpdat0.DPNDES')->where('P20A01', $infoUsuario->legajo)->leftJoin('sv_dpnpdat0','sv_usrpp20.P20V72','sv_dpnpdat0.DPNDEP')->first()->DPNDES;
        $cabecera = Cabecera::where('A01A01', $infoUsuario->A01A01)->where('ANO', '20'.$migweblq[0]->HABANIO)->where('MES', $migweblq[0]->HABMES)->first();
        $usrpo10 = $infoUsuario->usrpo10()->first();
        $pdf = new FPDF('L','mm','Legal');
        $paginas = 0;
        $total_paginas = $migweblq->COUNT('HABLIQ') / 20;
        $total_haberes = $migweblq->where('CONTIP','<',4)->sum('A04A63');
        $total_descuentos = $migweblq->where('CONTIP','>',3)->sum('A04A63');
        $cuenta_conceptos = 0;
        $inicia = 0;
        while($paginas < ceil($total_paginas))
        {
            $doble = 0;
            $pdf->AddPage('L');
            $imagePath = parse_url('/var/www/autoconsulta_v3/storage/app/fondo_recibo/fondo_recibo.jpeg', PHP_URL_PATH);
            $pdf->image($imagePath,8,6,0);
            
            //HEADER DEL RECIBO
            // DIRECCION IZQUIERDA
            $pdf->SetFont('Helvetica', '', '6');
            $pdf->SetXY(79,15);
            $pdf->Write(8, utf8_decode("Hipólito Yrigoyen 250."));
            //DERECHA
            $pdf->SetFont('Helvetica', '', '6');
            $pdf->SetXY(236,15);
            $pdf->Write(8, utf8_decode("Hipólito Yrigoyen 250."));

            // CUIT IZQUIERDA
            $pdf->SetFont('Helvetica', '', '7');
            $pdf->SetXY(122,13);
            $pdf->Write(8, "CUIT: 30-54667611-7");
            //DERECHA
            $pdf->SetFont('Helvetica', '', '7');
            $pdf->SetXY(280,13);
            $pdf->Write(8, "CUIT: 30-54667611-7");

            // Liquidacion IZQUIERDA
            $mes_padded = sprintf("%02d", $migweblq[0]->HABMES);
            $fecha = $mes_padded . "20" .$migweblq[0]->HABANIO;
            setlocale(LC_TIME,"es_ES");
            $pdf->SetFont('Helvetica', '', '7');
            $pdf->SetXY(15,29);
            $pdf->Write(8, $migweblq[0]->HABDES);
            //DERECHA
            $pdf->SetFont('Helvetica', '', '7');
            $pdf->SetXY(175,29);
            $pdf->Write(8, $migweblq[0]->HABDES);
            
            $mesAporte = $migweblq[0]->HABMES -1 == 0 ? 12 : $migweblq[0]->HABMES -1;
            $anioAporte = $migweblq[0]->HABMES -1 == 0 ? $migweblq[0]->HABANIO -1 : $migweblq[0]->HABANIO;
            //Aporte jubilatorio IZQUIERDA
            $pdf->SetFont('Helvetica', '', '7');
            $pdf->SetXY(80,29);
            $pdf->Write(8, '10/'.$mesAporte. "/20" .$anioAporte);
            //DERECHA
            $pdf->SetFont('Helvetica', '', '7');
            $pdf->SetXY(238,29);
            $pdf->Write(8, '10/'.$mesAporte. "/20" .$anioAporte);
            
            //FECHA DE PAGO IZQUIERDA
            $pdf->SetFont('Helvetica', '', '7');
            $pdf->SetXY(11, 153);
            $pdf->Write(8, date('d/m/Y',strtotime($migweblq[0]->FECHA_PAGO)));
            //DERECHA
            $pdf->SetFont('Helvetica', '', '7');
            $pdf->SetXY(170,153);
            $pdf->Write(8, date('d/m/Y',strtotime($migweblq[0]->FECHA_PAGO)));

            //nombre IZQUIERDA
            $pdf->SetFont('Helvetica', 'B', '7');
            $pdf->SetXY(11, 37);
            $pdf->Write(8, "Nombre y apellido: ");
            $pdf->SetFont('Helvetica', '', '7');
            $pdf->Write(8, substr($infoUsuario->A01A02,0,23));
            //DERECHA
            $pdf->SetFont('Helvetica', 'B', '7');
            $pdf->SetXY(170, 37);
            $pdf->Write(8, "Nombre y apellido: ");
            $pdf->SetFont('Helvetica', '', '7');
            $pdf->Write(8, substr($infoUsuario->A01A02,0,23));
            
            //LEGAJO IZQUIERDA
            $pdf->SetFont('Helvetica', 'B', '7');
            $pdf->SetXY(11, 40);
            $pdf->Write(8, "legajo: ");
            $pdf->SetFont('Helvetica', '', '7');
            $pdf->Write(8, $infoUsuario->A01A01);
            //DERECHA
            $pdf->SetFont('Helvetica', 'B', '7');
            $pdf->SetXY(170, 40);
            $pdf->Write(8, "legajo: ");
            $pdf->SetFont('Helvetica', '', '7');
            $pdf->Write(8, $infoUsuario->A01A01);

            //CUIL IZQUIERDA
            $pdf->SetFont('Helvetica', 'B', '7');
            $pdf->SetXY(11, 43);
            $pdf->Write(8, "Cuil: ");
            $pdf->SetFont('Helvetica', '', '7');
            $pdf->Write(8, $usrpo10->O10O74);
            //DERECHA
            $pdf->SetFont('Helvetica', 'B', '7');
            $pdf->SetXY(170, 43);
            $pdf->Write(8, "Cuil: ");
            $pdf->SetFont('Helvetica', '', '7');
            $pdf->Write(8, $usrpo10->O10O74);

            //Tramo IZQUIERDA
            $pdf->SetFont('Helvetica', 'B', '7');
            $pdf->SetXY(11, 46);
            $pdf->Write(8, "Tramo: ");
            $pdf->SetFont('Helvetica', '', '7');
            $pdf->Write(8, $cabecera->MWAF74);
            //DERECHA
            $pdf->SetFont('Helvetica', 'B', '7');
            $pdf->SetXY(170, 46);
            $pdf->Write(8, "Tramo: ");
            $pdf->SetFont('Helvetica', '', '7');
            $pdf->Write(8, $cabecera->MWAF74);

            //Vinculacion IZQUIERDA
            $pdf->SetFont('Helvetica', 'B', '7');
            $pdf->SetXY(11, 49);
            $pdf->Write(8, "Vinculo: ");
            $pdf->SetFont('Helvetica', '', '7');
            // $pdf->Write(8, substr($liq,1,1) == 'S' ? 'Planta Permanente' : 'Art.9 Ley 25164' );
            $pdf->Write(8, $cabecera->MWDLOC);
            //DERECHA
            $pdf->SetFont('Helvetica', 'B', '7');
            $pdf->SetXY(170, 49);
            $pdf->Write(8, "Vinculo: ");
            $pdf->SetFont('Helvetica', '', '7');
            // $pdf->Write(8, substr($liq,1,1) == 'S' ? 'Planta Permanente' : 'Art.9 Ley 25164');
            $pdf->Write(8, $cabecera->MWDLOC);

            //AGRUPAMIENTO IZQUIERDA
            $pdf->SetFont('Helvetica', 'B', '7');
            $pdf->SetXY(11, 52);
            $pdf->Write(8, "Agrupamiento: ");
            $pdf->SetFont('Helvetica', '', '7');
            $pdf->Write(8, $cabecera->MWAF71);
            //DERECHA
            $pdf->SetFont('Helvetica', 'B', '7');
            $pdf->SetXY(170, 52);
            $pdf->Write(8, "Agrupamiento: ");
            $pdf->SetFont('Helvetica', '', '7');
            $pdf->Write(8, $cabecera->MWAF71);

            //CATEGORIA IZQUIERDA
            $pdf->SetFont('Helvetica', 'B', '7');
            $pdf->SetXY(75, 37);
            $pdf->Write(8, "Categoria:");
            //DERECHA
            $pdf->SetFont('Helvetica', 'B', '7');
            $pdf->SetXY(235, 37);
            $pdf->Write(8, "Categoria:");

            //NIVEL Y GRADO IZQUIERDA
            $pdf->SetFont('Helvetica', '', '7');
            $pdf->SetXY(98, 35);
            $pdf->Write(8, "Nivel y grado");
            $pdf->SetXY(103, 37.5);
            $pdf->Write(8, $cabecera->O90U03 == 'EXT' ? ' ' : $cabecera->MWANIV.$cabecera->MWAGRA);
            //DERECHA
            $pdf->SetFont('Helvetica', '', '7');
            $pdf->SetXY(258, 35);
            $pdf->Write(8, "Nivel y grado");
            $pdf->SetXY(263, 37.5);
            $pdf->Write(8, $cabecera->O90U03 == 'EXT' ? ' ' : $cabecera->MWANIV.$cabecera->MWAGRA);

            //FECHA DE INGRESO IZQUIERDA
            $pdf->SetFont('Helvetica', 'B', '7');
            $pdf->SetXY(75, 40);
            $pdf->Write(8, "Fecha de ingreso: ");
            $pdf->SetFont('Helvetica', '', '7');
            $pdf->Write(8, Utilidades::convertirFecha($infoUsuario->A01A30));
            //DERECHA
            $pdf->SetFont('Helvetica', 'B', '7');
            $pdf->SetXY(235, 40);
            $pdf->Write(8, "Fecha de ingreso: ");
            $pdf->SetFont('Helvetica', '', '7');
            $pdf->Write(8, Utilidades::convertirFecha($infoUsuario->A01A30));

            $position = 65; // The length of the first row

            $dependenciaPrimeraParte = substr($cabecera->DPNDES, 0, $position);
            $dependenciaSegundaParte = substr($cabecera->DPNDES, $position);
            //DEPENDENCIA IZQUIERDA
            $pdf->SetFont('Helvetica', 'B', '7');
            $pdf->SetXY(75, 43);
            $pdf->Write(8, "Dependencia: ");
            $pdf->SetFont('Helvetica', '', '5');
            $pdf->SetXY(76, 45);
            $pdf->Write(8, $dependenciaPrimeraParte);
            $pdf->SetXY(76, 47);
            $pdf->Write(8, $dependenciaSegundaParte);
            //DERECHA
            $pdf->SetFont('Helvetica', 'B', '7');
            $pdf->SetXY(235, 43);
            $pdf->Write(8, "Dependencia: ");
            $pdf->SetFont('Helvetica', '', '5');
            $pdf->SetXY(236, 45);
            $pdf->Write(8, $dependenciaPrimeraParte);
            $pdf->SetXY(236, 47);
            $pdf->Write(8, $dependenciaSegundaParte);

            //CBU IZQUIERDA
            $pdf->SetFont('Helvetica', 'B', '7');
            $pdf->SetXY(11, 161);
            $pdf->Write(8, "CBU:");
            $pdf->SetFont('Helvetica', '', '7');
            $pdf->Write(8, $migweblq[0]->CBU);
            //DERECHA
            $pdf->SetFont('Helvetica', 'B', '7');
            $pdf->SetXY(170,161);
            $pdf->Write(8, "CBU:");
            $pdf->SetFont('Helvetica', '', '7');
            $pdf->Write(8, $migweblq[0]->CBU);

            // LUGAR Y FECHA DERECHA
            $pdf->SetFont('Helvetica', 'B', '7');
            $pdf->SetXY(170,180);
            $pdf->Write(8, "BUENOS AIRES: ");
            $pdf->SetFont('Helvetica', '', '7');
            $pdf->Write(8, date('d/m/Y',strtotime($migweblq[0]->FECHA_PAGO)));

            // // ACLARACION FIRMA DERECHA
            // $pdf->SetFont('Helvetica', 'B', '7');
            // $pdf->SetXY(263,180);
            // $pdf->Write(8, "Lic. Ruben Alberto Coronel");
            // $pdf->SetFont('Helvetica', '', '7');
            // $pdf->SetXY(260,182);
            // $pdf->Write(8,"Subgerente de Recursos Humanos");
            // $pdf->SetXY(272,184);
            // $pdf->Write(8,"y Organizacion");

            $pagenr = $pdf->PageNo();
            $cuenta_conceptos = $cuenta_conceptos + 20;
            if($cuenta_conceptos >= $migweblq->COUNT('HABLIQ'))
            {
                $cuenta_conceptos = $migweblq->COUNT('HABLIQ') -1;
            }
            for($i=$inicia;$i<=$cuenta_conceptos;$i++)
            {
                /* Pequeño hack que guarda los $i del LOOP; que controla que no se repita el mismo $i en otra pagina; con esto evitamos que se dupliquen los conceptos en otras hojas. Cuando encuentre una repeticion, hace un continue; que sigue con el siguiente concepto. | Collide 2020/02/26 */
                if(isset($save_count_loop[$i])){continue;}else{$save_count_loop[$i] = true;}
                
                //IZQUIERDA
                //CODIGO CONCEPTO
                $pdf->SetFont('Helvetica', 'B', '7');
                $pdf->SetFont('Helvetica', '', '7');
                $pdf->SetXY(11,62+$doble);
                $pdf->Write(8, $migweblq[$i]->A04A13);
                //DESCRIPCION CONCEPTO
                //si es un credito va a consultar si el dato en SCTY89 no esta vacio, si no esta vacio le va a asignar ese dato, y dentro del mismo si el concepto viene retroactivo le va a asiganar la fecha del mismo.
                $creditos = trim($migweblq[$i]->SCTY89);
                $pdf->SetFont('Helvetica', 'B', '7');
                $pdf->SetFont('Helvetica', '', '7');
                $pdf->SetXY(24,62+$doble);
                if(empty($creditos))
                {
                    $pdf->Write(8, $migweblq[$i]->CONDES);
                }
                else
                {
                    $pdf->Write(8, $migweblq[$i]->SCTY89);
                }

                //UNIDADES
                $pdf->SetFont('Helvetica', 'B', '7');
                $pdf->SetFont('Helvetica', '', '7');
                $pdf->SetXY(66,62+$doble);
                $pdf->Cell(8,8, $migweblq[$i]->A04A60,8,8,'R');
                
                //DERECHA
                //CODIGO CONCEPTO
                $pdf->SetFont('Helvetica', 'B', '7');
                $pdf->SetFont('Helvetica', '', '7');
                $pdf->SetXY(172,62+$doble);
                $pdf->Write(8, $migweblq[$i]->A04A13);
                //DESCRIPCION CONCEPTO
                $pdf->SetFont('Helvetica', 'B', '7');
                $pdf->SetFont('Helvetica', '', '7');
                $pdf->SetXY(185,62+$doble);
                if(empty($creditos))
                {
                    $pdf->Write(8, $migweblq[$i]->CONDES);
                }
                else
                {
                    $pdf->Write(8, $migweblq[$i]->SCTY89);
                }

                //UNIDADES
                $pdf->SetFont('Helvetica', 'B', '7');
                $pdf->SetFont('Helvetica', '', '7');
                $pdf->SetXY(230,62+$doble);
                $pdf->Cell(8,8, $migweblq[$i]->A04A60,8,8,'R');
                

                //HABERES/DESCUENTOS
                if($migweblq[$i]->CONTIP < 4)
                {
                    //IZQUIERDA
                    $pdf->SetFont('Helvetica', 'B', '7');
                    $pdf->SetFont('Helvetica', '', '7');
                    $pdf->SetXY(95,62+$doble);
                    $pdf->Cell(8,8, number_format($migweblq[$i]->A04A63, 2, ',', '.'),8,8,"R");
                    //DERECHA
                    $pdf->SetFont('Helvetica', 'B', '7');
                    $pdf->SetFont('Helvetica', '', '7');
                    $pdf->SetXY(255,62+$doble);
                    $pdf->Cell(8,8, number_format($migweblq[$i]->A04A63, 2, ',', '.'),8,8,"R");
                    $_totales1 += $migweblq[$i]->A04A63;
                }
                else
                {
                    //IZQUIERDA
                    $pdf->SetFont('Helvetica', 'B', '7');
                    $pdf->SetFont('Helvetica', '', '7');
                    $pdf->SetXY(118,62+$doble);
                    $pdf->Cell(8,8, number_format($migweblq[$i]->A04A63, 2, ',', '.'),8,8,"R");
                    //DERECHA
                    $pdf->SetFont('Helvetica', 'B', '7');
                    $pdf->SetFont('Helvetica', '', '7');
                    $pdf->SetXY(276,62+$doble);
                    $pdf->Cell(8,8, number_format($migweblq[$i]->A04A63, 2, ',', '.'),8,8,"R");
                    $_totales2 += $migweblq[$i]->A04A63;
                }
                $doble = $doble + 4;
            }
            //FOOTER RECIBO

            //HABERES IZQUIERDA
            $pdf->SetFont('Helvetica', '', '7');
            $pdf->SetXY(95, 153);
            $pdf->Cell(8,8, number_format($total_haberes, 2, ',', '.'),8,8,"R");
            //DESCUENTOS IZQUIERDA
            $pdf->SetFont('Helvetica', '', '7');
            $pdf->SetXY(117, 153);
            $pdf->Cell(8,8, number_format($total_descuentos, 2, ',', '.'),8,8,"R");
            //NETO
            $neto = $total_haberes - $total_descuentos;
            $pdf->SetFont('Helvetica', '', '7');
            $pdf->SetXY(138, 153);
            $pdf->Cell(8,8, number_format($neto, 2, ',', '.'),8,8,"R");
            //DERECHA
            //HABERES
            $pdf->SetFont('Helvetica', '', '7');
            $pdf->SetXY(253, 153);
            $pdf->Cell(8,8, number_format($total_haberes, 2, ',', '.'),8,8,"R");
            //DESCUENTOS 
            $pdf->SetFont('Helvetica', '', '7');
            $pdf->SetXY(275, 153);
            $pdf->Cell(8,8, number_format($total_descuentos, 2, ',', '.'),8,8,"R");
            //NETO
            $neto = $total_haberes - $total_descuentos;
            $pdf->SetFont('Helvetica', '', '7');
            $pdf->SetXY(295, 153);
            $pdf->Cell(8,8, number_format($neto, 2, ',', '.'),8,8,"R");	

            $inicia = $inicia + 20;
            $paginas++;	
        
        }
        if(!$descarga)
        {
            $pdf->Output('I','recibo-'.$infoUsuario->legajo.'-'.$migweblq[0]->HABLIQ.'.pdf');
        }
        else
        {
            $pdf->Output('D','recibo-'.$infoUsuario->legajo.'-'.$migweblq[0]->HABLIQ.'.pdf');
        }
            

    }

    public function generateDG (Request $request, $liq)  
    {
        $legajo = $request->legajo ? substr(base64_decode($request->legajo), 0, 6) : Auth::user()->primario()->first()->A01A01;
        // Consultas SQL usando Query Builder
        $cabecera = Migweba::where('A01A01', $legajo)
            ->first();

        $Log = new Log();
        $Log->usuario = Auth::user()->Usuarios;  // o como lo tengas
        $Log->dni     = Auth::user()->dni;
        $Log->menu    = 'Haberes - visualizacion de detalle de ganancias';
        $Log->accion  = $liq;
        $Log->fecha   = date('Y-m-d H:i:s');
        $Log->save();

        $ganancias = $cabecera->ganancias()
            ->where('HABLIQ', $liq)
            ->first();

        if (!$cabecera|| !$ganancias) {
            return redirect()->back()->withErrors(['error' => 'Datos no encontrados']);
        }

        // Cálculos adicionales
        $valorHijos = $ganancias->A07A67 != 0 ? $ganancias->A07A67 / $ganancias->A07A08 : 0;
        $valorFamiliares = $ganancias->A07A49 != 0 ? $ganancias->A07A49 / $ganancias->A07A48 : 0;
        $importeSujetoARetenciones = $ganancias->A07A47 - $ganancias->A07A46 - $ganancias->A07A45 - $ganancias->A07M98;
        $porcentajeSobreExcedente = ($importeSujetoARetenciones - $ganancias->A07A36) * $ganancias->A07A03 / 100;
        $impuestoMesDiferido = $ganancias->A07A63 + $ganancias->A07A65;

        // Crear el PDF
        $pdf = new \FPDF('L', 'mm', 'Legal');
        $pdf->AddPage();
        $pdf->SetFont('Helvetica', '', 10);

        $pdf->image(parse_url('/var/www/autoconsulta_v3/storage/app/fondo_recibo/Fondo_detalle_ganancias_general.png', PHP_URL_PATH),20,-5,0);

        // Configurar encabezado
        $this->addHeader($pdf, $cabecera, $ganancias);

        // Agregar detalles
        $yDerecha = 28;
        $yIzquierda = 29;
        $sumaY = 5.5;

        // Conyuge
        $this->addRow($pdf, "Cónyuge", '', '', $ganancias->A07A16, $yDerecha, $yIzquierda);
        $yDerecha += $sumaY;
        $yIzquierda += $sumaY;

        // Hijos
        $this->addRow($pdf, "Hijos", $ganancias->A07A08, $valorHijos, $ganancias->A07A67, $yDerecha, $yIzquierda);
        $yDerecha += $sumaY;
        $yIzquierda += $sumaY;

        // Familiares a cargo
        $this->addRow($pdf, "Familiares a cargo", $ganancias->A07A48, $valorFamiliares, $ganancias->A07A49, $yDerecha, $yIzquierda);
        $yDerecha += $sumaY;
        $yIzquierda += $sumaY;

        // Cuota Medica
        $this->addRow($pdf, "Cuota Medica", '', $ganancias->A07A14, $ganancias->A07A14, $yDerecha, $yIzquierda);
        $yDerecha += $sumaY;
        $yIzquierda += $sumaY;

        // Sepelios
        $this->addRow($pdf, "Sepelios", '', $ganancias->A07A04, $ganancias->A07A04, $yDerecha, $yIzquierda);
        $yDerecha += $sumaY;
        $yIzquierda += $sumaY;

        // Seguros
        $this->addRow($pdf, "Seguros", '', $ganancias->A07A69, $ganancias->A07A69, $yDerecha, $yIzquierda);
        $yDerecha += $sumaY;
        $yIzquierda += $sumaY;

        // Otras
        $this->addRow($pdf, "Otras", '', $ganancias->A07A66, $ganancias->A07A66, $yDerecha, $yIzquierda);
        $yDerecha += $sumaY;
        $yIzquierda += $sumaY;

        // Retiro Privado
        $this->addRow($pdf, "Retiro Privado", '', $ganancias->A07A70, $ganancias->A07A70, $yDerecha, $yIzquierda);
        $yDerecha += $sumaY;
        $yIzquierda += $sumaY;

        // Donaciones
        $this->addRow($pdf, "Donaciones", '', $ganancias->A07A06, $ganancias->A07A06, $yDerecha, $yIzquierda);
        $yDerecha += $sumaY;
        $yIzquierda += $sumaY;

        // Total deducible (1)
        $this->addRow($pdf, "Total deducible (1)", '', '', $ganancias->A07A45, $yDerecha, $yIzquierda);
        $yDerecha += $sumaY;
        $yIzquierda += $sumaY;

        // SAC y otros prop. aplicado mes
        $this->addRow($pdf, "Sac y otros Prop. aplicado mes", '', '', $ganancias->A07SAC, $yDerecha, $yIzquierda);
        $yDerecha += $sumaY;
        $yIzquierda += $sumaY;

        // Haberes del mes
        $this->addRow($pdf, "Haberes del mes", '', '', $ganancias->A07A44, $yDerecha, $yIzquierda);
        $yDerecha += $sumaY;
        $yIzquierda += $sumaY;

        // Haberes acumulados
        $this->addRow($pdf, "Haberes acumulados", '', '', $ganancias->A07A57, $yDerecha, $yIzquierda);
        $yDerecha += $sumaY ;
        $yIzquierda += $sumaY;

        // Haberes otra empresa
        $this->addRow($pdf, "Haberes otra empresa", '', '', $ganancias->A07A58, $yDerecha, $yIzquierda);
        $yDerecha += $sumaY;
        $yIzquierda += $sumaY;

        // Deducciones del mes
        $this->addRow($pdf, "Deducciones del mes", '', '', $ganancias->A07A43, $yDerecha, $yIzquierda);
        $yDerecha += $sumaY;
        $yIzquierda += $sumaY;

        // Deducciones acumuladas
        $this->addRow($pdf, "Deducciones acumuladas", '', '', $ganancias->A07A51, $yDerecha, $yIzquierda);
        $yDerecha += $sumaY;
        $yIzquierda += $sumaY;

        // Deducciones otra empresa
        $this->addRow($pdf, "Deducciones otra empresa", '', '', $ganancias->A07A52, $yDerecha, $yIzquierda);
        $yDerecha += $sumaY + $sumaY;
        $yIzquierda += $sumaY + $sumaY;

        // Haberes acumulados (cálculo impuesto)
        $this->addRow($pdf, "Haberes acumulados", '(+)', '', $ganancias->A07A47, $yDerecha, $yIzquierda);
        $yDerecha += $sumaY;
        $yIzquierda += $sumaY;

        // Descuentos Acumulados
        $this->addRow($pdf, "Descuentos Acumulados", '(-)', '', $ganancias->A07A46, $yDerecha, $yIzquierda);
        $yDerecha += $sumaY;
        $yIzquierda += $sumaY;

        // Total deducible (1)
        $this->addRow($pdf, "Total deducible (1)", '(-)', '', $ganancias->A07A45, $yDerecha, $yIzquierda);
        $yDerecha += $sumaY;
        $yIzquierda += $sumaY;

        // Min.no imp. + ded.especial
        $this->addRow($pdf, "Min.no imp. + ded.especial", '(-)', '', $ganancias->A07M98, $yDerecha, $yIzquierda);
        $yDerecha += $sumaY;
        $yIzquierda += $sumaY;

        // Importe sujeto a retenciones
        $this->addRow($pdf, "Importe sujeto a retenciones", '', '', $importeSujetoARetenciones, $yDerecha, $yIzquierda);
        $yDerecha += $sumaY;
        $yIzquierda += $sumaY;

        // Valor Fijo
        $this->addRow($pdf, "Valor Fijo", '', '', $ganancias->A07A24, $yDerecha, $yIzquierda);
        $yDerecha += $sumaY;
        $yIzquierda += $sumaY;

        // % Sobre excedente de
        $this->addRow($pdf, "% Sobre excedente de", $ganancias->A07A36, $ganancias->A07A03, $porcentajeSobreExcedente, $yDerecha, $yIzquierda);
        $yDerecha += $sumaY;
        $yIzquierda += $sumaY;

        // Total impuesto
        $this->addRow($pdf, "Total impuesto", '', '', $ganancias->A07A33, $yDerecha, $yIzquierda);
        $yDerecha += $sumaY;
        $yIzquierda += $sumaY;

        // Impuesto diferido
        $this->addRow($pdf, "Impuesto diferido", '', '', $ganancias->A07A63, $yDerecha, $yIzquierda);
        $yDerecha += $sumaY;
        $yIzquierda += $sumaY;

        // Total impuesto retenido (-)
        $this->addRow($pdf, "Total impuesto retenido (-)", '', '', $ganancias->A07A31, $yDerecha, $yIzquierda);
        $yDerecha += $sumaY;
        $yIzquierda += $sumaY;

        // Impuesto a retener mes
        $this->addRow($pdf, "Impuesto a retener mes", '', '', $ganancias->A07A65, $yDerecha, $yIzquierda);
        $yDerecha += $sumaY;
        $yIzquierda += $sumaY -0.7;

        // Impuesto del mes + diferido
        $this->addRow($pdf, "Impuesto del mes + diferido", '', '', $impuestoMesDiferido, $yDerecha, $yIzquierda);

        // Salida del PDF
        $pdf->Output('I', 'detalle_ganancias_' . Auth::user()->dni . '_' . $liq . '.pdf');
    }

    private function addHeader($pdf, $cabecera, $periodo)
    {
        $mostrarmes = [
            "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
            "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
        ];

        // derecha
        $pdf->SetXY(71, 6);
        $pdf->Write(8, $cabecera->legajo);

        $pdf->SetXY(96, 6);
        $pdf->Write(8, $cabecera->cuit);

        $pdf->SetXY(71, 12);
        $pdf->Write(8, $cabecera->nombre);

        $pdf->SetXY(136, 12);
        $pdf->Write(8, $mostrarmes[$periodo->HABMES - 1] . " " . $periodo->HABANIO);

        // izquierda
        $pdf->SetXY(222,7);
        $pdf->Write(8, $cabecera->legajo);

        $pdf->SetXY(247,7);
        $pdf->Write(8, $cabecera->cuit);

        $pdf->SetXY(222,13);
        $pdf->Write(8, $cabecera->nombre);

        $pdf->SetXY(287,13);
        $pdf->Write(8, $mostrarmes[$periodo->HABMES - 1] . " " . $periodo->HABANIO);

    }

    private function addRow($pdf, $label, $cantidad, $valor, $impuesto, $yDerecha, $yIzquierda)
    {
        // Derecha
        $pdf->SetXY(32, $yDerecha);
        $pdf->Write(8, utf8_decode($label));

        $pdf->SetXY(93, $yDerecha);
        $pdf->Write(8, $cantidad);

        $pdf->SetXY(112, $yDerecha);
        $pdf->Write(8, $valor);

        $pdf->SetXY(136, $yDerecha);
        $pdf->Write(8, number_format($impuesto, 2));

        // Izquierda
        $pdf->SetXY(182, $yIzquierda);
        $pdf->Write(8, utf8_decode($label));

        $pdf->SetXY(243, $yIzquierda);
        $pdf->Write(8, $cantidad);

        $pdf->SetXY(262, $yIzquierda);
        $pdf->Write(8, $valor);

        $pdf->SetXY(287, $yIzquierda);
        $pdf->Write(8, number_format($impuesto, 2));
    }

    public function f1359(Request $request)
    {
        $legajo = $request->legajo ? substr(base64_decode($request->legajo), 0, 6) : Auth::user()->primario()->first()->A01A01;
        $infoUsuario = Migweba::where('A01A01', $legajo)
                        ->first();
        $formulario = F1359::where('LEGAJO', $infoUsuario->A01A01)
                        ->first();

        // Create a new PDF instance
        $pdf = new PDF();
        $pdf->AddPage();
        $pdf->SetFont('Arial', '', 10);

        // Section: Beneficiary and Agent Information
        $pdf->Cell(0, 10, 'Fecha: 30/04/'.$formulario->anio.'', 0, 1);
        $pdf->Cell(0, 10, 'Beneficiario: '.$formulario->CUIL.', '.$infoUsuario->A01A02.'', 0, 1);
        $pdf->Cell(0, 10, 'Agente de Retencion: 30-54667611-7 MINISTERIO DE ECONOMIA', 0, 1);
        $pdf->Cell(0, 10, 'Periodo Fiscal: '.($formulario->anio-1).'', 0, 1);
        $request->legajo ? $pdf->Cell(0, 10, 'Legajo: '.$legajo.'', 0, 1) : "";
        $pdf->Ln(10);

        // Function to create a single-column table

        //funcion para crear el header de la tabla
        function createTableHeader($pdf, $header) {
            $pdf->SetFont('Arial', 'B', 8);
            $pdf->setFillColor(191, 191, 191);
            $pdf->Cell(0, 5, utf8_decode($header), 1, 1, 'L',1); // Header for descipcion column
        }
        //funcion para crear el body de la tabla
        function createTableBody($pdf, $data, $subheader) {
            $pdf->SetFont('Arial', 'B', 7);
            $pdf->setFillColor(217, 217, 217);
            $pdf->Cell(0, 5, utf8_decode($subheader), 1, 1, 'L',1); // Header for descipcion column

            $pdf->SetFont('Arial', '', 7.5);
            foreach ($data as $row) {
                $pdf->Cell(0, 5, utf8_decode($row['descipcion']), 1, 0, 'L'); // descipcion column
                $pdf->Cell(0, 5, '$'.number_format(utf8_decode($row['importe']), 2, ',', '.'), 1, 1, 'R'); // importe column
            }
        }
        function createSingleColumnTable($pdf, $header, $data) {
            $pdf->SetFont('Arial', 'B', 8);
            $pdf->setFillColor(191, 191, 191);
            $pdf->Cell(0, 5, utf8_decode($header), 1, 1, 'L',1); // Header for descipcion column

            $pdf->SetFont('Arial', '', 7.5);
            foreach ($data as $row) {
                $pdf->Cell(0, 5, utf8_decode($row['descipcion']), 1, 0, 'L'); // descipcion column
                $pdf->Cell(0, 5, '$'.number_format(utf8_decode($row['importe']), 2, ',', '.'), 1, 1, 'R'); // importe column
            }
        }

        // SECCION: REMUNERACIONES GRAVADAS POR EL AGENTE DE RETENCION
        $rbnh = $formulario->R03C03 + $formulario->R03C04;
        $SAC = $formulario->R03C05 + $formulario->R03C06;
        $header = 'REMUNERACIONES GRAVADAS';
        $subheader = 'Abonadas por el agente de retención';
        $data = array(
            array('descipcion' => 'Remuneración bruta y no habituales', 'importe' => $rbnh),
            array('descipcion' => 'SAC', 'importe' => $SAC),
            array('descipcion' => 'Ajustes de Períodos Anteriores sobre Remuneraciones Gravadas', 'importe' => $formulario->R03C11),
        );

        createTableHeader($pdf, $header);
        createTableBody($pdf, $data, $subheader);

        $oerbnh = $formulario->R03C07 + $formulario->R03C08;
        $oeSAC = $formulario->R03C09 + $formulario->R03C10;
        $subheader = 'Otros Empleos';
        $data = array(
            array('descipcion' => 'Otros Empleos - Remuneración Bruta y no habituales', 'importe' => $oerbnh),
            array('descipcion' => 'Otros Empleos - SAC', 'importe' => $oeSAC),
            array('descipcion' => 'Otros Empleos - Ajustes de Períodos Anteriores sobre Remuneraciones Gravadas', 'importe' => $formulario->R03C12),
            array('descipcion' => 'TOTAL REMUNERACIÓN GRAVADA', 'importe' => $formulario->R03C13),
        );

        createTableBody($pdf, $data, $subheader);

        // SECCION: REMUNERACIONES EXENTAS o NO ALCANZADAS
        $header = 'REMUNERACIONES EXENTAS o NO ALCANZADAS';
        $subheader = 'Abonadas por el agente de retención';
        $data = array(
            array('descipcion' => 'Asignaciones Familiares', 'importe' => $formulario->R04C03),
            array('descipcion' => 'Intereses por préstamos al empleador', 'importe' => $formulario->R04C04),
            array('descipcion' => 'Indemnizaciones establecidas en los inc. c), d) y e) del Apartado"A"- Anexo II de la RG 4003/2017', 'importe' => $formulario->R04C05),
            array('descipcion' => 'Remuneraciones bajo el Art. 1° de la Ley N° 19.640 "Territorio Nacional de Tierra del Fuego A.I.A.S."', 'importe' => $formulario->R04C06),
            array('descipcion' => 'Remuneraciones bajo el CCT 396/2204 "Petroleros → Personal de Pozo"- Art. 1° Ley N° 26.176', 'importe' => $formulario->R04C07),
            array('descipcion' => 'Cursos y Seminarios establecidos en el inc. o) del Apartado"A"- Anexo II de la RG 4003/2017', 'importe' => $formulario->R04C08),
            array('descipcion' => 'Indumentaria y equipamiento provistos por el empleador', 'importe' => $formulario->R04C09),
            array('descipcion' => 'Ajustes de Períodos Anteriores sobre Remuneraciones Exentas o No Alcanzadas', 'importe' => $formulario->R04C10),
            array('descipcion' => 'Remuneraciones del Poder Judicial no alcanzadas por el segundo párrafo del Inc a) del Art. 82 de la LIG', 'importe' => $formulario->R04C21),
        );
        createTableHeader($pdf, $header);
        createTableBody($pdf, $data, $subheader);

        $subheader = 'Otros Empleos';
        $data = array(
            array('descipcion' => 'Otros Empleos - Asignaciones Familiares', 'importe' => $formulario->R04C11),
            array('descipcion' => 'Otros Empleos - Intereses por préstamos al empleador', 'importe' => $formulario->R04C12),
            array('descipcion' => 'Otros Empleos - Indemnizaciones establecidas en los inc. c), d) y e) del Apartado "A" - Anexo II de la RG 4003/2017', 'importe' => $formulario->R04C13),
            array('descipcion' => 'Otros Empleos - Remuneraciones bajo el Art. 1° de la Ley N° 19.640 "Territorio Nacional de Tierra del Fuego A.I.A.S."', 'importe' => $formulario->R04C14),
            array('descipcion' => 'Otros Empleos - Remuneraciones bajo el CCT 396/2204 "Petroleros → Personal de Pozo" - Art. 1° Ley N° 26.176', 'importe' => $formulario->R04C15),
            array('descipcion' => 'Otros Empleos - Cursos y Seminarios establecidos en el inc. o) del Apartado "A" - Anexo II de la RG 4003/2017', 'importe' => $formulario->R04C16),
            array('descipcion' => 'Otros Empleos - Indumentaria y equipamiento provistos por el empleador', 'importe' => $formulario->R04C17),
            array('descipcion' => 'Otros Empleos - Ajustes de Períodos Anteriores sobre Remuneraciones Exentas o No Alcanzadas', 'importe' => $formulario->R04C18),
            array('descipcion' => 'Otros Empleos - Remuneraciones del Poder Judicial no alcanzadas por el segundo párrafo del Inc a) del Art. 82 de la LIG', 'importe' => $formulario->R04C22),
            array('descipcion' => 'TOTAL REMUNERACIÓN NO GRAVADA / NO ALCANZADA / EXENTA', 'importe' => $formulario->R04C19),
            array('descipcion' => 'TOTAL REMUNERACIONES', 'importe' => $formulario->R04C20),
        );
        createTableBody($pdf, $data, $subheader);

        // SECCION: Deducciones Generales
        $header = 'DEDUCCIONES GENERALES';
        $data = array(
            array('descipcion' => 'Aportes para fondos de Jubilaciones, retiros, pensiones o subsidios - ANSES', 'importe' => $formulario->R05C03),
            array('descipcion' => 'Otros Empleos - Aportes para fondos de Jubilaciones, retiros, pensiones o subsidios - ANSES', 'importe' => $formulario->R05C04),
            array('descipcion' => 'Aportes para fondos de Jubilaciones, retiros, pensiones o subsidios - Cajas Previsionales Provinciales, Municipales o para Profesionales', 'importe' => $formulario->R05C05),
            array('descipcion' => 'Otros Empleos - Aportes para fondos de Jubilaciones, retiros, pensiones o subsidios - Cajas Previsionales Provinciales, Municipales o para Profesionales', 'importe' => $formulario->R05C06),
            array('descipcion' => 'Aportes a Obras Sociales', 'importe' => $formulario->R05C07),
            array('descipcion' => 'Otros Empleos - Aportes a Obras Sociales', 'importe' => $formulario->R05C08),
            array('descipcion' => 'Cuotas Sindicales', 'importe' => $formulario->R05C09),
            array('descipcion' => 'Otros Empleos - Cuotas Sindicales', 'importe' => $formulario->R05C10),
            array('descipcion' => 'Cuotas Médico Asistenciales', 'importe' => $formulario->R05C11),
            array('descipcion' => 'Primas de Seguro para el caso de Muerte', 'importe' => $formulario->R05C12),
            array('descipcion' => 'Seguro de Muerte/Mixtos Sujetos al control de la SSN', 'importe' => $formulario->R05C13),
            array('descipcion' => 'Adquisición de Cuotapartes de FCI con fines de Retiro', 'importe' => $formulario->R05C14),
            array('descipcion' => 'Gastos de Sepelio', 'importe' => $formulario->R05C15),
            array('descipcion' => 'Amortización Impositiva e Intereses por adquisición de Rodados para Corredores y Viajantes de Comercio', 'importe' => $formulario->R05C16),
            array('descipcion' => 'Donaciones a Fiscos Nac./Prov./Mun./Inst. Art. 26 Inc e) y f) LIG', 'importe' => $formulario->R05C17),
            array('descipcion' => 'Alquileres de Inmuebles destinados a Casa-Habitación para Inquilinos No Propietarios - Art. 85 inc. h) - 40%', 'importe' => $formulario->R05C18),
            array('descipcion' => 'Descuentos Obligatorios por Ley Nacional, Provincial o Municipal', 'importe' => $formulario->R05C19),
            array('descipcion' => 'Honorarios por Servicios de Asistencia Sanitaria, Médica y Paramédica', 'importe' => $formulario->R05C20),
            array('descipcion' => 'Intereses Créditos Hipotecarios', 'importe' => $formulario->R05C21),
            array('descipcion' => 'Aportes al Cap.Soc./Fondo Riesgo de Socios Protectores de SGR', 'importe' => $formulario->R05C22),
            array('descipcion' => 'Empleados del Servicio Doméstico', 'importe' => $formulario->R05C23),
            array('descipcion' => 'Cajas Complementarias de Previsión', 'importe' => $formulario->R05C24),
            array('descipcion' => 'Fondos Compensadores de Previsión', 'importe' => $formulario->R05C25),
            array('descipcion' => 'Otros Aportes para fondos de Jubilaciones, retiros, pensiones o subsidios - incluido ANSES Autónomos', 'importe' => $formulario->R05C26),
            array('descipcion' => 'Seguros de Retiro Privados -Sujetos al Control de la SSN', 'importe' => $formulario->R05C27),
            array('descipcion' => 'Indumentaria/ y Equipamiento -Uso exclusivo y carácter obligatorio - Adquiridos por empleado', 'importe' => $formulario->R05C28),
            array('descipcion' => 'Servicios y Herramientas con Fines Educativos para Cargas de Familia', 'importe' => $formulario->R05C29),
            array('descipcion' => 'Alquileres de Inmuebles destinados a Casa-Habitación para Inquilinos y Propietarios - Art. 85 inc. k) - 10%', 'importe' => $formulario->R05C30),
            array('descipcion' => 'Antártida Argentina - Adicional remunerativo para personal civil y militar', 'importe' => $formulario->R05C31),
            array('descipcion' => 'Actores - Retribución pagada a los representantes - RG 2442/08', 'importe' => $formulario->R05C32),
            array('descipcion' => 'TOTAL DEDUCCIONES GENERALES', 'importe' => $formulario->R05C33),
        );

        createSingleColumnTable($pdf, $header, $data);

        // SECCION: DEDUCCIONES PERSONALES
        $header = 'DEDUCCIONES PERSONALES';
        $data = array(
            array('descipcion' => 'Ganancia No Imponible', 'importe' => $formulario->R06C03),
            array('descipcion' => 'Cargas de familia', 'importe' => $formulario->R06C11),
            array('descipcion' => 'Deducción Especial', 'importe' => $formulario->R06C12),
            array('descipcion' => 'Deducción especial 2do párrafo artículo 30 de la ley del gravamen (12° parte)', 'importe' => $formulario->R06C13),
            array('descipcion' => 'Deducción Específica', 'importe' => $formulario->R06C14),
            array('descipcion' => 'TOTAL DEDUCCIONES PERSONALES', 'importe' => $formulario->R06C15),
        );

        createSingleColumnTable($pdf, $header, $data);


        //switch para porcentajes de la alicuota
        switch ($formulario->R08C04) {
            case 0:
                $alicuota = '0%';
                break;
            case 1:
                $alicuota = '5%';
                break;
            case 2:
                $alicuota = '9%';
                break;
            case 3:
                $alicuota = '12%';
                break;
            case 4:
                $alicuota = '15%';
                break;
            case 5:
                $alicuota = '19%';
                break;
            case 6:
                $alicuota = '23%';
                break;
            case 7:
                $alicuota = '27%';
                break;
            case 8:
                $alicuota = '31%';
                break;
            case 9:
                $alicuota = '35%';
                break;
            default:
                $alicuota = 'No definido';
        }


        // Section: Determinacion del Impuesto
        $header = 'DETERMINACIÓN DEL IMPUESTO';
        $data = array(
            array('descipcion' => 'REMUNERACIÓN SUJETA A IMPUESTO', 'importe' => $formulario->R08C03),
            array('descipcion' => 'Alícuota aplicable artículo 94 de la Ley de Impuesto a las Ganancias', 'importe' => $alicuota),
            array('descipcion' => 'IMPUESTO DETERMINADO', 'importe' => $formulario->R08C05),
            array('descipcion' => 'Impuesto retenido', 'importe' => $formulario->R08C06),
            // array('descipcion' => 'Periodo 2024 - Pago a Cuenta Art. 8° del Decreto 652/24 - Impuesto Retenido conforme a la Ley 27.725', 'importe' => '$'.$result->R08C07),
            // array('descipcion' => 'Período 2024 - Diferencia Art. 83 de la Ley 27.743 - "Deducción Especial" según Art. 8° del Decreto 652/2024', 'importe' => '$'.$result->R08C08),
            array('descipcion' => 'Pagos a cuenta', 'importe' => $formulario->R08C07),
            array('descipcion' => 'SALDO A PAGAR', 'importe' => $formulario->R08C09),
        );

        createSingleColumnTable($pdf, $header, $data);

        // Output the PDF
        $pdf->Output('I', 'CERTIFICADO-F-1359.pdf');
    }

    
}

    
