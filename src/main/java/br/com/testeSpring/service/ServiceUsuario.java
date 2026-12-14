package br.com.testeSpring.service;

import java.util.Optional;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import br.com.testeSpring.Exceptions.EmailExistsException;
import br.com.testeSpring.dao.UsuarioDao;
import br.com.testeSpring.model.Usuario;

@Service
public class ServiceUsuario {

    private final UsuarioDao repositorioUsuario;
    private final PasswordEncoder encoder = new BCryptPasswordEncoder();

    public ServiceUsuario(UsuarioDao repositorioUsuario) {
        this.repositorioUsuario = repositorioUsuario;
    }

    public void salvarUsuario(Usuario user) throws EmailExistsException {
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new IllegalArgumentException("O campo email não pode ser nulo ou vazio.");
        }
        if (repositorioUsuario.findByEmail(user.getEmail()) != null) {
            throw new EmailExistsException("Já existe um email cadastrado para: " + user.getEmail());
        }
        if (repositorioUsuario.findByUserN(user.getUserN()).isPresent()) {
            throw new IllegalArgumentException("Esse nome de usuário já está em uso.");
        }

        user.setSenha(encoder.encode(user.getSenha()));
        repositorioUsuario.save(user);
    }

    public Optional<Usuario> autenticar(String userN, String senha) {
        return repositorioUsuario.findByUserN(userN)
                .filter(usuario -> encoder.matches(senha, usuario.getSenha()));
    }
}
