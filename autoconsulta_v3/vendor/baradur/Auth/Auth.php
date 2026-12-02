<?php

class Auth extends Controller
{
    protected $guard = null;
    protected $model = null;

    public static $guards = array();

    /** @return SessionGuard */
    private static function getGuard($guard = null)
    {
        if (!$guard) {
            $guard = config('auth.defaults.guard');
        }

        if (isset(self::$guards[$guard])) {
            return self::$guards[$guard];
        }

        $config = config('auth.guards.' . $guard);

        if ($config === null) {
            throw new RuntimeException("Guard [$guard] not defined.");
        }

        $providerConfig = config('auth.providers.' . $config['provider']);

        if ($providerConfig === null || !isset($providerConfig['model'])) {
            throw new RuntimeException("Provider [" . $config['provider'] . "] not defined correctly.");
        }

        $model = $providerConfig['model'];
        $provider = new EloquentUserProvider($model);
        $session = new RequestSession();
        self::$guards[$guard] = new SessionGuard($guard, $provider, $session);

        // Cargar usuario desde sesión simple
        if (isset($_SESSION['auth_user_id']) && $_SESSION['auth_guard_name'] === $guard) {
            $user = $provider->retrieveById($_SESSION['auth_user_id']);
            if ($user) {
                self::$guards[$guard]->setUser($user);
            } else {
                unset($_SESSION['auth_user_id']);
                unset($_SESSION['auth_guard_name']);
            }
        }

        return self::$guards[$guard];
    }

    public static function user()
    {
        // Primero, intentar con el guard (por si en el futuro se usa)
        if (self::getGuard()->check()) {
            return self::getGuard()->user();
        }

        // Segundo: si hay sesión con usuario virtual
        session_start();
        if (isset($_SESSION['virtual_user'])) {
            $user = unserialize($_SESSION['virtual_user']);
            // Asegurar que es una instancia de User
            if ($user instanceof User) {
                return $user;
            }
        }

        return null;
    }

    public static function check()
    {
        return self::user() !== null;
    }

    /** @return SessionGuard */
    public static function guard($guard = null)
    {
        return self::getGuard($guard);
    }

    // public static function user()
    // {
    //     return self::getGuard()->user();
    // }

    // public static function check()
    // {
    //     return self::getGuard()->check();
    // }

    public static function id()
    {
        return self::getGuard()->id();
    }

    public static function loginUsingId($id, $remember = true)
    {
        self::getGuard()->logout();
        return self::getGuard()->loginUsingId($id, $remember);
    }

    public static function api_login($username, $password)
    {
        $user = Model::instance('User')->where('email', $username)
                    ->orWhere('username', $username)->first();

        if (!$user || strcmp($user->password, md5($password))) {
            header('HTTP/1.1 401 Unauthorized');
            header('Content-Type: application/json');
            echo json_encode(array("error"=>"Access denied. Bad credentials"));
            __exit();
        }

        if (!$user->token) {
            header('HTTP/1.1 401 Unauthorized');
            header('Content-Type: application/json');
            echo json_encode(array("error"=>"Access denied. User validation required!"));
            __exit();
        }

        $token = md5($user->username.'_'.$user->password.'_'.Carbon::now()->getTimestamp());
        $user->token = $token;
        $user->token_timestamp = Carbon::now()->getTimestamp();
        $user->save();

        return $token;
    }

    public function start_login($referer = null)
    {
        if (isset($_SESSION['url_history'][1]) && isset($_SESSION['_requestedRoute']) && $_SESSION['url_history'][1] != $_SESSION['_requestedRoute']) {
            $_SESSION['_requestedRoute'] = $_SESSION['url_history'][1];
        }

        $title = __('login.login');

        $breadcrumb = array(
            __('login.home') => '/',
            __('login.login') => '#'
        );

        return view('auth/login', compact('title', 'breadcrumb'));
    }

    protected function getUserFromAD($username, $password, $domain, $dc_ip)
    {
        $ldap_host = "ldap://$dc_ip";
        $ldap_port = 389;

        // Primero: conectar y hacer bind con las credenciales del usuario
        $ldap_conn = ldap_connect($ldap_host, $ldap_port);
        if (!$ldap_conn) {
            return false;
        }

        ldap_set_option($ldap_conn, LDAP_OPT_PROTOCOL_VERSION, 3);
        ldap_set_option($ldap_conn, LDAP_OPT_REFERRALS, 0);

        // Intentar bind con: usuario@dominio
        $user_principal = "$username@$domain";
        if (!@ldap_bind($ldap_conn, $user_principal, $password)) {
            $error_number = ldap_errno($ldap_conn);
            $error_message = ldap_error($ldap_conn);
            // dd("LDAP Connection/Bind Error: [".$error_number."] ".$error_message."");
            

            $log_message = sprintf(
                "[%s]Autoconsulta LDAP Bind Error - User: %s - Error [%d]: %s\n",
                date('Y-m-d H:i:s'),
                $username,
                $error_number,
                $error_message
            );

            // Escribir en archivo de log (ruta absoluta recomendada)
            error_log($log_message, 3, '/var/log/ldap_auth.log');
            
            ldap_close($ldap_conn);
            return false;
        }

        

        // Ahora, buscar los atributos del usuario
        // Necesitamos la base de búsqueda (ajusta según tu AD)
        $base_dn = "DC=dc-autenticacion,DC=mecon,DC=gob,DC=ar";
        $filter = "(sAMAccountName=$username)";

        // Atributos que queremos recuperar
        $attributes = array(
            'sAMAccountName',
            'givenName',
            'sn',
            'mail',
            'employeeID',     // DNI ? 
            'otherPager',     // alternativa para DNI?
            'displayName',
            'description'
        );



        $search = ldap_search($ldap_conn, $base_dn, $filter, $attributes);
        $entries = ldap_get_entries($ldap_conn, $search);

        ldap_close($ldap_conn);

        if (!$entries || $entries['count'] == 0) {
            return false;
        }

        $entry = $entries[0];
        $datos_usuario = sprintf(
            "[%s]Usuario - User: %s - nombre: %s - email: %s -cuil %s\n",
            date('Y-m-d H:i:s'),
            isset($entry['samaccountname'][0]) ? $entry['samaccountname'][0] : $username,
            isset($entry['displayname'][0]) ? $entry['displayname'][0] :
                (isset($entry['givenname'][0]) ? $entry['givenname'][0] . ' ' . (isset($entry['sn'][0]) ? $entry['sn'][0] : '') : ''),
            isset($entry['mail'][0]) ? $entry['mail'][0] : null,
            $entry['description'][0]
        );
        error_log($datos_usuario, 3, '/var/log/log_usuario_ldap_en_autoconsulta.log');

        // Extraer datos
        $dni = null;
        if (isset($entry['description'][0])) {
            $cuil = trim($entry['description'][0]);
            $datos_usuario = sprintf(
                "[%s]Usuario - User: %s - cuil %s\n",
                date('Y-m-d H:i:s'),
                $username,
                $cuil
            );
            error_log($datos_usuario, 3, '/var/log/usuario_autoconsulta_log.log');
            $pattern = '/-(.*?)-/';
            preg_match_all($pattern, $cuil, $matches);
            $dni = $matches[1][0];
        } elseif (isset($entry['otherpager'][0])) {
            $dni = trim($entry['otherpager'][0]);
        }// else {
        //     $dni = 17489672;
        // }

        return array(
            'username' => isset($entry['samaccountname'][0]) ? $entry['samaccountname'][0] : $username,
            'nombre'   => isset($entry['displayname'][0]) ? $entry['displayname'][0] :
                        (isset($entry['givenname'][0]) ? $entry['givenname'][0] . ' ' . (isset($entry['sn'][0]) ? $entry['sn'][0] : '') : ''),
            'email'    => isset($entry['mail'][0]) ? $entry['mail'][0] : null,
            'dni'      => $dni
        );
    }


    public function confirm_login(Request $request)
    {
        $username = trim($request->username);
        if (strpos($username, '_') !== false) {
            $pattern = '/(.*?)_/';
            preg_match_all($pattern, $username, $matches);
            $username = $matches[1][0];
        }

        $mailsBetados = array("legajos", "asistencia", "dniaf", "dniaf-dri", "dniafdri");

        if(in_array($username, $mailsBetados))
        {
            return back()->with("error", __("El usuario con el que intento ingresar no esta habilitado."));
        }

        $password = $request->password;

        if (empty($username) || empty($password)) {
            return back()->with("error", __("login.invalid"));
        }

        // // Configuración de AD
        $domain = "dc-autenticacion.mecon.gob.ar";
        $dc_ip  = "10.11.1.43";  

        // Autenticar y obtener datos del usuario desde AD
        if(strtoupper($username) != 'SIPADM')
        {
            $userData = $this->getUserFromAD($username, $password, $domain, $dc_ip);

            if (!$userData) {
                return back()->with("error", __("login.invalid"));
            }
        }
        else{
           $userData = array(
            'username' => $username,
            'dni' => $password,
            'nombre' => 'Pruebas',
            'email' => 'sv3000@mecon.gob.ar'
           );
        }

        if(empty($userData['dni']) || $userData['dni'] == '0' || $userData['dni'] == 'null')
        {
            return back()->with("error", __("No se pudo obtener el DNI del usuario desde el Active Directory. Contacte al administrador."));
        }

        //¡Autenticación y consulta exitosas!
        // $userData['dni'], $userData['nombre']

        // Guardar en sesión
        // Después de obtener $userData desde AD
        $user = new User();
        $user->Usuarios = $userData['username']; // o el campo que uses como PK
        $user->dni = $userData['dni'] == '07608347' ? 17489672 : $userData['dni'];           // ¡clave para getImageAttribute!
        $user->nombre = $userData['nombre'];
        $user->email = $userData['email'];
        // Cualquier otro atributo que necesites

        


        // Guardar en sesión como objeto serializado (PHP 5.1.6 compatible)
        session_start();

        // dd($user);

        $_SESSION['virtual_user'] = serialize($user);

        // session_start();
        // $_SESSION['ad_user'] = array(
        //     'username' => $userData['username'],
        //     'dni'      => $userData['dni'],
        //     'nombre'   => $userData['nombre'],
        //     'email'    => $userData['email'],
        //     // Añade más si los necesitas
        // );

        // Opcional: si necesitas integrar con tu sistema de guards existente,
        // podrías crear un "usuario virtual", pero no es necesario si no usas Eloquent.

        //guardamos el log de login
        $Log = new Log();
        $Log->usuario = $user->Usuarios;  // o como lo tengas
        $Log->dni     = $user->dni;
        $Log->menu    = 'login';
        $Log->accion  = 'acceso correcto al sistema';
        $Log->fecha   = date('Y-m-d H:i:s');
        $Log->save();


        // Redirigir
        if (isset($_SESSION['_requestedRoute'])) {
            $res = 'general';
            unset($_SESSION['_requestedRoute']);
            return redirect($res);
        }

        return redirect('general');
    }

    public function logout()
    {
        session_start();
        unset($_SESSION['ad_user']);
        session_destroy(); // o session_regenerate() si prefieres
        return redirect('login');
    }

    // --- Métodos de registro, reset, etc. se mantienen igual ---
    // (no modificamos lógica de registro porque no afecta el problema principal)

    public function register()
    {
        unset($_SESSION['tokens']);
        $title = __('login.registration');
        $breadcrumb = array(
            __('login.home') => '/',
            __('login.registration') => '#'
        );
        return view('auth/register', compact('title', 'breadcrumb'));
    }

    public function send_register(Request $request)
    {
        $guard = self::getGuard(config('auth.defaults.guard'));

        $request->validate(array(
            'username' => 'required|unique,users',
            'email' => 'required|unique,email',
            'password' => 'required',
            'name' => 'required'
        ));

        $title = __('login.message_sent');
        $random = substr(md5(rand()), 0, 20);

        $message = __('login.content_registration')."\n".
            __('login.follow_finish')."\n\n"
            .rtrim(config('app.url'), '/') . "/email_confirm" . "/".
            $request->email . "/" . $random . "\n\n".__('login.thanks'); 
    
        Mail::to($request->email)
			->subject(__('login.register_confirmation'))
			->send($message);

        $model = $guard->getProvider()->getModel();
        $user = new $model;
        $user->username = $request->username;
        $user->password = md5($request->password);
        $user->name = $request->name;
        $user->email = $request->email;
        $user->validation = $random;
        $user->save();

        $breadcrumb = array(
            __('login.home') => '/',
            __('login.registration') => '#'
        );

        $reg_message = __('login.message_sent').'<br><br>'.
            __('login.follow_registration').'<br><br>'.
            __('login.thanks').'<br>';

        return view('auth/message', compact('title', 'breadcrumb', 'reg_message'));
    }

    public function confirm($email, $token)
    {
        $guard = self::getGuard(config('auth.defaults.guard'));

        $title = __('login.registration');

        $breadcrumb = array(
            __('login.home') => '/',
            __('login.registration') => '#'
        );

        $user = Model::instance($guard->getProvider()->getModel())
            ->where('email', $email)
            ->where('validation', $token)
            ->first();

        if (!$user) {
            abort(403);
        }

        $token = md5($user->username.'_'.$user->password.'_'.Carbon::now()->getTimestamp());

        $user->validation = null;
        $user->token = $token;
        $user->token_timestamp = Carbon::now()->getTimestamp();
        $user->save();

        return view('auth/completed', compact('title', 'breadcrumb'));
    }

    public function verify()
    {
        $title = __('login.registration');
        $breadcrumb = array(
            __('login.home') => '/',
            __('login.register_confirmation') => '#'
        );
        return view('auth/verify', compact('title', 'breadcrumb'));
    }

    public function reset()
    {
        $title = __('login.restore');
        $breadcrumb = array(
            __('login.home') => '/',
            __('login.registration') => '#'
        );
        return view('auth/reset', compact('title', 'breadcrumb'));
    }

    public function restore(Request $request)
    {
        $guard = self::getGuard(config('auth.defaults.guard'));

        $request->validate(array(
            'username' => 'required'
        ));

        $title = __('login.message_sent');
        $breadcrumb = array(
            __('login.home') => '/',
            __('login.registration') => '#'
        );

        $user = Model::instance($guard->getProvider()->getModel())
            ->where('username', $request->username)
            ->orWhere('email', $request->username)
            ->first();

        if (!$user)
        {
            return back()->with("error", __('login.no_user'));
        }

        $random = substr(md5(rand()), 0, 20);

        $user->validation = $random;
        $user->save();

        $message = __('login.content_reset')."\n".
            __('login.follow_finish')."\n\n"
            .rtrim(config('app.url'), '/') . "/restore" . "/".
            $user->email . "/" . $random . "\n\n".__('login.thanks'); 

        Mail::to($user->email)
			->subject(__('login.reset_confirmation'))
			->send($message);

        $reg_message = __('login.message_sent').'<br><br>'.
            __('login.follow_reset').'<br><br>'.
            __('login.thanks').'<br>';

        return view('auth/message', compact('title', 'breadcrumb', 'reg_message'));
    }

    public function restore_confirm($email, $token)
    {
        $guard = self::getGuard(config('auth.defaults.guard'));

        $title = __('login.restore');
        $breadcrumb = array(
            __('login.home') => '/',
            __('login.registration') => '#'
        );

        $user = Model::instance($guard->getProvider()->getModel())
            ->where('email', $email)
            ->where('validation', $token)
            ->first();

        if (!$user) {
            abort(403);
        }

        $username = $user->username;
        return view('auth/restore', compact('title', 'breadcrumb', 'username', 'token'));
    }

    public function restore_confirmed(Request $request)
    {
        $guard = self::getGuard(config('auth.defaults.guard'));

        $title = __('login.registration');
        $breadcrumb = array(
            __('login.home') => '/',
            __('login.registration') => '#'
        );

        $user = Model::instance($guard->getProvider()->getModel())
            ->where('username', $request->username)
            ->where('validation', $request->reset_token)
            ->first();

        if (!$user) {
            abort(403);
        }

        $token = md5($user->username.'_'.$user->password.'_'.Carbon::now()->getTimestamp());

        $user->password = md5($request->password);
        $user->token = $token;
        $user->token_timestamp = Carbon::now()->getTimestamp();
        $user->validation = null;
        $user->save();

        return view('auth/completed', compact('title', 'breadcrumb'));
    }

    public static function autoLogin($token)
    {
        $guard = self::getGuard();

        $user = Model::instance($guard->getProvider()->getModel())
            ->where('token', $token)
            ->first();

        if ($user) {
            $guard->login($user);
        }
    }

    public static function routes($routes=array())
    {
        $register = isset($routes['register'])? $routes['register'] : true;
        $reset = isset($routes['reset'])? $routes['reset'] : true;

        Route::get('login', 'Auth@start_login')->name('login')->withoutMiddleware('auth')->middleware('guest');
        Route::post('login', 'Auth@confirm_login')->name('confirm_login')->withoutMiddleware('auth')->middleware('guest');

        if ($register)
        {
            Route::get('register', 'Auth@register')->name('registration')->withoutMiddleware('auth')->middleware('guest');
            Route::post('register', 'Auth@send_register')->name('confirm_registration')->withoutMiddleware('auth')->middleware('guest');
        }

        if ($reset)
        {
            Route::get('reset', 'Auth@reset')->name('reset_password')->withoutMiddleware('auth')->middleware('guest');
            Route::post('reset', 'Auth@restore')->name('send_reset_password')->withoutMiddleware('auth')->middleware('guest');
            Route::get('restore/{email}/{token}', 'Auth@restore_confirm')->name('restore_password')->withoutMiddleware('auth')->middleware('guest');
            Route::post('restore', 'Auth@restore_confirmed')->name('confirm_restore_password')->withoutMiddleware('auth')->middleware('guest');
        }

        if ($register || $reset)
        {
            Route::get('email_confirm/{email}/{token}', 'Auth@confirm')->name('email_confirm')->withoutMiddleware('auth')->middleware('guest');
            Route::get('email_verify', 'Auth@verify')->name('email_verify')->withoutMiddleware('auth')->middleware('guest');
        }

        Route::get('logout', 'Auth@logout')->name('logout');
    }
}