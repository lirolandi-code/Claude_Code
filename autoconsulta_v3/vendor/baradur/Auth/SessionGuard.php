<?php

class SessionGuard
{
    public $name;
    protected $lastAttempted;
    protected $viaRemember = false;
    protected $rememberDuration = 576000;
    protected $session;
    protected $cookie;
    protected $request;
    protected $events;
    protected $timebox;
    protected $loggedOut = false;
    protected $recallAttempted = false;

    protected $user;
    protected $provider;

    public function __construct($name, $provider, $session, $request = null, $timebox = null)
    {
        $this->name = $name;
        $this->session = $session;
        $this->request = $request;
        $this->provider = $provider;
        $this->timebox = $timebox;
    }

    public function attempt($credentials, $remember = false)
    {
        $user = $this->provider->retrieveByCredentials($credentials);

        if (! $this->provider->validateCredentials($user, $credentials)) {
            return false;
        }

        $this->login($user, $remember);
        return true;
    }

    public function login($user, $remember = false)
    {
        $token = md5($user->username.'_'.$user->password.'_'.strtotime('now'));
        $token_key = $user->getRememberTokenName();
        $user->$token_key = $token;

        if ($remember) {
            $domain = $_SERVER["HTTP_HOST"];
            setcookie(config('app.name').'_token', $token, time()+$this->rememberDuration, '/', $domain, false, true);
        }

        $user->unsetAttribute('password');
        $this->user = $user;

        session()->regenerate(false);

        // ✅ Guardar solo datos simples en sesión
        $_SESSION['auth_user_id'] = $user->getAuthIdentifier();
        $_SESSION['auth_guard_name'] = $this->name;

        return true;
    } 

    public function logout()
    {
        if ($this->id()) {
            $user = $this->provider->retrieveById($this->id());
            if ($user) {
                $user->save();
            }
        }

        $domain = $_SERVER["HTTP_HOST"];
        setcookie(config('app.name').'_token', '', time() - 3600, '/', $domain);

        $this->user = null;
        $this->loggedOut = true;

        // ✅ Limpiar claves de sesión simples
        unset($_SESSION['auth_user_id']);
        unset($_SESSION['auth_guard_name']);

        session()->regenerate(true);
    }

    public function loginUsingId($id, $remember = true)
    {
        $user = $this->provider->retrieveById($id);
        if ($user) {
            $this->login($user, $remember);
        }
    }

    /** @return Authenticatable */
    public function user()
    {
        return $this->user;
    }

    public function authenticate()
    {
        if (! is_null($user = $this->user())) {
            return $user;
        }
        throw new AuthenticationException;
    }

    public function hasUser()
    {
        return ! is_null($this->user);
    }

    public function check()
    {
        return ! is_null($this->user());
    }

    public function guest()
    {
        return ! $this->check();
    }

    public function forgetUser()
    {
        $this->user = null;
        return $this;
    }

    public function getProvider()
    {
        return $this->provider;
    }

    public function setProvider($provider)
    {
        $this->provider = $provider;
    }

    public function id()
    {
        return $this->user
            ? $this->user()->getAuthIdentifier()
            : null;
    }

    public function setUser($user)
    {
        $this->user = $user;
    }
}