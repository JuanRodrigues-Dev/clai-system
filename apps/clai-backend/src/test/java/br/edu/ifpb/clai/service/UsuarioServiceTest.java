package br.edu.ifpb.clai.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.edu.ifpb.clai.model.Usuario;
import br.edu.ifpb.clai.model.dto.UsuarioGestaoResponse;
import br.edu.ifpb.clai.repository.RoleRepository;
import br.edu.ifpb.clai.repository.UsuarioRepository;
import br.edu.ifpb.clai.service.exception.CredenciaisInvalidasException;
import br.edu.ifpb.clai.service.exception.RegraDeNegocioException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private RefreshTokenService refreshTokenService;

    @Mock
    private ConfirmacaoSenhaService confirmacaoSenhaService;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void deveRevogarRefreshTokensAoInativarUsuario() {
        Usuario docente = new Usuario("docente@ifpb.edu.br", "hash");
        when(usuarioRepository.findById(5L)).thenReturn(Optional.of(docente));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        UsuarioGestaoResponse response = usuarioService.alterarStatus(5L, false, "admin@ifpb.edu.br", "SenhaCorreta123");

        assertThat(response.ativo()).isFalse();
        verify(confirmacaoSenhaService).validarSenhaUsuarioAutenticado("SenhaCorreta123");
        verify(refreshTokenService).revogarTodosDoUsuario(5L);
    }

    @Test
    void naoDeveRevogarTokensAoReativarUsuario() {
        Usuario docente = new Usuario("docente@ifpb.edu.br", "hash");
        docente.setAtivo(false);
        when(usuarioRepository.findById(5L)).thenReturn(Optional.of(docente));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        UsuarioGestaoResponse response = usuarioService.alterarStatus(5L, true, "admin@ifpb.edu.br", null);

        assertThat(response.ativo()).isTrue();
        verify(refreshTokenService, never()).revogarTodosDoUsuario(any());
    }

    @Test
    void deveImpedirAdminDeInativarPropriaConta() {
        Usuario admin = new Usuario("admin@ifpb.edu.br", "hash");
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(admin));

        assertThatThrownBy(() -> usuarioService.alterarStatus(1L, false, "admin@ifpb.edu.br", null))
                .isInstanceOf(RegraDeNegocioException.class);
        verify(refreshTokenService, never()).revogarTodosDoUsuario(any());
    }

    @Test
    void deveRejeitarSenhaIncorretaAoInativarUsuario() {
        Usuario docente = new Usuario("docente@ifpb.edu.br", "hash");
        when(usuarioRepository.findById(5L)).thenReturn(Optional.of(docente));
        doThrow(new CredenciaisInvalidasException())
                .when(confirmacaoSenhaService)
                .validarSenhaUsuarioAutenticado("SenhaIncorreta123");

        assertThatThrownBy(() -> usuarioService.alterarStatus(
                5L, false, "admin@ifpb.edu.br", "SenhaIncorreta123"))
                .isInstanceOf(CredenciaisInvalidasException.class);

        verify(usuarioRepository, never()).save(any(Usuario.class));
        verify(refreshTokenService, never()).revogarTodosDoUsuario(any());
    }

    @Test
    void deveRejeitarAusenciaDeSenhaAoInativarUsuario() {
        Usuario docente = new Usuario("docente@ifpb.edu.br", "hash");
        when(usuarioRepository.findById(5L)).thenReturn(Optional.of(docente));
        doThrow(new CredenciaisInvalidasException())
                .when(confirmacaoSenhaService)
                .validarSenhaUsuarioAutenticado(null);

        assertThatThrownBy(() -> usuarioService.alterarStatus(
                5L, false, "admin@ifpb.edu.br", null))
                .isInstanceOf(CredenciaisInvalidasException.class);

        verify(usuarioRepository, never()).save(any(Usuario.class));
        verify(refreshTokenService, never()).revogarTodosDoUsuario(any());
    }

    @Test
    void deveListarUsuariosPaginadosSemFiltro() {
        Pageable pageable = PageRequest.of(0, 20);
        Usuario docente = new Usuario("docente@ifpb.edu.br", "hash");
        when(usuarioRepository.findAll(pageable))
                .thenReturn(new PageImpl<>(List.of(docente), pageable, 1));

        var pagina = usuarioService.listarPaginado(null, pageable);

        assertThat(pagina.getTotalElements()).isEqualTo(1);
        assertThat(pagina.getContent().get(0).email()).isEqualTo("docente@ifpb.edu.br");
        verify(usuarioRepository).findAll(pageable);
    }

    @Test
    void deveFiltrarUsuariosPorEmailPaginado() {
        Pageable pageable = PageRequest.of(0, 20);
        Usuario docente = new Usuario("docente@ifpb.edu.br", "hash");
        when(usuarioRepository.findByEmailContainingIgnoreCase("docente", pageable))
                .thenReturn(new PageImpl<>(List.of(docente), pageable, 1));

        var pagina = usuarioService.listarPaginado("docente", pageable);

        assertThat(pagina.getTotalElements()).isEqualTo(1);
        verify(usuarioRepository).findByEmailContainingIgnoreCase("docente", pageable);
    }
}
