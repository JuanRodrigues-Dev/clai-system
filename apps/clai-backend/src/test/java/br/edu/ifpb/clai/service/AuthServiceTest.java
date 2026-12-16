package br.edu.ifpb.clai.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.edu.ifpb.clai.model.Role;
import br.edu.ifpb.clai.model.RefreshToken;
import br.edu.ifpb.clai.model.Usuario;
import br.edu.ifpb.clai.model.dto.LoginRequest;
import br.edu.ifpb.clai.model.dto.RefreshTokenRequest;
import br.edu.ifpb.clai.model.dto.TokenResponse;
import br.edu.ifpb.clai.model.dto.UsuarioMeResponse;
import br.edu.ifpb.clai.repository.UsuarioRepository;
import br.edu.ifpb.clai.repository.RefreshTokenRepository;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import tools.jackson.databind.ObjectMapper;

class AuthServiceTest {

    private UsuarioRepository usuarioRepository;
    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private RefreshTokenRepository refreshTokenRepository;
    private RefreshTokenService refreshTokenService;
    private AuditoriaAutenticacaoService auditoriaAutenticacaoService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        usuarioRepository = mock(UsuarioRepository.class);
        passwordEncoder = spy(new BCryptPasswordEncoder());
        jwtService = new JwtService(
                "chave_secreta_de_teste_com_tamanho_suficiente_256_bits",
                60,
                new ObjectMapper());
        refreshTokenRepository = mock(RefreshTokenRepository.class);
        refreshTokenService = new RefreshTokenService(refreshTokenRepository, 168);
        auditoriaAutenticacaoService = mock(AuditoriaAutenticacaoService.class);
        authService = new AuthService(
                usuarioRepository, passwordEncoder, jwtService, refreshTokenService, auditoriaAutenticacaoService);
    }

    @Test
    void deveAuditarFalhaDeLoginSemIdentificadorQuandoContaNaoExiste() {
        when(usuarioRepository.findByEmail("desconhecido@ifpb.edu.br")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.autenticar(
                new LoginRequest("desconhecido@ifpb.edu.br", "senha-super-secreta")))
                .isInstanceOf(CredenciaisInvalidasException.class);

        verify(auditoriaAutenticacaoService).registrar(EventoAutenticacao.LOGIN_FALHA, null);
    }

    @Test
    void deveAuditarLoginBemSucedidoComIdInterno() throws Exception {
        Usuario usuario = new Usuario("usuario@ifpb.edu.br", passwordEncoder.encode("senha-correta"));
        definirIdUsuario(usuario, 42L);
        when(usuarioRepository.findByEmail(usuario.getEmail())).thenReturn(Optional.of(usuario));

        assertThat(authService.autenticar(new LoginRequest(usuario.getEmail(), "senha-correta")))
                .isNotNull();

        verify(auditoriaAutenticacaoService).registrar(EventoAutenticacao.LOGIN_SUCESSO, 42L);
    }

    @Test
    void deveAuditarFalhaGenericaNaRenovacaoSemRegistrarToken() {
        when(refreshTokenRepository.findByTokenForUpdate("token-refresh-invalido"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.renovar(new RefreshTokenRequest("token-refresh-invalido")))
                .isInstanceOf(CredenciaisInvalidasException.class);

        verify(auditoriaAutenticacaoService).registrar(EventoAutenticacao.RENOVACAO_FALHA, null);
    }

    @Test
    void deveAuditarRenovacaoBemSucedidaComIdInterno() throws Exception {
        Usuario usuario = new Usuario("usuario@ifpb.edu.br", "hash-ficticio");
        definirIdUsuario(usuario, 43L);
        RefreshToken refreshToken = new RefreshToken(
                usuario, "token-refresh-valido", java.time.Instant.now().plusSeconds(3600));
        when(refreshTokenRepository.findByTokenForUpdate("token-refresh-valido"))
                .thenReturn(Optional.of(refreshToken));

        assertThat(authService.renovar(new RefreshTokenRequest("token-refresh-valido")))
                .isNotNull();

        verify(auditoriaAutenticacaoService).registrar(EventoAutenticacao.RENOVACAO_SUCESSO, 43L);
    }

    @Test
    void deveAuditarLogoutBemSucedido() throws Exception {
        Usuario usuario = new Usuario("usuario@ifpb.edu.br", "hash-ficticio");
        definirIdUsuario(usuario, 44L);
        RefreshToken refreshToken = new RefreshToken(
                usuario, "token-refresh-logout", java.time.Instant.now().plusSeconds(3600));
        when(refreshTokenRepository.findByTokenForUpdate("token-refresh-logout"))
                .thenReturn(Optional.of(refreshToken));

        authService.logout(new RefreshTokenRequest("token-refresh-logout"));

        verify(auditoriaAutenticacaoService).registrar(EventoAutenticacao.LOGOUT_SUCESSO, 44L);
    }

    @Test
    void deveAuditarFalhaGenericaNoLogoutSemRegistrarToken() {
        when(refreshTokenRepository.findByTokenForUpdate("token-refresh-desconhecido"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.logout(new RefreshTokenRequest("token-refresh-desconhecido")))
                .isInstanceOf(CredenciaisInvalidasException.class);

        verify(auditoriaAutenticacaoService).registrar(EventoAutenticacao.LOGOUT_FALHA, null);
    }

    @Test
    void falhaAoAuditarNaoAlteraResultadoDaAutenticacao() {
        Usuario usuario = new Usuario("usuario@ifpb.edu.br", passwordEncoder.encode("senha-correta"));
        when(usuarioRepository.findByEmail(usuario.getEmail())).thenReturn(Optional.of(usuario));
        AuditoriaService auditoriaServiceComFalha = mock(AuditoriaService.class);
        org.mockito.Mockito.doThrow(new RuntimeException("falha interna com texto sensível"))
                .when(auditoriaServiceComFalha)
                .registrarEventoAutenticacao(EventoAutenticacao.LOGIN_SUCESSO, null, null);
        auditoriaAutenticacaoService = new AuditoriaAutenticacaoService(auditoriaServiceComFalha);
        authService = new AuthService(
                usuarioRepository, passwordEncoder, jwtService, refreshTokenService, auditoriaAutenticacaoService);

        assertThat(authService.autenticar(new LoginRequest(usuario.getEmail(), "senha-correta")))
                .isNotNull();
    }

    @Test
    void deveAuditarFalhaDeRenovacaoQuandoRequisicaoForNula() {
        assertThatThrownBy(() -> authService.renovar(null))
                .isInstanceOf(CredenciaisInvalidasException.class);

        verify(auditoriaAutenticacaoService).registrar(EventoAutenticacao.RENOVACAO_FALHA, null);
    }

    @Test
    void deveAuditarFalhaDeLogoutQuandoRefreshTokenEstiverEmBranco() {
        assertThatThrownBy(() -> authService.logout(new RefreshTokenRequest(" ")))
                .isInstanceOf(CredenciaisInvalidasException.class);

        verify(auditoriaAutenticacaoService).registrar(EventoAutenticacao.LOGOUT_FALHA, null);
    }

    private static void definirIdUsuario(Usuario usuario, Long id) throws Exception {
        Field campoId = Usuario.class.getDeclaredField("id");
        campoId.setAccessible(true);
        campoId.set(usuario, id);
    }

    @Test
    void deveExecutarComparacaoBCryptMesmoQuandoUsuarioNaoExisteParaEvitarEnumeracao() {
        when(usuarioRepository.findByEmail("naoexiste@ifpb.edu.br")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.autenticar(new LoginRequest("naoexiste@ifpb.edu.br", "QualquerSenha123")))
                .isInstanceOf(CredenciaisInvalidasException.class)
                .hasMessage("Credenciais inválidas.");

        verify(passwordEncoder).matches(eq("QualquerSenha123"), anyString());
    }

    @Test
    void deveRetornarExatamenteAMesmaExcecaoParaEmailInexistenteSenhaIncorretaEUsuarioInativo() throws Exception {
        Usuario existente = new Usuario("admin@ifpb.edu.br", passwordEncoder.encode("SenhaCorreta!"));
        Usuario inativo = new Usuario("inativo@ifpb.edu.br", passwordEncoder.encode("SenhaCorreta!"));
        Field campoAtivo = Usuario.class.getDeclaredField("ativo");
        campoAtivo.setAccessible(true);
        campoAtivo.set(inativo, false);

        when(usuarioRepository.findByEmail("inexistente@ifpb.edu.br")).thenReturn(Optional.empty());
        when(usuarioRepository.findByEmail("admin@ifpb.edu.br")).thenReturn(Optional.of(existente));
        when(usuarioRepository.findByEmail("inativo@ifpb.edu.br")).thenReturn(Optional.of(inativo));

        Throwable erroInexistente = org.assertj.core.api.Assertions.catchThrowable(
                () -> authService.autenticar(new LoginRequest("inexistente@ifpb.edu.br", "SenhaCorreta!")));
        Throwable erroSenhaIncorreta = org.assertj.core.api.Assertions.catchThrowable(
                () -> authService.autenticar(new LoginRequest("admin@ifpb.edu.br", "SenhaErrada!")));
        Throwable erroUsuarioInativo = org.assertj.core.api.Assertions.catchThrowable(
                () -> authService.autenticar(new LoginRequest("inativo@ifpb.edu.br", "SenhaCorreta!")));

        assertThat(erroInexistente)
                .isInstanceOf(CredenciaisInvalidasException.class)
                .hasMessage("Credenciais inválidas.");
        assertThat(erroSenhaIncorreta)
                .isInstanceOf(CredenciaisInvalidasException.class)
                .hasMessage(erroInexistente.getMessage());
        assertThat(erroUsuarioInativo)
                .isInstanceOf(CredenciaisInvalidasException.class)
                .hasMessage(erroInexistente.getMessage());
    }

    @Test
    void deveIncluirRolesAssociadasAoUsuarioNoTokenJwt() {
        Usuario docente = new Usuario("docente@ifpb.edu.br", passwordEncoder.encode("SenhaCorreta!"));
        docente.adicionarRole(new Role("ROLE_PROFESSOR", "Docente"));
        when(usuarioRepository.findByEmail("docente@ifpb.edu.br")).thenReturn(Optional.of(docente));

        TokenResponse token = authService.autenticar(new LoginRequest("docente@ifpb.edu.br", "SenhaCorreta!"));

        assertThat(jwtService.extrairRoles(token.token()))
                .containsExactly("ROLE_PROFESSOR")
                .doesNotContain("ROLE_ADMIN");
        assertThat(token.refreshToken()).hasSize(43);
    }

    @Test
    void deveRotacionarRefreshTokenRevogandoAnteriorEEmitindoNovosTokens() {
        Usuario usuario = new Usuario("admin@ifpb.edu.br", passwordEncoder.encode("SenhaCorreta!"));
        RefreshToken antigo = new RefreshToken(usuario, "refresh-anterior", java.time.Instant.now().plusSeconds(3600));
        when(refreshTokenRepository.findByTokenForUpdate("refresh-anterior")).thenReturn(Optional.of(antigo));

        TokenResponse response = authService.renovar(new RefreshTokenRequest("refresh-anterior"));

        assertThat(antigo.isRevogado()).isTrue();
        assertThat(jwtService.validarEExtrairSubject(response.token())).contains("admin@ifpb.edu.br");
        assertThat(response.refreshToken()).isNotBlank().isNotEqualTo("refresh-anterior");
        verify(refreshTokenRepository).save(org.mockito.ArgumentMatchers.argThat(token ->
                token.getToken().equals(response.refreshToken())));
    }

    @Test
    void deveRejeitarRefreshTokensDesconhecidosExpiradosERevogados() {
        when(refreshTokenRepository.findByTokenForUpdate("desconhecido")).thenReturn(Optional.empty());
        when(refreshTokenRepository.findByTokenForUpdate("expirado")).thenReturn(Optional.of(
                new RefreshToken(new Usuario("admin@ifpb.edu.br", "hash"), "expirado", java.time.Instant.now().minusSeconds(1))));
        RefreshToken revogado = new RefreshToken(
                new Usuario("admin@ifpb.edu.br", "hash"), "revogado", java.time.Instant.now().plusSeconds(3600));
        revogado.revogar();
        when(refreshTokenRepository.findByTokenForUpdate("revogado")).thenReturn(Optional.of(revogado));

        assertThatThrownBy(() -> authService.renovar(new RefreshTokenRequest("desconhecido")))
                .isInstanceOf(CredenciaisInvalidasException.class);
        assertThatThrownBy(() -> authService.renovar(new RefreshTokenRequest("expirado")))
                .isInstanceOf(CredenciaisInvalidasException.class);
        assertThatThrownBy(() -> authService.renovar(new RefreshTokenRequest("revogado")))
                .isInstanceOf(CredenciaisInvalidasException.class);
    }

    @Test
    void deveRevogarRefreshTokenNoLogout() {
        RefreshToken refreshToken = new RefreshToken(
                new Usuario("admin@ifpb.edu.br", "hash"), "refresh-logout", java.time.Instant.now().plusSeconds(3600));
        when(refreshTokenRepository.findByTokenForUpdate("refresh-logout")).thenReturn(Optional.of(refreshToken));

        authService.logout(new RefreshTokenRequest("refresh-logout"));

        assertThat(refreshToken.isRevogado()).isTrue();
        verify(refreshTokenRepository).save(refreshToken);
    }

    @Test
    void deveBloquearRenovacaoQuandoUsuarioEstiverInativo() {
        Usuario usuarioInativo = new Usuario("inativo@ifpb.edu.br", "hash");
        usuarioInativo.setAtivo(false);
        RefreshToken refreshToken = new RefreshToken(
                usuarioInativo, "refresh-inativo", java.time.Instant.now().plusSeconds(3600));
        when(refreshTokenRepository.findByTokenForUpdate("refresh-inativo")).thenReturn(Optional.of(refreshToken));

        org.assertj.core.api.Assertions.assertThatThrownBy(
                        () -> authService.renovar(new RefreshTokenRequest("refresh-inativo")))
                .isInstanceOf(CredenciaisInvalidasException.class);
        assertThat(refreshToken.isRevogado()).isTrue();
    }

    @Test
    void deveRetornarRolesDoUsuarioSemFallbackEstaticoEmObterUsuarioLogado() {
        Usuario pedagogo = new Usuario("pedagogico@ifpb.edu.br", "hash");
        pedagogo.adicionarRole(new Role("ROLE_PEDAGOGICO", "Setor Pedagógico"));
        when(usuarioRepository.findByEmail("pedagogico@ifpb.edu.br")).thenReturn(Optional.of(pedagogo));

        var auth = new UsernamePasswordAuthenticationToken(
                "pedagogico@ifpb.edu.br",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_PEDAGOGICO")));

        UsuarioMeResponse me = authService.obterUsuarioLogado(auth);
        assertThat(me.roles()).containsExactly("ROLE_PEDAGOGICO");

        when(usuarioRepository.findByEmail("semrole@ifpb.edu.br")).thenReturn(Optional.empty());
        var authSemRoles = new UsernamePasswordAuthenticationToken("semrole@ifpb.edu.br", null, List.of());
        UsuarioMeResponse meSemRoles = authService.obterUsuarioLogado(authSemRoles);
        assertThat(meSemRoles.roles()).isEmpty();
    }
}
