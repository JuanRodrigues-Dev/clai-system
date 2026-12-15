package br.edu.ifpb.clai.service;

import br.edu.ifpb.clai.model.RefreshToken;

public record ResultadoRotacaoRefreshToken(
        Status status,
        RefreshToken refreshToken) {

    public enum Status {
        VALIDO,
        INVALIDO,
        REUTILIZADO
    }

    public static ResultadoRotacaoRefreshToken valido(RefreshToken token) {
        return new ResultadoRotacaoRefreshToken(Status.VALIDO, token);
    }

    public static ResultadoRotacaoRefreshToken invalido() {
        return new ResultadoRotacaoRefreshToken(Status.INVALIDO, null);
    }

    public static ResultadoRotacaoRefreshToken reutilizado(RefreshToken token) {
        return new ResultadoRotacaoRefreshToken(Status.REUTILIZADO, token);
    }
}
