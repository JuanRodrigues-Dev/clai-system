package br.edu.ifpb.clai.controller;

import br.edu.ifpb.clai.model.dto.UsuarioCreateRequest;
import br.edu.ifpb.clai.model.dto.UsuarioGestaoResponse;
import br.edu.ifpb.clai.model.dto.UsuarioStatusUpdateRequest;
import br.edu.ifpb.clai.service.UsuarioService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping(value = "/usuarios", version = "1")
@PreAuthorize("hasRole('ADMIN')")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public ResponseEntity<Page<UsuarioGestaoResponse>> listar(
            @RequestParam(required = false) String busca,
            @PageableDefault(size = 20, sort = "email", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(usuarioService.listarPaginado(busca, pageable));
    }

    @PostMapping
    public ResponseEntity<UsuarioGestaoResponse> criar(
            @RequestBody @Valid UsuarioCreateRequest request,
            UriComponentsBuilder uriBuilder) {
        UsuarioGestaoResponse criado = usuarioService.criar(request);
        URI uri = uriBuilder.path("/usuarios/{id}").buildAndExpand(criado.id()).toUri();
        return ResponseEntity.created(uri).body(criado);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<UsuarioGestaoResponse> alterarStatus(
            @PathVariable Long id,
            @RequestBody @Valid UsuarioStatusUpdateRequest request,
            Authentication authentication) {
        String emailLogado = authentication != null ? authentication.getName() : null;
        return ResponseEntity.ok(usuarioService.alterarStatus(id, request.ativo(), emailLogado, request.senha()));
    }
}
