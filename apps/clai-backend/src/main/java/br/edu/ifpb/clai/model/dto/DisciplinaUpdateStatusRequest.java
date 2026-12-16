package br.edu.ifpb.clai.model.dto;

public record DisciplinaUpdateStatusRequest(
        boolean ativo,
        String senha
) {
    public DisciplinaUpdateStatusRequest(boolean ativo) {
        this(ativo, null);
    }
}