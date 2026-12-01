package br.edu.ifpb.clai.controller;

import br.edu.ifpb.clai.model.dto.PlanoAcaoRequest;
import br.edu.ifpb.clai.model.dto.PlanoAcaoResponse;
import br.edu.ifpb.clai.model.dto.PlanoAcaoUpdateRequest;
import br.edu.ifpb.clai.service.PlanoAcaoService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping(value = "/planos-acao", version = "1")
@PreAuthorize("hasAnyRole('CLAI', 'ADMIN', 'PEDAGOGICO')")
public class PlanoAcaoController {

    private final PlanoAcaoService planoAcaoService;

    public PlanoAcaoController(PlanoAcaoService planoAcaoService) {
        this.planoAcaoService = planoAcaoService;
    }

    @PostMapping
    public ResponseEntity<PlanoAcaoResponse> criar(
            @RequestBody @Valid PlanoAcaoRequest request,
            UriComponentsBuilder uriBuilder) {
        PlanoAcaoResponse response = planoAcaoService.criar(request);
        URI uri = uriBuilder.path("/planos-acao/aluno/{matricula}")
                .buildAndExpand(response.matriculaAluno())
                .toUri();
        return ResponseEntity.created(uri).body(response);
    }

    @GetMapping("/aluno/{matricula}")
    @PreAuthorize("hasAnyRole('CLAI', 'ADMIN', 'PEDAGOGICO', 'PROFESSOR', 'COORDENADOR', 'ASSISTENTE', 'DDE')")
    public ResponseEntity<PlanoAcaoResponse> buscarPorMatriculaAluno(
            @PathVariable String matricula) {
        return ResponseEntity.ok(planoAcaoService.buscarPorMatriculaAluno(matricula));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PlanoAcaoResponse> atualizar(
            @PathVariable Long id,
            @RequestBody @Valid PlanoAcaoUpdateRequest request) {
        return ResponseEntity.ok(planoAcaoService.atualizar(id, request));
    }
}
