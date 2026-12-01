package br.edu.ifpb.clai.controller;

import br.edu.ifpb.clai.model.dto.RaiRequest;
import br.edu.ifpb.clai.model.dto.RaiResponse;
import br.edu.ifpb.clai.service.RaiService;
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
@RequestMapping(value = "/rais", version = "1")
@PreAuthorize("hasAnyRole('PROFESSOR', 'CLAI', 'ADMIN')")
public class RaiController {

    private final RaiService raiService;

    public RaiController(RaiService raiService) {
        this.raiService = raiService;
    }

    @PostMapping
    public ResponseEntity<RaiResponse> registrar(
        @RequestBody @Valid RaiRequest request,
        UriComponentsBuilder uriBuilder
    ) {
        RaiResponse response = raiService.registrar(request);

        URI uri = uriBuilder.path("/rais/pea/{peaId}")
            .buildAndExpand(response.peaDisciplinaId())
            .toUri();

        return ResponseEntity.created(uri).body(response);
    }

    @GetMapping("/pea/{peaDisciplinaId}")
    public ResponseEntity<List<RaiResponse>> listarPorPea(
        @PathVariable Long peaDisciplinaId
    ) {
        return ResponseEntity.ok(raiService.listarPorPea(peaDisciplinaId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RaiResponse> atualizar(
        @PathVariable Long id,
        @RequestBody @Valid RaiRequest request
    ) {
        return ResponseEntity.ok(raiService.atualizar(id, request));
    }
}
