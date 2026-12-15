package br.edu.ifpb.clai.service;

import br.edu.ifpb.clai.model.RefreshToken;
import br.edu.ifpb.clai.model.Usuario;
import br.edu.ifpb.clai.repository.RefreshTokenRepository;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RefreshTokenService {

    private static final int TOKEN_BYTES = 32;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final RefreshTokenRepository refreshTokenRepository;
    private final long expirationHours;

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository,
            @Value("${clai.refresh-token.expiration-hours:168}") long expirationHours) {
        if (expirationHours <= 0) {
            throw new IllegalArgumentException("A expiração do refresh token deve ser positiva.");
        }
        this.refreshTokenRepository = refreshTokenRepository;
        this.expirationHours = expirationHours;
    }

    @Transactional
    public String emitir(Usuario usuario) {
        byte[] bytes = new byte[TOKEN_BYTES];
        SECURE_RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        refreshTokenRepository.save(new RefreshToken(
                usuario,
                token,
                Instant.now().plus(expirationHours, ChronoUnit.HOURS)));

        return token;
    }

    @Transactional
    public ResultadoRotacaoRefreshToken obterResultadoParaRotacao(String token) {
        var resultado = refreshTokenRepository.findByTokenForUpdate(token);

        if (resultado.isEmpty()) {
            return ResultadoRotacaoRefreshToken.invalido();
        }

        RefreshToken refreshToken = resultado.get();

        if (refreshToken.isRevogado()) {
            return ResultadoRotacaoRefreshToken.reutilizado(refreshToken);
        }

        if (refreshToken.estaExpirado(Instant.now())) {
            return ResultadoRotacaoRefreshToken.invalido();
        }

        return ResultadoRotacaoRefreshToken.valido(refreshToken);
    }

    @Transactional
    public Long revogar(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByTokenForUpdate(token)
                .orElseThrow(CredenciaisInvalidasException::new);

        refreshToken.revogar();
        refreshTokenRepository.save(refreshToken);

        return refreshToken.getUsuario() == null ? null : refreshToken.getUsuario().getId();
    }

    @Transactional
    public void revogarTodosDoUsuario(Long usuarioId) {
        if (usuarioId != null) {
            refreshTokenRepository.revogarTodosPorUsuarioId(usuarioId);
        }
    }
}
