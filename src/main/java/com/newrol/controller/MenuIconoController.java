package com.newrol.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.newrol.form.DataView;
import com.newrol.form.UsuarioForm;
import com.newrol.manager.UsuarioManager;
import com.newrol.model.MenuIcono;
import com.newrol.services.ServiceMenuIcono;

/**
 * Equipe: íconos de los menús (tabla menues_iconos).
 *
 * GET  portales/menu-iconos  lista de {idMenu, icono}
 * POST portales/menu-iconos  guarda {idMenu, icono}; con icono vacío vuelve al ícono por nombre.
 *                            Solo un administrador con sesión iniciada.
 */
@Controller
public class MenuIconoController extends GeneralOperationsController {

	/* Nombre de un ícono de equipe.js: letras minúsculas, números y guiones */
	private static final Pattern ICONO_VALIDO = Pattern.compile("^[a-z0-9-]{1,40}$");

	@Autowired
	private ServiceMenuIcono serviceMenuIcono;

	@Autowired
	private UsuarioManager usuarioManager;

	@RequestMapping(value = "portales/menu-iconos", method = RequestMethod.GET)
	public @ResponseBody List<Map<String, Object>> listar(HttpServletRequest request) {
		List<Map<String, Object>> lista = new ArrayList<Map<String, Object>>();
		for (MenuIcono m : serviceMenuIcono.getAll()) {
			Map<String, Object> item = new HashMap<String, Object>();
			item.put("idMenu", m.getId());
			item.put("icono", m.getIcono());
			lista.add(item);
		}
		return lista;
	}

	@RequestMapping(value = "portales/menu-iconos", method = RequestMethod.POST)
	public @ResponseBody DataView guardar(@RequestBody Map<String, Object> datos, HttpServletRequest request) {
		DataView respuesta = new DataView();

		if (!esAdministrador(request)) {
			respuesta.setError("Solo un administrador puede cambiar el ícono de un menú.");
			return respuesta;
		}

		int idMenu;
		try {
			idMenu = Integer.parseInt(String.valueOf(datos.get("idMenu")));
		} catch (Exception e) {
			respuesta.setError("Menú no válido.");
			return respuesta;
		}
		if (idMenu <= 0) {
			respuesta.setError("Menú no válido.");
			return respuesta;
		}

		String icono = datos.get("icono") == null ? "" : String.valueOf(datos.get("icono")).trim();
		if (!icono.isEmpty() && !ICONO_VALIDO.matcher(icono).matches()) {
			respuesta.setError("Ícono no válido.");
			return respuesta;
		}

		try {
			MenuIcono existente = serviceMenuIcono.findById(idMenu);
			if (icono.isEmpty()) {
				if (existente != null) {
					serviceMenuIcono.delete(existente);
				}
			} else if (existente != null) {
				existente.setIcono(icono);
				serviceMenuIcono.saveOrUpdate(existente);
			} else {
				MenuIcono nuevo = new MenuIcono();
				nuevo.setId(idMenu);
				nuevo.setIcono(icono);
				serviceMenuIcono.save(nuevo);
			}
		} catch (Exception e) {
			respuesta.setError("No se pudo guardar el ícono del menú.");
		}
		return respuesta;
	}

	/* El usuario de la sesión (lo guarda el login) tiene que ser administrador (admin = 's') */
	private boolean esAdministrador(HttpServletRequest request) {
		Object alias = request.getSession().getAttribute("user");
		if (alias == null || String.valueOf(alias).trim().isEmpty()) {
			return false;
		}
		try {
			UsuarioForm usuario = usuarioManager.getUserByAlias(String.valueOf(alias));
			return usuario != null && usuario.getAdmin() != null && "s".equalsIgnoreCase(usuario.getAdmin().trim());
		} catch (Exception e) {
			return false;
		}
	}
}
