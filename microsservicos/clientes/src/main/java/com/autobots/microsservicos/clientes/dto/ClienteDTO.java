package com.autobots.microsservicos.clientes.dto;

import java.util.List;

import com.autobots.microsservicos.comum.dto.DocumentoDTO;
import com.autobots.microsservicos.comum.dto.EmailDTO;
import com.autobots.microsservicos.comum.dto.EnderecoDTO;
import com.autobots.microsservicos.comum.dto.TelefoneDTO;
import com.autobots.microsservicos.comum.dto.VeiculoDTO;

public record ClienteDTO(Long id, String nome, String nomeSocial, List<DocumentoDTO> documentos,
        List<TelefoneDTO> telefones, EnderecoDTO endereco, List<EmailDTO> emails, List<VeiculoDTO> veiculos) {
}
