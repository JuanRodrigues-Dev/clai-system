package br.edu.ifpb.clai.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.edu.ifpb.clai.model.Aluno;
import br.edu.ifpb.clai.model.dto.AlunoUpdateStatusRequest;
import br.edu.ifpb.clai.repository.AlunoRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AlunoServiceTest {

    @Mock
    private AlunoRepository alunoRepository;

    @Mock
    private ConfirmacaoSenhaService confirmacaoSenhaService;

    @InjectMocks
    private AlunoService alunoService;

    @Test
    void deveInativarAlunoAposConfirmacaoDaSenha() {
        Aluno aluno = new Aluno();
        aluno.setMatricula("2024001");

        when(alunoRepository.findByMatricula("2024001"))
                .thenReturn(Optional.of(aluno));

        alunoService.atualizarStatus(
                "2024001",
                new AlunoUpdateStatusRequest(false, "SenhaCorreta123"));

        verify(confirmacaoSenhaService)
                .validarSenhaUsuarioAutenticado("SenhaCorreta123");
        verify(alunoRepository).save(aluno);
    }

    @Test
    void naoDeveSalvarAlunoQuandoConfirmacaoDeSenhaFalhar() {
        doThrow(new CredenciaisInvalidasException())
                .when(confirmacaoSenhaService)
                .validarSenhaUsuarioAutenticado("SenhaErrada123");

        assertThatThrownBy(() -> alunoService.atualizarStatus(
                "2024001",
                new AlunoUpdateStatusRequest(false, "SenhaErrada123")))
                .isInstanceOf(CredenciaisInvalidasException.class);

        verify(alunoRepository, never()).findByMatricula("2024001");
        verify(alunoRepository, never()).save(any(Aluno.class));
    }

    @Test
    void devePermitirReativacaoSemConfirmacaoDeSenha() {
        Aluno aluno = new Aluno();
        aluno.setMatricula("2024001");
        aluno.setAtivo(false);

        when(alunoRepository.findByMatricula("2024001"))
                .thenReturn(Optional.of(aluno));

        alunoService.atualizarStatus(
                "2024001",
                new AlunoUpdateStatusRequest(true));

        verify(confirmacaoSenhaService, never())
                .validarSenhaUsuarioAutenticado(any());
        verify(alunoRepository).save(aluno);
    }

    @Test
    void deveExigirSenhaParaInativacao() {
        doThrow(new CredenciaisInvalidasException())
                .when(confirmacaoSenhaService)
                .validarSenhaUsuarioAutenticado(null);

        assertThatThrownBy(() -> alunoService.atualizarStatus(
                "2024001",
                new AlunoUpdateStatusRequest(false)))
                .isInstanceOf(CredenciaisInvalidasException.class);

        verify(confirmacaoSenhaService)
                .validarSenhaUsuarioAutenticado(null);
        verify(alunoRepository, never()).findByMatricula("2024001");
        verify(alunoRepository, never()).save(any(Aluno.class));
    }
}