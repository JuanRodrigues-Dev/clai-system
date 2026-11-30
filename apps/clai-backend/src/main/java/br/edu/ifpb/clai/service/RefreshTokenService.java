package br.edu.ifpb.clai.service;

import br.edu.ifpb.clai.model.RefreshToken;
import br.edu.ifpb.clai.model.Usuario;
import br.edu.ifpb.clai.repository.RefreshTokenRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final long refreshExpirationDays;

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository,
            @Value("${clai.jwt.refresh-expiration-days:7}") long refreshExpirationDays) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshExpirationDays = refreshExpirationDays > 0 ? refreshExpirationDays : 7;
    }

    @Transactional
    public RefreshToken emitir(Usuario usuario) {
        String valorToken = UUID.randomUUID() + "-" + UUID.randomUUID();
        Instant expiraEm = Instant.now().plus(Duration.ofDays(refreshExpirationDays));
        RefreshToken refreshToken = new RefreshToken(usuario, valorToken, expiraEm);
        return refreshTokenRepository.save(refreshToken);
    }

    @Transactional
    public RefreshToken validarERotacionar(String tokenRecebido) {
        if (tokenRecebido == null || tokenRecebido.isBlank()) {
            throw new CredenciaisInvalidasException();
        }

        RefreshToken atual = refreshTokenRepository.findByToken(tokenRecebido.trim())
                .orElseThrow(CredenciaisInvalidasException::new);

        if (atual.isRevogado() || atual.getExpiraEm().isBefore(Instant.now())) {
            if (atual.isRevogado() && atual.getUsuario() != null && atual.getUsuario().getId() != null) {
                revogarTodosDoUsuario(atual.getUsuario().getId());
            }
            throw new CredenciaisInvalidasException();
        }

        Usuario usuario = atual.getUsuario();
        if (usuario == null || !usuario.isAtivo()) {
            throw new CredenciaisInvalidasException();
        }

        atual.setRevogado(true);
        refreshTokenRepository.save(atual);

        return emitir(usuario);
    }

    @Transactional
    public void revogar(String tokenRecebido) {
        if (tokenRecebido == null || tokenRecebido.isBlank()) {
            return;
        }
        refreshTokenRepository.findByToken(tokenRecebido.trim()).ifPresent(rt -> {
            rt.setRevogado(true);
            refreshTokenRepository.save(rt);
        });
    }

    @Transactional
    public void revogarTodosDoUsuario(Long usuarioId) {
        List<RefreshToken> ativos = refreshTokenRepository.findByUsuarioIdAndRevogadoFalse(usuarioId);
        for (RefreshToken rt : ativos) {
            rt.setRevogado(true);
        }
        refreshTokenRepository.saveAll(ativos);
    }
}
