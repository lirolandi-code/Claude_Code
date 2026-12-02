<?php

class ContratoController extends Controller
{

    public function index(Request $request)
    {
        $legajo = $request->legajo ? substr(base64_decode($request->legajo), 0, 6) : Auth::user()->primario()->first()->A01A01; 
        $infoUsuario  = Migweba::where('A01A01', $legajo)
                    ->first();

        $Log = new Log();
        $Log->usuario = Auth::user()->Usuarios;  // o como lo tengas
        $Log->dni     = Auth::user()->dni;
        $Log->menu    = 'Contratos';
        $Log->accion  = 'ingreso menu contratos';
        $Log->fecha   = date('Y-m-d H:i:s');
        $Log->save();

        
        // $legajo = $infoUsuario->A01A01;
        
        // $contrato =  $infoUsuario->contrato()->orderByDesc('S08Y19')->first();

        // Paginator::useBootstrapFour();

        $autorizacion = Usrps24::where('S24A01', $legajo)->selectRaw('1 AS AUT')->get();

        //($autorizacion);
        if($request->legajo) {
            $legajo_coded = $request->legajo;
            return view('gerencial.contratos', compact("infoUsuario", "legajo_coded","legajo"));
        }
        return view('contratos', compact('legajo','autorizacion'));
    }

}
