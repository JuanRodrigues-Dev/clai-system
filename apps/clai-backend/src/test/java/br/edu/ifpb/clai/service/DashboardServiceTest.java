package br.edu.ifpb.clai.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
}
