package br.edu.ifpb.clai.service;

import br.edu.ifpb.clai.model.StatusAcompanhamento;
import br.edu.ifpb.clai.model.dto.DashboardMetricasResponse;
import br.edu.ifpb.clai.model.dto.DashboardMetricasResponse.AlertaEvasaoResponse;
import br.edu.ifpb.clai.repository.AcompanhamentoRepository;
import br.edu.ifpb.clai.repository.AlunoRepository;
import br.edu.ifpb.clai.repository.AtendimentoRepository;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {

    private final AlunoRepository alunoRepository;
    private final AcompanhamentoRepository acompanhamentoRepository;
    private final AtendimentoRepository atendimentoRepository;

    public DashboardService(
            AlunoRepository alunoRepository,
            AcompanhamentoRepository acompanhamentoRepository,
            AtendimentoRepository atendimentoRepository) {
        this.alunoRepository = alunoRepository;
        this.acompanhamentoRepository = acompanhamentoRepository;
        this.atendimentoRepository = atendimentoRepository;
    }

    @Transactional(readOnly = true)
    public DashboardMetricasResponse buscarMetricas() {
        LocalDate hoje = LocalDate.now();
        LocalDate primeiroDiaMes = YearMonth.now().atDay(1);

        long estudantesAcompanhadosAtivos =
                acompanhamentoRepository.countByStatusAndAlunoAtivoTrue(
                        StatusAcompanhamento.EM_ANDAMENTO
                );

        long atendimentosMesAtual =
                atendimentoRepository.countByDataAtendimentoBetween(
                        primeiroDiaMes,
                        hoje
                );

        long totalEstudantesAtivos = alunoRepository.countByAtivoTrue();
        long totalAcompanhamentosAlta = contarAcompanhamentos(StatusAcompanhamento.ALTA)
                + contarAcompanhamentos(StatusAcompanhamento.CONCLUIDO);
        long totalAcompanhamentosEvasao = contarAcompanhamentos(StatusAcompanhamento.EVASAO)
                + contarAcompanhamentos(StatusAcompanhamento.PAUSADO);
        long totalAtendimentosRealizados = atendimentoRepository.count();
        List<AlertaEvasaoResponse> alertas = buscarAlertas(hoje);

        return new DashboardMetricasResponse(
                estudantesAcompanhadosAtivos,
                atendimentosMesAtual,
                alertas.size(),
                totalEstudantesAtivos,
                totalAcompanhamentosAlta,
                totalAcompanhamentosEvasao,
                totalAtendimentosRealizados,
                alertas
        );
    }

    @Transactional(readOnly = true)
    public Page<AlertaEvasaoResponse> listarAlertas(Pageable pageable) {
        List<AlertaEvasaoResponse> alertas = buscarAlertas(LocalDate.now());
        int inicio = (int) Math.min(pageable.getOffset(), alertas.size());
        int fim = Math.min(inicio + pageable.getPageSize(), alertas.size());
        return new PageImpl<>(alertas.subList(inicio, fim), pageable, alertas.size());
    }

    private long contarAcompanhamentos(StatusAcompanhamento status) {
        return acompanhamentoRepository.countByStatusAndAlunoAtivoTrue(status);
    }

    private List<AlertaEvasaoResponse> buscarAlertas(LocalDate hoje) {
        List<AlertaEvasaoResponse> alertas = new ArrayList<>();
        List<AcompanhamentoRepository.AlertaEvasaoProjection> acompanhamentos =
                acompanhamentoRepository.buscarDadosParaAlertas(List.of(
                        StatusAcompanhamento.EM_ANDAMENTO,
                        StatusAcompanhamento.PAUSADO
                ));

        for (var acompanhamento : acompanhamentos) {
            LocalDate ultimoAtendimento = acompanhamento.getDataUltimoAtendimento();
            long diasSemAtendimento = Math.max(0, ChronoUnit.DAYS.between(
                    ultimoAtendimento != null ? ultimoAtendimento : acompanhamento.getDataInicio(),
                    hoje
            ));
            boolean pausado = acompanhamento.getStatusAcompanhamento() == StatusAcompanhamento.PAUSADO;
            if (ultimoAtendimento != null && diasSemAtendimento < 30 && !pausado) {
                continue;
            }

            String motivo = pausado && diasSemAtendimento < 30
                    ? "Acompanhamento pausado — requer verificação."
                    : "Estudante há " + diasSemAtendimento
                            + " dias sem registro de atendimento na CLAI.";
            alertas.add(new AlertaEvasaoResponse(
                    acompanhamento.getMatriculaAluno(),
                    acompanhamento.getNomeAluno(),
                    acompanhamento.getCurso(),
                    acompanhamento.getFrequenciaMonitoramento(),
                    acompanhamento.getStatusAcompanhamento(),
                    ultimoAtendimento,
                    diasSemAtendimento,
                    ultimoAtendimento == null
                                    ? (diasSemAtendimento >= 30 ? "CRITICO" : "ATENCAO")
                                    : (diasSemAtendimento >= 45 ? "CRITICO" : "ATENCAO"),
                    motivo
            ));
        }

        alertas.sort(Comparator.comparingLong(AlertaEvasaoResponse::diasSemAtendimento).reversed());
        return alertas;
    }
}

