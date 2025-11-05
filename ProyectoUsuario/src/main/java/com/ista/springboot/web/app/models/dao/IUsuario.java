package com.ista.springboot.web.app.models.dao;

import org.springframework.data.repository.CrudRepository;

import com.ista.springboot.web.app.models.entity.Usuario;
//Interfaz que actúa como Data Access Object (DAO) para la entidad Usuario
public interface IUsuario extends CrudRepository<Usuario, Long>  {

}
