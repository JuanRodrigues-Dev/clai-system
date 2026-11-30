package br.edu.ifpb.clai.service;

import br.edu.ifpb.clai.model.RefreshToken;
import br.edu.ifpb.clai.model.Role;
import br.edu.ifpb.clai.model.Usuario;
import br.edu.ifpb.clai.model.dto.LoginRequest;
import br.edu.ifpb.clai.model.dto.TokenResponse;
import br.edu.ifpb.clai.model.dto.UsuarioMeResponse;
import br.edu.ifpb.clai.repository.UsuarioRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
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
    private final String hashFicticio;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this(usuarioRepository, passwordEncoder, jwtService, null);
    }

    @Autowired
    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            @Autowired(required = false) RefreshTokenService refreshTokenService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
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
            throw new CredenciaisInvalidasException();
        }

        Usuario usuario = usuarioOpt.get();
        carregarRolesSeNecessario(usuario);

        String token = jwtService.gerarToken(usuario);
        String refreshToken = null;
        if (refreshTokenService != null && usuario.getId() != null) {
            refreshToken = refreshTokenService.emitir(usuario).getToken();
        }
        return new TokenResponse(token, refreshToken);
    }

    @Transactional
    public TokenResponse renovarComRefreshToken(String refreshTokenValor) {
        if (refreshTokenService == null) {
            throw new CredenciaisInvalidasException();
        }
        RefreshToken novoRefresh = refreshTokenService.validarERotacionar(refreshTokenValor);
        Usuario usuario = novoRefresh.getUsuario();
        carregarRolesSeNecessario(usuario);

        String novoAccessToken = jwtService.gerarToken(usuario);
        return new TokenResponse(novoAccessToken, novoRefresh.getToken());
    }

    @Transactional
    public void encerrarSessao(String refreshTokenValor) {
        if (refreshTokenService != null) {
            refreshTokenService.revogar(refreshTokenValor);
        }
    }

    private void carregarRolesSeNecessario(Usuario usuario) {
        if (usuario.getRoles().isEmpty() && usuario.getId() != null) {
            List<String> rolesBanco = usuarioRepository.findRoleNamesByUsuarioId(usuario.getId());
            if (rolesBanco != null && !rolesBanco.isEmpty()) {
                usuario.definirRoles(rolesBanco.stream()
                        .map(nome -> new Role(nome, null))
                        .toList());
            }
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
                            usuario.isAtivo() ? "ATIVO" : "INATIVO",
                            usuario.getCriadoEm(),
                            roles);
                })
                .orElseGet(() -> new UsuarioMeResponse(
                        null,
                        email.trim(),
                        "ATIVO",
                        null,
                        rolesContexto));
    }
}
