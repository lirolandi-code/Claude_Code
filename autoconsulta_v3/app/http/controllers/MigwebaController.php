<?php

/**
 * @Author: Romeo Brian
 * @Date:   2024-04-18 16:47:53
 * @Last Modified by:  Romeo Brian
 * @Last Modified time: 2024-04-18 16:51:39
 * @Description:""
 */

class MigwebaController extends Controller
{
    /**
     * Display a listing of the resource.
     */
    public function index()
    {
        $primario = Auth::user()->primario()->first()->A01A01;    
        $infoUsuario  = Migweba::where('A01A01', Auth::user()->primario()->first()->A01A01)->first();
        $usrpa01 = Migweba::where('A01A01', $primario)->first();
        //$infoUsuario  = Migweba::all();
        /*$infoUsuario = DB::table('migweba')
                        ->where('nro_doc', Auth::user()->dni)
                        ->first();*/
        //dd($infoUsuario);
        $Log = new Log();
        $Log->usuario = Auth::user()->Usuarios;  // o como lo tengas
        $Log->dni     = Auth::user()->dni;
        $Log->menu    = 'Datos personales - general';
        $Log->accion  = '';
        $Log->fecha   = date('Y-m-d H:i:s');
        $Log->save();

        $domicilios = $infoUsuario->domicilio()->first();
        $estudios = $infoUsuario->estudios()->first();
        $datosBasicos = $infoUsuario->datosBasicos()->first();
        $usrpo10 = $infoUsuario->usrpo10()->first();

        return view('general', compact("infoUsuario", "datosBasicos","domicilios", "estudios", "usrpo10","usrpa01", "primario"));
    }

    /**
     * Show the form for creating a new resource.
     */
    public function consultaDatos($activo)
    {

        $infoUsuario  = Migweba::where('A01A22', Auth::user()->dni)
                    ->first();
        $urlSalida = 'https://sv3000.mecon.gob.ar/Consulta_datos_generales/proceso/dni.php';
        $active = $activo;
        $usarPost = true;
        $subtab = 'personal';

        $Log = new Log();
        $Log->usuario = Auth::user()->Usuarios;  // o como lo tengas
        $Log->dni     = Auth::user()->dni;
        $Log->menu    = 'Datos personales - consulta datos generales';
        $Log->accion  = '';
        $Log->fecha   = date('Y-m-d H:i:s');
        $Log->save();

        return view('verificar-datos', compact("infoUsuario","active","urlSalida","usarPost","subtab"));
    }

    /**
     * Store a newly created resource in storage.
     */
    public function store(Request $request)
    {
        //
    }

    /**
     * Display the specified resource.
     */
    public function show(Migweba $migweba)
    {
        //
    }

    /**
     * Show the form for editing the specified resource.
     */
    public function edit(Migweba $migweba)
    {
        //
    }

    /**
     * Update the specified resource in storage.
     */
    public function update(Request $request, Migweba $migweba)
    {
        //
    }

    /**
     * Remove the specified resource from storage.
     */
    public function destroy(Migweba $migweba)
    {
        //
    }
}
