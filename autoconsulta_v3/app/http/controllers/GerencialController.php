<?php

/**
 * @Author: Romeo Brian
 * @Date:   2024-04-18 16:47:53
 * @Last Modified by:  Romeo Brian
 * @Last Modified time: 2024-04-18 16:51:39
 * @Description:""
 */

class GerencialController extends Controller
{
    /**
     * Display a listing of the resource.
     */
    public function index(Request $request)
    {
        $legajo_coded = $request->legajo;
        $legajo_decode = base64_decode($request->legajo);
        $legajo = substr($legajo_decode, 0, 6);
        $primario = $legajo;
        
        $urlSalida = ' https://sv3000-prod.mecon.gob.ar/Consulta_datos_generales/proceso/dni.php';
        $usarPost = true;
        $subtab = 'personal';
        
        $infoUsuario  = Migweba::where('A01A01', $primario)->first();
        $usrpa01 = Migweba::where('A01A01', $primario)->first();
        // dd($infoUsuario);

        $domicilios = $infoUsuario->domicilio()->first();
        $estudios = $infoUsuario->estudios()->first();
        $datosBasicos = $infoUsuario->datosBasicos()->first();
        $usrpo10 = $infoUsuario->usrpo10()->first();

        return view('gerencial.general', compact("infoUsuario", "datosBasicos","domicilios", "estudios", "usrpo10","usrpa01", "primario","urlSalida","usarPost","subtab","legajo_coded"));
    }

    /**
     * Show the form for creating a new resource.
     */
    public function consultaDatos($activo)
    {

        $infoUsuario  = Migweba::where('A01A22', Auth::user()->dni)
                    ->first();
        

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
