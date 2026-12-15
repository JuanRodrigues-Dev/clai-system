package br.edu.ifpb.clai.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.edu.ifpb.clai.model.StatusAcompanhamento;
import br.edu.ifpb.clai.repository.AcompanhamentoRepository;
import br.edu.ifpb.clai.repository.AlunoRepository;
import br.edu.ifpb.clai.repository.AtendimentoRepository;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private AlunoRepository alunoRepository;

    @Mock
    private AcompanhamentoRepository acompanhamentoRepository;

    @Mock
    private AtendimentoRepository atendimentoRepository;

    @InjectMocks
    private DashboardService dashboardService;

    @Test
    void deveRetornarTodasAsMetricasDoDashboard() {
        LocalDate hoje = LocalDate.now();
        LocalDate primeiroDiaMes = YearMonth.now().atDay(1);

        when(acompanhamentoRepository.countByStatusAndAlunoAtivoTrue(
                StatusAcompanhamento.EM_ANDAMENTO
        )).thenReturn(12L);
        when(acompanhamentoRepository.countByStatusAndAlunoAtivoTrue(
                StatusAcompanhamento.ALTA
        )).thenReturn(2L);
        when(acompanhamentoRepository.countByStatusAndAlunoAtivoTrue(
                StatusAcompanhamento.CONCLUIDO
        )).thenReturn(1L);
        when(acompanhamentoRepository.countByStatusAndAlunoAtivoTrue(
                StatusAcompanhamento.EVASAO
        )).thenReturn(3L);
        when(acompanhamentoRepository.countByStatusAndAlunoAtivoTrue(
                StatusAcompanhamento.PAUSADO
        )).thenReturn(1L);
        when(alunoRepository.countByAtivoTrue()).thenReturn(20L);
        when(acompanhamentoRepository.buscarDadosParaAlertas(List.of(
                StatusAcompanhamento.EM_ANDAMENTO,
                StatusAcompanhamento.PAUSADO
        ))).thenReturn(List.of());

        when(atendimentoRepository.countByDataAtendimentoBetween(
                primeiroDiaMes,
                hoje
        )).thenReturn(8L);
        when(atendimentoRepository.count()).thenReturn(31L);

        var response = dashboardService.buscarMetricas();

        assertEquals(12L, response.totalEstudantesAcompanhadosAtivos());
        assertEquals(8L, response.totalAtendimentosMesAtual());
        assertEquals(0L, response.totalAlunosEmRiscoDeEvasao());
        assertEquals(20L, response.totalEstudantesAtivos());
        assertEquals(3L, response.totalAcompanhamentosAlta());
        assertEquals(4L, response.totalAcompanhamentosEvasao());
        assertEquals(31L, response.totalAtendimentosRealizados());
        assertEquals(List.of(), response.alertasRiscoEvasao());

        verify(acompanhamentoRepository)
                .countByStatusAndAlunoAtivoTrue(StatusAcompanhamento.EM_ANDAMENTO);
        verify(alunoRepository).countByAtivoTrue();
        verify(acompanhamentoRepository).buscarDadosParaAlertas(List.of(
                StatusAcompanhamento.EM_ANDAMENTO,
                StatusAcompanhamento.PAUSADO
        ));

        verify(atendimentoRepository)
                .countByDataAtendimentoBetween(primeiroDiaMes, hoje);
        verify(atendimentoRepository).count();
    }

    @Test
    void devePaginarAlertasDeEvasao() {
        LocalDate hoje = LocalDate.now();
        var a1 = alertaProjection("2024001", "Ana", hoje.minusDays(60));
        var a2 = alertaProjection("2024002", "Bruno", hoje.minusDays(45));
        var a3 = alertaProjection("2024003", "Carla", hoje.minusDays(30));

        when(acompanhamentoRepository.buscarDadosParaAlertas(List.of(
                StatusAcompanhamento.EM_ANDAMENTO,
                StatusAcompanhamento.PAUSADO
        ))).thenReturn(List.of(a3, a1, a2));

        var pagina = dashboardService.listarAlertas(PageRequest.of(1, 2));

        assertEquals(3L, pagina.getTotalElements());
        assertEquals(2, pagina.getTotalPages());
        assertEquals(1, pagina.getContent().size());
        assertEquals("2024003", pagina.getContent().get(0).matriculaAluno());
    }

    private static AcompanhamentoRepository.AlertaEvasaoProjection alertaProjection(
            String matricula, String nome, LocalDate ultimoAtendimento) {
        var projection = mock(AcompanhamentoRepository.AlertaEvasaoProjection.class);
        when(projection.getMatriculaAluno()).thenReturn(matricula);
        when(projection.getNomeAluno()).thenReturn(nome);
        when(projection.getCurso()).thenReturn("ADS");
        when(projection.getFrequenciaMonitoramento()).thenReturn("Quinzenal");
        when(projection.getStatusAcompanhamento()).thenReturn(StatusAcompanhamento.EM_ANDAMENTO);
        when(projection.getDataUltimoAtendimento()).thenReturn(ultimoAtendimento);
        return projection;
    }
}
