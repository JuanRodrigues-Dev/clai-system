package br.edu.ifpb.clai.model.dto;

public record CursoUpdateStatusRequest(
        boolean ativo,
        String senha
) {
    public CursoUpdateStatusRequest(boolean ativo) {
        this(ativo, null);
    }
}