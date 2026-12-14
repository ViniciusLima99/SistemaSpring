package br.com.testeSpring;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import br.com.testeSpring.Enums.Status;
import br.com.testeSpring.Exceptions.EmailExistsException;
import br.com.testeSpring.dao.PessoaDao;
import br.com.testeSpring.dao.UsuarioDao;
import br.com.testeSpring.model.Pessoa;
import br.com.testeSpring.model.Usuario;
import br.com.testeSpring.service.ServiceUsuario;

@SpringBootTest
@AutoConfigureMockMvc
class TesteSpringApplicationTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ServiceUsuario service;

    @Autowired
    private UsuarioDao usuarios;

    @Autowired
    private PessoaDao pessoas;

    @BeforeEach
    void limpar() {
        pessoas.deleteAll();
        usuarios.deleteAll();
    }

    private Usuario novoUsuario(String nome, String email) {
        Usuario u = new Usuario();
        u.setUserN(nome);
        u.setEmail(email);
        u.setSenha("segredo123");
        return u;
    }

    @Test
    void senhaEGuardadaComBcrypt() throws Exception {
        service.salvarUsuario(novoUsuario("maria", "maria@exemplo.com"));

        String hash = usuarios.findByUserN("maria").orElseThrow().getSenha();
        assertThat(hash).startsWith("$2").isNotEqualTo("segredo123");
        assertThat(service.autenticar("maria", "segredo123")).isPresent();
        assertThat(service.autenticar("maria", "errada")).isEmpty();
    }

    @Test
    void naoAceitaEmailRepetido() throws Exception {
        service.salvarUsuario(novoUsuario("maria", "maria@exemplo.com"));
        assertThatThrownBy(() -> service.salvarUsuario(novoUsuario("joana", "maria@exemplo.com")))
                .isInstanceOf(EmailExistsException.class);
    }

    @Test
    void paginasProtegidasRedirecionamParaLogin() throws Exception {
        mvc.perform(get("/listaPessoas")).andExpect(redirectedUrl("/"));
    }

    @Test
    void loginValidoAbreOSistema() throws Exception {
        service.salvarUsuario(novoUsuario("maria", "maria@exemplo.com"));

        mvc.perform(post("/").param("userN", "maria").param("senha", "segredo123"))
                .andExpect(redirectedUrl("/index"));
    }

    @Test
    void loginInvalidoVoltaParaATela() throws Exception {
        mvc.perform(post("/").param("userN", "maria").param("senha", "errada"))
                .andExpect(status().isOk())
                .andExpect(view().name("Login/login"));
    }

    @Test
    void cadastroRedirecionaParaLogin() throws Exception {
        mvc.perform(post("/salvarUsuario")
                        .param("userN", "joana").param("email", "joana@exemplo.com").param("senha", "segredo123"))
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void excluirExigePost() throws Exception {
        Pessoa p = new Pessoa();
        p.setNome("Carlos Souza");
        p.setIdade(30);
        p.setStatus(Status.ATIVO);
        Integer id = pessoas.save(p).getId();

        MockHttpSession sessao = new MockHttpSession();
        sessao.setAttribute("usuarioLogado", 1L);

        mvc.perform(post("/delete/" + id).session(sessao)).andExpect(redirectedUrl("/listaPessoas"));
        assertThat(pessoas.findById(id)).isEmpty();
        assertThat(pessoas.findByStatusOrderByNome(Status.ATIVO)).isEmpty();
    }
}
