package com.autobots.automanager.controles;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.util.List;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.autobots.automanager.configuracao.Acesso;
import com.autobots.automanager.dto.DocumentoDTO;
import com.autobots.automanager.entidades.Documento;
import com.autobots.automanager.modelo.AdicionadorLinkDocumento;
import com.autobots.automanager.service.AutorizacaoService;
import com.autobots.automanager.service.DocumentoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/documentos")
@Tag(name = "Documentos", description = "Rotas dos documentos dos usuários.")
public class DocumentoControle {

    @Autowired
    private DocumentoService service;

    @Autowired
    private AutorizacaoService autorizacao;

    @Autowired
    private AdicionadorLinkDocumento adicionadorLink;

    @Operation(summary = "Cadastra um documento para um usuário (usuarioId)")
    @PostMapping
    @PreAuthorize(Acesso.EQUIPE + " and @autorizacao.criarSubrecurso(#dto.usuarioId)")
    public ResponseEntity<Documento> criar(@RequestBody @Valid DocumentoDTO dto) {
        Documento documento = service.criar(dto);
        adicionadorLink.adicionarLink(documento);
        return ResponseEntity.created(documento.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(documento);
    }

    @Operation(summary = "Lista os documentos")
    @GetMapping
    @PreAuthorize(Acesso.TODOS)
    public ResponseEntity<CollectionModel<Documento>> listar() {
        List<Documento> lista = autorizacao.filtrarSubrecursos(service.listar(), "documento", Documento::getId);
        adicionadorLink.adicionarLink(lista);
        return ResponseEntity.ok(CollectionModel.of(lista, linkTo(methodOn(DocumentoControle.class).listar()).withSelfRel()));
    }

    @Operation(summary = "Busca um documento pelo id")
    @GetMapping("/{id}")
    @PreAuthorize(Acesso.TODOS + " and @autorizacao.lerSubrecurso('documento', #id)")
    public ResponseEntity<Documento> buscar(@PathVariable Long id) {
        Documento documento = service.buscar(id);
        adicionadorLink.adicionarLink(documento);
        return ResponseEntity.ok(documento);
    }

    @Operation(summary = "Atualiza um documento")
    @PutMapping("/{id}")
    @PreAuthorize(Acesso.EQUIPE + " and @autorizacao.gerenciarSubrecurso('documento', #id)")
    public ResponseEntity<Documento> atualizar(@PathVariable Long id, @RequestBody @Valid DocumentoDTO dto) {
        Documento documento = service.atualizar(id, dto);
        adicionadorLink.adicionarLink(documento);
        return ResponseEntity.ok(documento);
    }

    @Operation(summary = "Exclui um documento")
    @DeleteMapping("/{id}")
    @PreAuthorize(Acesso.EQUIPE + " and @autorizacao.gerenciarSubrecurso('documento', #id)")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
