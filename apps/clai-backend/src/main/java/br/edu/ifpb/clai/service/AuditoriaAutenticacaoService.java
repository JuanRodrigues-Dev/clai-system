package br.edu.ifpb.clai.service;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/** Registra eventos de autenticação sem incluir credenciais nos metadados. */
@Service
public class AuditoriaAutenticacaoService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AuditoriaAutenticacaoService.class);
    private static final String AVISO_FALHA_AUDITORIA =
            "Falha ao persistir evento de auditoria de autenticação.";

    private final AuditoriaService auditoriaService;

    public AuditoriaAutenticacaoService(AuditoriaService auditoriaService) {
        this.auditoriaService = auditoriaService;
    }

    public void registrar(EventoAutenticacao evento, Long usuarioId) {
        try {
            auditoriaService.registrarEventoAutenticacao(evento, usuarioId, obterIpOrigem());
        } catch (RuntimeException ignored) {
            LOGGER.warn(AVISO_FALHA_AUDITORIA);
        }
    }

    private String obterIpOrigem() {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes)) {
            return null;
        }
        HttpServletRequest request = attributes.getRequest();
        return request.getRemoteAddr();
    }
}
