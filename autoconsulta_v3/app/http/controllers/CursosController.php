<?php

class CursosController extends Controller
{

    public function index(Request $request)
    {
        $legajo = $request->legajo ? substr(base64_decode($request->legajo), 0, 6) : Auth::user()->primario()->first()->A01A01;
        $infoUsuario  = Migweba::where('A01A01', $legajo)
                    ->first();

        $Log = new Log();
        $Log->usuario = Auth::user()->Usuarios;  // o como lo tengas
        $Log->dni     = Auth::user()->dni;
        $Log->menu    = 'Cursos - Capacitacion';
        $Log->accion  = 'ingreso menu cursos';
        $Log->fecha   = date('Y-m-d H:i:s');
        $Log->save();
        
        $cursos =  $infoUsuario->cursos()->paginate(15);

        Paginator::useBootstrapFour();
        
        if($request->legajo){
            $legajo_coded = $request->legajo;
            return view('gerencial.cursos', compact("cursos","infoUsuario","legajo_coded"));
        }
        return view('cursos', compact('cursos'));

    }

    public function carrera(Request $request, $activo)
    {
        $legajo = $request->legajo ? substr(base64_decode($request->legajo), 0, 6) : Auth::user()->primario()->first()->A01A01;
        $infoUsuario  = Migweba::where('A01A01', $legajo)
                    ->first();
        $urlSalida = ' https://sv3000-prod.mecon.gob.ar/Consulta_datos_generales/proceso/dni.php';
        $active = $activo;
        $usarPost = true;
        $subtab = 'carrera';

        $Log = new Log();
        $Log->usuario = Auth::user()->Usuarios;  // o como lo tengas
        $Log->dni     = Auth::user()->dni;
        $Log->menu    = 'Cursos - Carrera';
        $Log->accion  = 'ingreso menu cursos';
        $Log->fecha   = date('Y-m-d H:i:s');
        $Log->save();

        if($request->legajo){
            $legajo_coded = $request->legajo;
            return view('gerencial.verificar-datos', compact("infoUsuario","active","urlSalida","usarPost","subtab","legajo_coded"));
        }
        return view('verificar-datos', compact("infoUsuario","active","urlSalida","usarPost","subtab"));
    }

}
