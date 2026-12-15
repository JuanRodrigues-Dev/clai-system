package br.edu.ifpb.clai.controller;

import br.edu.ifpb.clai.model.dto.DisciplinaRequest;
import br.edu.ifpb.clai.model.dto.DisciplinaResponse;
import br.edu.ifpb.clai.model.dto.DisciplinaUpdateStatusRequest;
import br.edu.ifpb.clai.service.DisciplinaService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping(value = "/disciplinas", version = "1")
public class DisciplinaController {

    private final DisciplinaService disciplinaService;

    public DisciplinaController(DisciplinaService disciplinaService) {
        this.disciplinaService = disciplinaService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'CLAI')")
    public ResponseEntity<DisciplinaResponse> criar(
            @RequestBody @Valid DisciplinaRequest request,
            UriComponentsBuilder uriBuilder) {

        DisciplinaResponse response = disciplinaService.criar(request);

        URI uri = uriBuilder.path("/disciplinas/{id}")
            .buildAndExpand(response.id())
            .toUri();

        return ResponseEntity.created(uri).body(response);
    }

    @GetMapping
    public ResponseEntity<Page<DisciplinaResponse>> listar(
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) Long cursoId,
            @RequestParam(required = false) Boolean ativo,
            @PageableDefault(size = 20, sort = "nome", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(disciplinaService.listar(busca, cursoId, ativo, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DisciplinaResponse> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(disciplinaService.buscarPorId(id));
    }

    @GetMapping("/curso/{cursoId}")
    public ResponseEntity<Page<DisciplinaResponse>> listarPorCurso(
            @PathVariable Long cursoId,
            @PageableDefault(size = 20, sort = "nome", direction = Sort.Direction.ASC) Pageable pageable) {

        return ResponseEntity.ok(
            disciplinaService.listarPorCurso(cursoId, pageable)
        );
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLAI')")
    public ResponseEntity<DisciplinaResponse> atualizar(
            @PathVariable Long id,
            @RequestBody @Valid DisciplinaRequest request) {

        return ResponseEntity.ok(
            disciplinaService.atualizar(id, request)
        );
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLAI')")
    public ResponseEntity<Void> atualizarStatus(
            @PathVariable Long id,
            @RequestBody @Valid DisciplinaUpdateStatusRequest request) {

        disciplinaService.atualizarStatus(id, request);
        return ResponseEntity.noContent().build();
    }
}