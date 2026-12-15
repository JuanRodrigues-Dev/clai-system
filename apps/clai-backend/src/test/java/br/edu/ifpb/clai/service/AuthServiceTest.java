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
        authService = new AuthService(usuarioRepository, passwordEncoder, jwtService, refreshTokenService);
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
