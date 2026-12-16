package br.edu.ifpb.clai.model.dto;

public record AlunoUpdateStatusRequest(
        boolean ativo,
        String senha
) {
    public AlunoUpdateStatusRequest(boolean ativo) {
        this(ativo, null);
    }
}