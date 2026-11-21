package com.autobots.automanager.adaptadores;

import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.autobots.automanager.entidades.CredencialUsuarioSenha;
import com.autobots.automanager.entidades.Usuario;
import com.autobots.automanager.enumeracoes.PerfilUsuario;

public class UserDetailsImpl implements UserDetails {

    private static final long serialVersionUID = 1L;

    private static final Set<PerfilUsuario> PERFIS_DE_ACESSO = EnumSet.of(PerfilUsuario.ADMINISTRADOR, PerfilUsuario.GERENTE,
            PerfilUsuario.VENDEDOR, PerfilUsuario.CLIENTE);

    private final Long usuarioId;
    private final String nomeUsuario;
    private final String senha;
    private final boolean ativo;
    private final Set<PerfilUsuario> perfis;
    private final List<GrantedAuthority> autoridades;

    public UserDetailsImpl(Usuario usuario, CredencialUsuarioSenha credencial) {
        this.usuarioId = usuario.getId();
        this.nomeUsuario = credencial.getNomeUsuario();
        this.senha = credencial.getSenha();
        this.ativo = !credencial.isInativo();
        this.perfis = Collections.unmodifiableSet(new LinkedHashSet<>(usuario.getPerfis()));
        this.autoridades = perfis.stream()
                .filter(PERFIS_DE_ACESSO::contains)
                .map(perfil -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + perfil.name()))
                .collect(Collectors.toUnmodifiableList());
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public Set<PerfilUsuario> getPerfis() {
        return perfis;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return autoridades;
    }

    @Override
    public String getPassword() {
        return senha;
    }

    @Override
    public String getUsername() {
        return nomeUsuario;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return ativo;
    }
}
