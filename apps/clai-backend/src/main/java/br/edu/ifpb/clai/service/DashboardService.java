package br.edu.ifpb.clai.service;

import br.edu.ifpb.clai.model.Acompanhamento;
import br.edu.ifpb.clai.model.Aluno;
import br.edu.ifpb.clai.model.Atendimento;
import br.edu.ifpb.clai.model.Pei;
import br.edu.ifpb.clai.model.StatusAcompanhamento;
import br.edu.ifpb.clai.model.StatusPei;
import br.edu.ifpb.clai.model.dto.DashboardMetricasResponse;
import br.edu.ifpb.clai.model.dto.DashboardMetricasResponse.AlertaEvasaoResponse;
import br.edu.ifpb.clai.repository.AcompanhamentoRepository;
import br.edu.ifpb.clai.repository.AlunoRepository;
import br.edu.ifpb.clai.repository.AtendimentoRepository;
import br.edu.ifpb.clai.repository.PeiRepository;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {

    private final AlunoRepository alunoRepository;
    private final AcompanhamentoRepository acompanhamentoRepository;
    private final AtendimentoRepository atendimentoRepository;
    private final PeiRepository peiRepository;

    public DashboardService(
            AlunoRepository alunoRepository,
            AcompanhamentoRepository acompanhamentoRepository,
            AtendimentoRepository atendimentoRepository,
            PeiRepository peiRepository) {
        this.alunoRepository = alunoRepository;
        this.acompanhamentoRepository = acompanhamentoRepository;
        this.atendimentoRepository = atendimentoRepository;
        this.peiRepository = peiRepository;
    }

    @Transactional(readOnly = true)
    public DashboardMetricasResponse obterMetricas() {
        List<Aluno> todosAlunos = alunoRepository.findAll();
        List<Acompanhamento> acompanhamentos = acompanhamentoRepository.findAll();
        List<Atendimento> atendimentos = atendimentoRepository.findAll();
        List<Pei> peis = peiRepository.findAll();

        long totalEstudantesAtivos = todosAlunos.stream()
                .filter(Aluno::isAtivo)
                .count();

        long totalAcompanhamentosAtivos = acompanhamentos.stream()
                .filter(a -> a.getStatus() == StatusAcompanhamento.EM_ANDAMENTO)
                .count();

        long totalAcompanhamentosAlta = acompanhamentos.stream()
                .filter(a -> a.getStatus() == StatusAcompanhamento.ALTA
                        || a.getStatus() == StatusAcompanhamento.CONCLUIDO)
                .count();

        long totalAcompanhamentosEvasao = acompanhamentos.stream()
                .filter(a -> a.getStatus() == StatusAcompanhamento.EVASAO
                        || a.getStatus() == StatusAcompanhamento.PAUSADO)
                .count();

        long totalEstudantesComPei = peis.size();
        long totalPeisHomologados = peis.stream()
                .filter(p -> p.getStatus() == StatusPei.HOMOLOGADO)
                .count();

        YearMonth mesAtual = YearMonth.now();
        long atendimentosMesAtual = atendimentos.stream()
                .filter(at -> at.getDataAtendimento() != null
                        && YearMonth.from(at.getDataAtendimento()).equals(mesAtual))
                .count();

        long totalAtendimentosRealizados = atendimentos.size();

        Map<Long, Optional<LocalDate>> ultimaDataPorAcompanhamento = atendimentos.stream()
                .filter(at -> at.getAcompanhamento() != null && at.getDataAtendimento() != null)
                .collect(Collectors.groupingBy(
                        at -> at.getAcompanhamento().getId(),
                        Collectors.mapping(
                                Atendimento::getDataAtendimento,
                                Collectors.maxBy(Comparator.naturalOrder()))));

        LocalDate hoje = LocalDate.now();
        List<AlertaEvasaoResponse> alertas = new ArrayList<>();

        for (Acompanhamento acomp : acompanhamentos) {
            Aluno aluno = acomp.getAluno();
            if (aluno == null || !aluno.isAtivo()) {
                continue;
            }
            if (acomp.getStatus() != StatusAcompanhamento.EM_ANDAMENTO
                    && acomp.getStatus() != StatusAcompanhamento.PAUSADO) {
                continue;
            }

            LocalDate ultimaData = ultimaDataPorAcompanhamento
                    .getOrDefault(acomp.getId(), Optional.empty())
                    .orElse(null);

            if (ultimaData == null) {
                LocalDate referencia = acomp.getDataInicio() != null ? acomp.getDataInicio() : hoje;
                long dias = Math.max(0, ChronoUnit.DAYS.between(referencia, hoje));
                alertas.add(new AlertaEvasaoResponse(
                        aluno.getMatricula(),
                        aluno.getNome(),
                        aluno.getCurso(),
                        acomp.getFrequencia(),
                        null,
                        dias,
                        dias >= 30 ? "CRITICO" : "ATENCAO",
                        "Acompanhamento aberto sem nenhuma sessão de atendimento pontual registrada."
                ));
            } else {
                long dias = Math.max(0, ChronoUnit.DAYS.between(ultimaData, hoje));
                if (dias >= 30 || acomp.getStatus() == StatusAcompanhamento.PAUSADO) {
                    alertas.add(new AlertaEvasaoResponse(
                            aluno.getMatricula(),
                            aluno.getNome(),
                            aluno.getCurso(),
                            acomp.getFrequencia(),
                            ultimaData,
                            dias,
                            dias >= 45 ? "CRITICO" : "ATENCAO",
                            dias >= 30
                                    ? "Estudante há " + dias + " dias sem registro de atendimento na CLAI."
                                    : "Acompanhamento marcado como pausado/trancado — requer verificação."
                    ));
                }
            }
        }

        alertas.sort(Comparator.comparingLong(AlertaEvasaoResponse::diasSemAtendimento).reversed());

        return new DashboardMetricasResponse(
                totalEstudantesAtivos,
                totalAcompanhamentosAtivos,
                totalAcompanhamentosAlta,
                totalAcompanhamentosEvasao,
                totalEstudantesComPei,
                totalPeisHomologados,
                atendimentosMesAtual,
                totalAtendimentosRealizados,
                alertas
        );
    }
}
