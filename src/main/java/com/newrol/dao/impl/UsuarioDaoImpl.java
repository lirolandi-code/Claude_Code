package com.newrol.dao.impl;

import java.io.Serializable;
import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.UsuarioDao;
import com.newrol.model.Usuario;
@Transactional
@Repository("usuariosDao")
public class UsuarioDaoImpl extends GenericDaoImpl<Usuario> implements UsuarioDao{
	@Override
	protected Class<Usuario> getEntityClass() {
		return Usuario.class;
	}

	@Override
	public Usuario getUserByAlias(String alias) {
		Criteria ct = getSession().createCriteria(getEntityClass()); 
		ct.add(Restrictions.eq("alias", alias));
		return (Usuario) ct.uniqueResult();
	}

	@Override
	public Serializable saveManual(Usuario ent) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Usuario> getUsersByEquipo(Integer idEquipo) {
		Criteria ct = getSession().createCriteria(Usuario.class);
		
		ct.createAlias("equipo", "equipo")
        .add(Restrictions.eq("equipo.id", idEquipo));  
		
		List<Usuario> result = ct.list();
		return result;
	}

	@Override
	public Integer getLegajoByUsuario(String usuario) {
		Session session = getSession();

		String sql = "SELECT legajo FROM usuarios WHERE usuario = :usuario";

		Object result = session.createSQLQuery(sql)
				.setParameter("usuario", usuario)
				.uniqueResult();

		return result != null ? ((Number) result).intValue() : null;
	}
	@Override
	public Usuario getUsuarioById(Integer idUsuario) {

		return (Usuario) getSession().get(
				Usuario.class,
				idUsuario
		);
	}

}
