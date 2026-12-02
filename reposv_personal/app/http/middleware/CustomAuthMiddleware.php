<?php

class CustomAuthMiddleware
{
    public function handle($request, $next, $guard = null)
    {
        if (in_array(Route::currentRouteName(), ['tablero', 'habilitaciones'])) {
            $_SESSION['reposv_personal_referer'] = Route::currentRouteName();
        }

        if (!isset($_SESSION['reposv_personal_auth'])) {
            return redirect('login');
        }

        return $next($request);
    }

    public function login()
    {
        return view('auth.login');
    }

    public function loginConfirm(Request $request)
    {
        unset($_SESSION['reposv_personal_auth']);
        $usuarios = config('reposv.usuarios');

        if ($request->username && isset($usuarios[$request->username])) {
            if ($usuarios[$request->username] == $request->password) {
                $_SESSION['reposv_personal_auth'] = $request->username;
                return to_route($_SESSION['reposv_personal_referer']);
            }
        }

        return back()->with('error', 'Las credenciales ingresadas son incorrectas');
    }

    public function logout()
    {
        unset($_SESSION['reposv_personal_auth']);
        return to_route('login');
    }
}
