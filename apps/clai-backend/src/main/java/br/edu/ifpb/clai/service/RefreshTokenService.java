package br.edu.ifpb.clai.service;

import br.edu.ifpb.clai.model.RefreshToken;
import br.edu.ifpb.clai.model.Usuario;
import br.edu.ifpb.clai.repository.RefreshTokenRepository;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RefreshTokenService {

    private static final int TOKEN_BYTES = 32;
    private static final long VALIDITY_DAYS = 7;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final RefreshTokenRepository refreshTokenRepository;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Transactional
    public String emitir(Usuario usuario) {
        byte[] bytes = new byte[TOKEN_BYTES];
        SECURE_RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        refreshTokenRepository.save(new RefreshToken(
                usuario,
                token,
                Instant.now().plus(VALIDITY_DAYS, ChronoUnit.DAYS)));
        return token;
    }

    @Transactional
    public RefreshToken obterValidoParaRotacao(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByTokenForUpdate(token)
                .orElseThrow(CredenciaisInvalidasException::new);
        if (refreshToken.isRevogado() || refreshToken.estaExpirado(Instant.now())) {
            throw new CredenciaisInvalidasException();
        }
        return refreshToken;
    }

    @Transactional
    public void revogar(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByTokenForUpdate(token)
                .orElseThrow(CredenciaisInvalidasException::new);
        refreshToken.revogar();
        refreshTokenRepository.save(refreshToken);
    }

    @Transactional
    public void revogarTodosDoUsuario(Long usuarioId) {
        if (usuarioId != null) {
            refreshTokenRepository.revogarTodosPorUsuarioId(usuarioId);
        }
    }
}
