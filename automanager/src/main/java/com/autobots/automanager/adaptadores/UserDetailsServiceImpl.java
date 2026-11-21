package com.autobots.automanager.adaptadores;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.autobots.automanager.entidades.CredencialUsuarioSenha;
import com.autobots.automanager.entidades.Usuario;
import com.autobots.automanager.repositorios.CredencialUsuarioSenhaRepositorio;
import com.autobots.automanager.repositorios.UsuarioRepositorio;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private static final String NAO_ENCONTRADO = "Usuário não encontrado";

    @Autowired
    private CredencialUsuarioSenhaRepositorio credencialRepositorio;

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String nomeUsuario) throws UsernameNotFoundException {
        CredencialUsuarioSenha credencial = credencialRepositorio.findByNomeUsuario(nomeUsuario)
                .orElseThrow(() -> new UsernameNotFoundException(NAO_ENCONTRADO));
        if (credencial.getUsuarioId() == null) {
            throw new UsernameNotFoundException(NAO_ENCONTRADO);
        }
        Usuario usuario = usuarioRepositorio.findById(credencial.getUsuarioId())
                .orElseThrow(() -> new UsernameNotFoundException(NAO_ENCONTRADO));
        return new UserDetailsImpl(usuario, credencial);
    }
}
