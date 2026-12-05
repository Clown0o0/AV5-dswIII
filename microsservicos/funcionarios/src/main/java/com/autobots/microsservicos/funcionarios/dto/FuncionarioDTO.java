package com.autobots.microsservicos.funcionarios.dto;

import java.util.List;

import com.autobots.microsservicos.comum.dto.DocumentoDTO;
import com.autobots.microsservicos.comum.dto.EmailDTO;
import com.autobots.microsservicos.comum.dto.EnderecoDTO;
import com.autobots.microsservicos.comum.dto.TelefoneDTO;

public record FuncionarioDTO(Long id, String nome, String nomeSocial, List<String> perfis,
        List<DocumentoDTO> documentos, List<TelefoneDTO> telefones, EnderecoDTO endereco, List<EmailDTO> emails) {
}
