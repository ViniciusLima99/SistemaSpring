package br.com.testeSpring.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.testeSpring.Enums.Status;
import br.com.testeSpring.model.Pessoa;

public interface PessoaDao extends JpaRepository<Pessoa, Integer> {

    List<Pessoa> findByStatusOrderByNome(Status status);

    List<Pessoa> findByNomeContainingIgnoreCase(String nome);
}
