package br.edu.ifpb.clai.model.dto;

import br.edu.ifpb.clai.model.StatusAcompanhamento;
import java.time.LocalDate;
import java.util.List;

public record DashboardMetricasResponse(
        long totalEstudantesAcompanhadosAtivos,
        long totalAtendimentosMesAtual,
        long totalAlunosEmRiscoDeEvasao,
        long totalEstudantesAtivos,
        long totalAcompanhamentosAlta,
        long totalAcompanhamentosEvasao,
        long totalAtendimentosRealizados,
        List<AlertaEvasaoResponse> alertasRiscoEvasao
) {
    public DashboardMetricasResponse {
        alertasRiscoEvasao = List.copyOf(alertasRiscoEvasao);
    }

    public record AlertaEvasaoResponse(
            String matriculaAluno,
            String nomeAluno,
            String curso,
            String frequenciaMonitoramento,
            StatusAcompanhamento statusAcompanhamento,
            LocalDate dataUltimoAtendimento,
            long diasSemAtendimento,
            String nivelAtencao,
            String motivoAlerta
    ) {}
}
