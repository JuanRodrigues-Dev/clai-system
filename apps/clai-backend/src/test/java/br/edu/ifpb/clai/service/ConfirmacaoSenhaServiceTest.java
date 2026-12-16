package br.edu.ifpb.clai.service;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import br.edu.ifpb.clai.model.Usuario;
import br.edu.ifpb.clai.repository.UsuarioRepository;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class ConfirmacaoSenhaServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private ConfirmacaoSenhaService confirmacaoSenhaService;

    @BeforeEach
    void setUp() {
        confirmacaoSenhaService =
                new ConfirmacaoSenhaService(usuarioRepository, passwordEncoder);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "admin@ifpb.edu.br",
                        null,
                        java.util.List.of()));
    }

    @AfterEach
    void limparContextoDeSeguranca() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void deveAceitarSenhaCorretaDoUsuarioAutenticado() {
        Usuario admin = new Usuario("admin@ifpb.edu.br", "hash-senha");

        when(usuarioRepository.findByEmail("admin@ifpb.edu.br"))
                .thenReturn(Optional.of(admin));
        when(passwordEncoder.matches("SenhaCorreta123", "hash-senha"))
                .thenReturn(true);

        assertThatCode(() ->
                confirmacaoSenhaService.validarSenhaUsuarioAutenticado("SenhaCorreta123"))
                .doesNotThrowAnyException();

        verify(passwordEncoder).matches("SenhaCorreta123", "hash-senha");
    }

    @Test
    void deveRejeitarSenhaIncorreta() {
        Usuario admin = new Usuario("admin@ifpb.edu.br", "hash-senha");

        when(usuarioRepository.findByEmail("admin@ifpb.edu.br"))
                .thenReturn(Optional.of(admin));
        when(passwordEncoder.matches("SenhaErrada123", "hash-senha"))
                .thenReturn(false);

        assertThatThrownBy(() ->
                confirmacaoSenhaService.validarSenhaUsuarioAutenticado("SenhaErrada123"))
                .isInstanceOf(CredenciaisInvalidasException.class);
    }

    @Test
    void deveRejeitarSenhaAusente() {
        assertThatThrownBy(() ->
                confirmacaoSenhaService.validarSenhaUsuarioAutenticado(null))
                .isInstanceOf(CredenciaisInvalidasException.class);

        verifyNoInteractions(usuarioRepository, passwordEncoder);
    }

    @Test
    void deveRejeitarUsuarioAutenticadoInexistente() {
        when(usuarioRepository.findByEmail("admin@ifpb.edu.br"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                confirmacaoSenhaService.validarSenhaUsuarioAutenticado("SenhaCorreta123"))
                .isInstanceOf(CredenciaisInvalidasException.class);
    }

    @Test
    void deveRejeitarUsuarioAutenticadoInativo() {
        Usuario admin = new Usuario("admin@ifpb.edu.br", "hash-senha");
        admin.setAtivo(false);

        when(usuarioRepository.findByEmail("admin@ifpb.edu.br"))
                .thenReturn(Optional.of(admin));

        assertThatThrownBy(() ->
                confirmacaoSenhaService.validarSenhaUsuarioAutenticado("SenhaCorreta123"))
                .isInstanceOf(CredenciaisInvalidasException.class);
    }

    @Test
    void deveRejeitarAusenciaDeAutenticacao() {
        SecurityContextHolder.clearContext();

        assertThatThrownBy(() ->
                confirmacaoSenhaService.validarSenhaUsuarioAutenticado("SenhaCorreta123"))
                .isInstanceOf(CredenciaisInvalidasException.class);

        verifyNoInteractions(usuarioRepository, passwordEncoder);
    }
}