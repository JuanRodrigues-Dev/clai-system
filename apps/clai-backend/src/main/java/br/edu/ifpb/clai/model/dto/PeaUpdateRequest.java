package br.edu.ifpb.clai.model.dto;

import jakarta.validation.constraints.NotBlank;

public record PeaUpdateRequest(
    @NotBlank(message = "Adaptações metodológicas são obrigatórias")
    String adaptacoesMetodologicas,

    @NotBlank(message = "Critérios de avaliação são obrigatórios")
    String criteriosAvaliacao
) {}
