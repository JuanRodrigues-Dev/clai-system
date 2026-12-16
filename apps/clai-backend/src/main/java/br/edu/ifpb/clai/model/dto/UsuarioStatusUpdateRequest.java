package br.edu.ifpb.clai.model.dto;

import jakarta.validation.constraints.NotNull;

public record UsuarioStatusUpdateRequest(
        @NotNull(message = "O status ativo/inativo é obrigatório")
        Boolean ativo,
        String senha
) {
    public UsuarioStatusUpdateRequest(Boolean ativo) {
        this(ativo, null);
    }
}
