package br.edu.ifpb.clai.service;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

class AuditoriaAutenticacaoServiceTest {

    private AuditoriaService auditoriaService;
    private AuditoriaAutenticacaoService auditoriaAutenticacaoService;

    @BeforeEach
    void setUp() {
        auditoriaService = mock(AuditoriaService.class);
        auditoriaAutenticacaoService = new AuditoriaAutenticacaoService(auditoriaService);
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void deveUsarEnderecoRemotoEIgnorarCabecalhosDeIpEncaminhado() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("192.0.2.25");
        request.addHeader("X-Real-IP", "203.0.113.99");
        request.addHeader("X-Forwarded-For", "198.51.100.77");
        request.addHeader("Authorization", "Bearer access-secret");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        auditoriaAutenticacaoService.registrar(EventoAutenticacao.LOGIN_SUCESSO, 42L);

        verify(auditoriaService).registrarEventoAutenticacao(
                EventoAutenticacao.LOGIN_SUCESSO, 42L, "192.0.2.25");
    }

    @Test
    void falhaAoPersistirAuditoriaNaoPropagaExcecao() {
        doThrow(new RuntimeException("segredo de teste"))
                .when(auditoriaService)
                .registrarEventoAutenticacao(EventoAutenticacao.LOGIN_FALHA, null, null);

        assertThatCode(() -> auditoriaAutenticacaoService.registrar(EventoAutenticacao.LOGIN_FALHA, null))
                .doesNotThrowAnyException();
    }
}
