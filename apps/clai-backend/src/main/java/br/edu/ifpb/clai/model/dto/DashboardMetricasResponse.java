package br.edu.ifpb.clai.model.dto;

import java.time.LocalDate;
import java.util.List;

public record DashboardMetricasResponse(
    long totalEstudantesAtivos,
    long totalAcompanhamentosAtivos,
    long totalAcompanhamentosAlta,
    long totalAcompanhamentosEvasao,
    long totalEstudantesComPei,
    long totalPeisHomologados,
    long atendimentosMesAtual,
    long totalAtendimentosRealizados,
    List<AlertaEvasaoResponse> alertasRiscoEvasao
) {
    public record AlertaEvasaoResponse(
        String matriculaAluno,
        String nomeAluno,
        String curso,
        String frequenciaMonitoramento,
        LocalDate dataUltimoAtendimento,
        long diasSemAtendimento,
        String nivelAtencao,
        String motivoAlerta
    ) {}
}
