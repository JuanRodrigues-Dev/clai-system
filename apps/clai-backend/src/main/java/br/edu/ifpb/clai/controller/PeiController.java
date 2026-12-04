package br.edu.ifpb.clai.controller;

import br.edu.ifpb.clai.model.dto.PeiRequest;
import br.edu.ifpb.clai.model.dto.PeiResponse;
import br.edu.ifpb.clai.model.dto.PeiUpdateStatusRequest;
import br.edu.ifpb.clai.model.dto.PeaRequest;
import br.edu.ifpb.clai.model.dto.PeaResponse;
import br.edu.ifpb.clai.model.dto.PeaUpdateRequest;
import br.edu.ifpb.clai.service.PeaDisciplinaService;
import br.edu.ifpb.clai.service.PeiService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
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
@RequestMapping(value = "/peis", version = "1")
@PreAuthorize("hasAnyRole('CLAI', 'ADMIN', 'PEDAGOGICO')")
public class PeiController {

    private final PeiService peiService;
    private final PeaDisciplinaService peaDisciplinaService;

    public PeiController(PeiService peiService, PeaDisciplinaService peaDisciplinaService) {
        this.peiService = peiService;
        this.peaDisciplinaService = peaDisciplinaService;
    }

    @PostMapping
    public ResponseEntity<PeiResponse> criar(
            @RequestBody @Valid PeiRequest request,
            UriComponentsBuilder uriBuilder) {
        PeiResponse response = peiService.criar(request);
        URI uri = uriBuilder.path("/peis/aluno/{matricula}")
                .buildAndExpand(response.matriculaAluno())
                .toUri();
        return ResponseEntity.created(uri).body(response);
    }

    @GetMapping("/aluno/{matricula}")
    @PreAuthorize("hasAnyRole('CLAI', 'ADMIN', 'PEDAGOGICO', 'PROFESSOR', 'COORDENADOR', 'ASSISTENTE', 'DDE')")
    public ResponseEntity<PeiResponse> buscarPorMatriculaAluno(@PathVariable String matricula) {
        PeiResponse response = peiService.buscarPorMatriculaAluno(matricula);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<PeiResponse> atualizarStatus(
            @PathVariable Long id,
            @RequestBody @Valid PeiUpdateStatusRequest request) {
        PeiResponse response = peiService.atualizarStatus(id, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/peas")
    public ResponseEntity<PeaResponse> adicionarPea(
            @PathVariable Long id,
            @RequestBody @Valid PeaRequest request,
            UriComponentsBuilder uriBuilder) {
        PeaResponse response = peaDisciplinaService.adicionar(id, request);
        URI uri = uriBuilder.path("/peis/{peiId}/peas/{peaId}")
                .buildAndExpand(id, response.id())
                .toUri();
        return ResponseEntity.created(uri).body(response);
    }

    @GetMapping("/{id}/peas")
    @PreAuthorize("hasAnyRole('CLAI', 'ADMIN', 'PEDAGOGICO', 'PROFESSOR', 'COORDENADOR', 'ASSISTENTE', 'DDE')")
    public ResponseEntity<List<PeaResponse>> listarPeas(@PathVariable Long id) {
        return ResponseEntity.ok(peaDisciplinaService.listarPorPei(id));
    }

    @PutMapping("/{id}/peas/{peaId}")
    public ResponseEntity<PeaResponse> atualizarPea(
            @PathVariable Long id,
            @PathVariable Long peaId,
            @RequestBody @Valid PeaUpdateRequest request) {
        return ResponseEntity.ok(peaDisciplinaService.atualizar(id, peaId, request));
    }
}
