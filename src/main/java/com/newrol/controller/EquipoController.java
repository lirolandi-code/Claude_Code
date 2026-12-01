package com.newrol.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.newrol.form.EquipoForm;
import com.newrol.manager.EquipoManager;

@Controller
public class EquipoController {

    @Autowired
    private EquipoManager equipoManager;

    @RequestMapping(value = "equipos", method = RequestMethod.GET)
    public @ResponseBody List<EquipoForm> getEquipos() {
        return equipoManager.getAll();
    }
}