<?php

/**
 * @Author: Romeo Brian
 * @Date:   2024-04-18 16:47:53
 * @Last Modified by:  Romeo Brian
 * @Last Modified time: 2024-04-18 16:51:39
 * @Description:""
 */

class TabsController extends Controller
{
    public $url = ' https://sv3000-prod.mecon.gob.ar/';

    public function tabs(Request $request, $gap, $tipo, $edit = false, $activo, $menu)
	{
		$legajo = $request->legajo ? substr(base64_decode($request->legajo), 0, 6) : Auth::user()->primario()->first()->A01A01;
        $infoUsuario  = Migweba::where('A01A01', $legajo)
                    ->first();

		
		if($tipo == 'D'){
			if($edit){
				$urlSalida = $this->url."gaps/".$gap."/agente.php?edit=true&legajo=".$infoUsuario->A01A01."&iframe=1";
			}
			else{
				$urlSalida = $this->url."gaps/".$gap."/agente.php?legajo=".$infoUsuario->A01A01."&iframe=1";
			}
		}
		else{
			$urlSalida = $this->url."gaps/".$gap."/registros.php?legajo=".$infoUsuario->A01A01."&iframe=1";
		}

		$subtab = $menu;

		$active = $activo;
		
		if($request->legajo){
            $legajo_coded = $request->legajo;
            return view('gerencial.verificar-datos', compact("infoUsuario","active","urlSalida","subtab","legajo_coded"));
        }
        return view('verificar-datos', compact('urlSalida','active','subtab'));
	}
}
