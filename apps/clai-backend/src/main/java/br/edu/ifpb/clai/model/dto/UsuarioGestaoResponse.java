package br.edu.ifpb.clai.model.dto;

import br.edu.ifpb.clai.model.Usuario;
import java.time.Instant;
import java.util.List;

public record UsuarioGestaoResponse(
        Long id,
        String email,
        boolean ativo,
        Instant criadoEm,
        List<String> roles
) {
    public UsuarioGestaoResponse {
        roles = roles == null ? List.of() : List.copyOf(roles);
    }

    public static UsuarioGestaoResponse fromEntity(Usuario usuario) {
        return new UsuarioGestaoResponse(
                usuario.getId(),
                usuario.getEmail(),
                usuario.isAtivo(),
                usuario.getCriadoEm(),
                usuario.getRoles());
    }
}
