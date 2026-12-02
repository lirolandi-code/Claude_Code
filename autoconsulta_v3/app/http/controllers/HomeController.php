<?php

class HomeController extends Controller
{

    public function index()
    {

        $breadcrumb = array(
            __('index') => '#'
        );
        
        return view('index', compact('breadcrumb'));

    }

}
