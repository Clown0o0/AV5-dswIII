package com.autobots.automanager.service;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.autobots.automanager.adaptadores.UserDetailsImpl;
import com.autobots.automanager.dto.VendaDTO;
import com.autobots.automanager.entidades.Usuario;
import com.autobots.automanager.entidades.Veiculo;
import com.autobots.automanager.entidades.Venda;
import com.autobots.automanager.enumeracoes.PerfilUsuario;
import com.autobots.automanager.repositorios.CredencialRepositorio;
import com.autobots.automanager.repositorios.DocumentoRepositorio;
import com.autobots.automanager.repositorios.EmailRepositorio;
import com.autobots.automanager.repositorios.EnderecoRepositorio;
import com.autobots.automanager.repositorios.TelefoneRepositorio;
import com.autobots.automanager.repositorios.UsuarioRepositorio;
import com.autobots.automanager.repositorios.VeiculoRepositorio;
import com.autobots.automanager.repositorios.VendaRepositorio;

@Service("autorizacao")
@Transactional(readOnly = true)
public class AutorizacaoService {

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    @Autowired
    private VendaRepositorio vendaRepositorio;

    @Autowired
    private VeiculoRepositorio veiculoRepositorio;

    @Autowired
    private TelefoneRepositorio telefoneRepositorio;

    @Autowired
    private EnderecoRepositorio enderecoRepositorio;

    @Autowired
    private DocumentoRepositorio documentoRepositorio;

    @Autowired
    private EmailRepositorio emailRepositorio;

    @Autowired
    private CredencialRepositorio credencialRepositorio;

    public boolean podeLerUsuario(Usuario alvo) {
        return podeGerenciarUsuario(alvo) || (possui(PerfilUsuario.CLIENTE) && alvo.getId().equals(idLogado()));
    }

    public boolean podeGerenciarUsuario(Usuario alvo) {
        if (possui(PerfilUsuario.ADMINISTRADOR)) {
            return true;
        }
        Set<PerfilUsuario> perfis = alvo.getPerfis();
        if (possui(PerfilUsuario.GERENTE) && !perfis.contains(PerfilUsuario.ADMINISTRADOR)) {
            return true;
        }
        return possui(PerfilUsuario.VENDEDOR) && apenasCliente(perfis);
    }

    public boolean atribuirPerfis(Set<PerfilUsuario> perfis) {
        if (perfis == null || perfis.isEmpty() || possui(PerfilUsuario.ADMINISTRADOR)) {
            return true;
        }
        if (possui(PerfilUsuario.GERENTE)) {
            return !perfis.contains(PerfilUsuario.ADMINISTRADOR);
        }
        return possui(PerfilUsuario.VENDEDOR) && apenasCliente(perfis);
    }

    public boolean lerUsuario(Long id) {
        return avaliarUsuario(id, this::podeLerUsuario);
    }

    public boolean gerenciarUsuario(Long id) {
        return avaliarUsuario(id, this::podeGerenciarUsuario);
    }

    public boolean podeVerVenda(Venda venda) {
        if (possui(PerfilUsuario.ADMINISTRADOR) || possui(PerfilUsuario.GERENTE)) {
            return true;
        }
        Long eu = idLogado();
        return (possui(PerfilUsuario.VENDEDOR) && venda.getFuncionario().getId().equals(eu))
                || (possui(PerfilUsuario.CLIENTE) && venda.getCliente().getId().equals(eu));
    }

    public boolean lerVenda(Long id) {
        return id == null || vendaRepositorio.findById(id).map(this::podeVerVenda).orElse(true);
    }

    public boolean criarVenda(VendaDTO dto) {
        if (possui(PerfilUsuario.ADMINISTRADOR) || possui(PerfilUsuario.GERENTE)) {
            return true;
        }
        return possui(PerfilUsuario.VENDEDOR) && dto.getFuncionarioId() != null && dto.getFuncionarioId().equals(idLogado());
    }

    public boolean podeLerVeiculo(Veiculo veiculo) {
        return podeLerUsuario(veiculo.getProprietario());
    }

    public boolean lerVeiculo(Long id) {
        return id == null || veiculoRepositorio.findById(id).map(this::podeLerVeiculo).orElse(true);
    }

    public boolean gerenciarVeiculo(Long id) {
        return id == null || veiculoRepositorio.findById(id).map(v -> podeGerenciarUsuario(v.getProprietario())).orElse(true);
    }

    public boolean criarSubrecurso(Long usuarioId) {
        return usuarioId == null ? possui(PerfilUsuario.ADMINISTRADOR) : gerenciarUsuario(usuarioId);
    }

    public boolean lerSubrecurso(String tipo, Long id) {
        Predicate<Usuario> regra = "credencial".equals(tipo) ? this::podeGerenciarUsuario : this::podeLerUsuario;
        return avaliarSubrecurso(tipo, id, regra);
    }

    public boolean gerenciarSubrecurso(String tipo, Long id) {
        return avaliarSubrecurso(tipo, id, this::podeGerenciarUsuario);
    }

    public <T> List<T> filtrar(List<T> lista, Predicate<T> regra) {
        return lista.stream().filter(regra).collect(Collectors.toList());
    }

    public <T> List<T> filtrarSubrecursos(List<T> lista, String tipo, Function<T, Long> id) {
        return filtrar(lista, item -> lerSubrecurso(tipo, id.apply(item)));
    }

    private boolean avaliarUsuario(Long id, Predicate<Usuario> regra) {
        return id == null || usuarioRepositorio.findById(id).map(regra::test).orElse(true);
    }

    private boolean avaliarSubrecurso(String tipo, Long id, Predicate<Usuario> regra) {
        if (id == null) {
            return true;
        }
        boolean existe;
        Optional<Usuario> dono;
        switch (tipo) {
            case "telefone":
                existe = telefoneRepositorio.existsById(id);
                dono = usuarioRepositorio.findByTelefonesId(id);
                break;
            case "endereco":
                existe = enderecoRepositorio.existsById(id);
                dono = usuarioRepositorio.findByEnderecoId(id);
                break;
            case "documento":
                existe = documentoRepositorio.existsById(id);
                dono = usuarioRepositorio.findByDocumentosId(id);
                break;
            case "email":
                existe = emailRepositorio.existsById(id);
                dono = usuarioRepositorio.findByEmailsId(id);
                break;
            case "credencial":
                existe = credencialRepositorio.existsById(id);
                dono = credencialRepositorio.findById(id)
                        .filter(credencial -> credencial.getUsuarioId() != null)
                        .flatMap(credencial -> usuarioRepositorio.findById(credencial.getUsuarioId()));
                break;
            default:
                return false;
        }
        if (!existe) {
            return true;
        }
        return dono.map(regra::test).orElse(possui(PerfilUsuario.ADMINISTRADOR));
    }

    private boolean apenasCliente(Set<PerfilUsuario> perfis) {
        return perfis.size() == 1 && perfis.contains(PerfilUsuario.CLIENTE);
    }

    private boolean possui(PerfilUsuario perfil) {
        UserDetailsImpl logado = logado();
        return logado != null && logado.getPerfis().contains(perfil);
    }

    private Long idLogado() {
        UserDetailsImpl logado = logado();
        return logado == null ? null : logado.getUsuarioId();
    }

    private UserDetailsImpl logado() {
        Authentication autenticacao = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacao != null && autenticacao.getPrincipal() instanceof UserDetailsImpl) {
            return (UserDetailsImpl) autenticacao.getPrincipal();
        }
        return null;
    }
}
