package br.com.testeSpring.dao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.testeSpring.model.Usuario;

public interface UsuarioDao extends JpaRepository<Usuario, Long> {

    Usuario findByEmail(String email);

    Optional<Usuario> findByUserN(String userN);
}
