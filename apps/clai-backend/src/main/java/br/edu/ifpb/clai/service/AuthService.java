package br.edu.ifpb.clai.service;

import br.edu.ifpb.clai.model.Role;
import br.edu.ifpb.clai.model.RefreshToken;
import br.edu.ifpb.clai.model.Usuario;
import br.edu.ifpb.clai.model.dto.LoginRequest;
import br.edu.ifpb.clai.model.dto.RefreshTokenRequest;
import br.edu.ifpb.clai.model.dto.TokenResponse;
import br.edu.ifpb.clai.model.dto.UsuarioMeResponse;
import br.edu.ifpb.clai.repository.UsuarioRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final String SENHA_FICTICIA = "clai-senha-ficticia-anti-enumeracao";

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final AuditoriaAutenticacaoService auditoriaAutenticacaoService;
    private final String hashFicticio;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            RefreshTokenService refreshTokenService,
            AuditoriaAutenticacaoService auditoriaAutenticacaoService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.auditoriaAutenticacaoService = auditoriaAutenticacaoService;
        this.hashFicticio = passwordEncoder.encode(SENHA_FICTICIA);
    }

    @Transactional
    public TokenResponse autenticar(LoginRequest request) {
        if (request == null
                || request.email() == null
                || request.email().isBlank()
                || request.senha() == null
                || request.senha().isBlank()) {
            throw new CredenciaisInvalidasException();
        }

        String emailNormalizado = request.email().trim();
        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(emailNormalizado);

        String hashParaComparar = usuarioOpt
                .map(Usuario::getSenhaHash)
                .orElse(hashFicticio);

        boolean senhaValida = passwordEncoder.matches(request.senha(), hashParaComparar);

        if (usuarioOpt.isEmpty() || !usuarioOpt.get().isAtivo() || !senhaValida) {
            Long usuarioId = usuarioOpt.map(Usuario::getId).orElse(null);
            auditoriaAutenticacaoService.registrar(EventoAutenticacao.LOGIN_FALHA, usuarioId);
            throw new CredenciaisInvalidasException();
        }

        Usuario usuario = usuarioOpt.get();
        if (usuario.getRoles().isEmpty() && usuario.getId() != null) {
            List<String> rolesBanco = usuarioRepository.findRoleNamesByUsuarioId(usuario.getId());
            if (rolesBanco != null && !rolesBanco.isEmpty()) {
                usuario.definirRoles(rolesBanco.stream()
                        .map(nome -> new Role(nome, null))
                        .toList());
            }
        }

        String token = jwtService.gerarToken(usuario);
        String refreshToken = refreshTokenService.emitir(usuario);
        auditoriaAutenticacaoService.registrar(EventoAutenticacao.LOGIN_SUCESSO, usuario.getId());
        return new TokenResponse(token, refreshToken);
    }

    @Transactional(noRollbackFor = CredenciaisInvalidasException.class)
    public TokenResponse renovar(RefreshTokenRequest request) {
        if (request == null || request.refreshToken() == null || request.refreshToken().isBlank()) {
            auditoriaAutenticacaoService.registrar(EventoAutenticacao.RENOVACAO_FALHA, null);
            throw new CredenciaisInvalidasException();
        }

        ResultadoRotacaoRefreshToken resultado =
                refreshTokenService.obterResultadoParaRotacao(request.refreshToken());

        if (resultado.status() == ResultadoRotacaoRefreshToken.Status.INVALIDO) {
            auditoriaAutenticacaoService.registrar(EventoAutenticacao.RENOVACAO_FALHA, null);
            throw new CredenciaisInvalidasException();
        }

        if (resultado.status() == ResultadoRotacaoRefreshToken.Status.REUTILIZADO) {
            Usuario usuario = resultado.refreshToken().getUsuario();
            Long usuarioId = usuario == null ? null : usuario.getId();

            refreshTokenService.revogarTodosDoUsuario(usuarioId);

            auditoriaAutenticacaoService.registrar(
                    EventoAutenticacao.REFRESH_TOKEN_REUTILIZADO, usuarioId);

            throw new CredenciaisInvalidasException();
        }

        RefreshToken refreshToken = resultado.refreshToken();
        Usuario usuario = refreshToken.getUsuario();

        if (usuario == null || !usuario.isAtivo()) {
            refreshToken.revogar();

            if (usuario != null && usuario.getId() != null) {
                refreshTokenService.revogarTodosDoUsuario(usuario.getId());
            }

            auditoriaAutenticacaoService.registrar(
                    EventoAutenticacao.RENOVACAO_FALHA,
                    usuario == null ? null : usuario.getId());

            throw new CredenciaisInvalidasException();
        }

        refreshToken.revogar();

        String token = jwtService.gerarToken(usuario);
        String novoRefreshToken = refreshTokenService.emitir(usuario);

        auditoriaAutenticacaoService.registrar(
                EventoAutenticacao.RENOVACAO_SUCESSO, usuario.getId());

        return new TokenResponse(token, novoRefreshToken);
    }

    @Transactional
    public void logout(RefreshTokenRequest request) {
        if (request == null || request.refreshToken() == null || request.refreshToken().isBlank()) {
            auditoriaAutenticacaoService.registrar(EventoAutenticacao.LOGOUT_FALHA, null);
            throw new CredenciaisInvalidasException();
        }
        try {
            Long usuarioId = refreshTokenService.revogar(request.refreshToken());
            auditoriaAutenticacaoService.registrar(EventoAutenticacao.LOGOUT_SUCESSO, usuarioId);
        } catch (CredenciaisInvalidasException ex) {
            auditoriaAutenticacaoService.registrar(EventoAutenticacao.LOGOUT_FALHA, null);
            throw ex;
        }
    }

    @Transactional(readOnly = true)
    public UsuarioMeResponse obterUsuarioLogado(Authentication authentication) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof String email)
                || email.isBlank()
                || "anonymousUser".equals(email)) {
            throw new CredenciaisInvalidasException();
        }

        List<String> rolesContexto = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(role -> role != null && !role.isBlank())
                .toList();

        return usuarioRepository.findByEmail(email.trim())
                .map(usuario -> {
                    List<String> roles = usuario.getRoles();
                    if ((roles == null || roles.isEmpty()) && usuario.getId() != null) {
                        roles = usuarioRepository.findRoleNamesByUsuarioId(usuario.getId());
                    }
                    if (roles == null || roles.isEmpty()) {
                        roles = rolesContexto;
                    }
                    return new UsuarioMeResponse(
                            usuario.getId(),
                            usuario.getEmail(),
                            usuario.isAtivo(),
                            usuario.getCriadoEm(),
                            roles);
                })
                .orElseGet(() -> new UsuarioMeResponse(
                        null,
                        email.trim(),
                        true,
                        null,
                        rolesContexto));
    }
}
