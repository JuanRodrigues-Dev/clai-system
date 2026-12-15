package br.edu.ifpb.clai.service;

/** Eventos permitidos na trilha de auditoria do fluxo de autenticação. */
public enum EventoAutenticacao {
    LOGIN_SUCESSO("SUCESSO"),
    LOGIN_FALHA("FALHA"),
    RENOVACAO_SUCESSO("SUCESSO"),
    RENOVACAO_FALHA("FALHA"),
    LOGOUT_SUCESSO("SUCESSO"),
    LOGOUT_FALHA("FALHA"),
    REFRESH_TOKEN_REUTILIZADO("FALHA");

    private final String resultado;

    EventoAutenticacao(String resultado) {
        this.resultado = resultado;
    }

    public String resultado() {
        return resultado;
    }
}
