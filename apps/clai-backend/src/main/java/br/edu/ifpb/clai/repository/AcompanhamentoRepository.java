
package br.edu.ifpb.clai.repository;

import br.edu.ifpb.clai.model.Acompanhamento;
import br.edu.ifpb.clai.model.StatusAcompanhamento;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AcompanhamentoRepository extends JpaRepository<Acompanhamento, Long> {

    Optional<Acompanhamento> findByAlunoMatricula(String matricula);

    boolean existsByAlunoId(UUID alunoId);

    long countByStatusAndAlunoAtivoTrue(StatusAcompanhamento status);

    @Query("""
            SELECT aluno.matricula AS matriculaAluno,
                   aluno.nome AS nomeAluno,
                   aluno.curso AS curso,
                   acompanhamento.frequencia AS frequenciaMonitoramento,
                   acompanhamento.status AS statusAcompanhamento,
                   acompanhamento.dataInicio AS dataInicio,
                   MAX(atendimento.dataAtendimento) AS dataUltimoAtendimento
            FROM Acompanhamento acompanhamento
            JOIN acompanhamento.aluno aluno
            LEFT JOIN Atendimento atendimento
                   ON atendimento.acompanhamento = acompanhamento
            WHERE aluno.ativo = true
              AND acompanhamento.status IN :statuses
            GROUP BY aluno.matricula, aluno.nome, aluno.curso,
                     acompanhamento.frequencia, acompanhamento.status,
                     acompanhamento.dataInicio
            """)
    List<AlertaEvasaoProjection> buscarDadosParaAlertas(
            @Param("statuses") List<StatusAcompanhamento> statuses);

    interface AlertaEvasaoProjection {
        String getMatriculaAluno();

        String getNomeAluno();

        String getCurso();

        String getFrequenciaMonitoramento();

        StatusAcompanhamento getStatusAcompanhamento();

        LocalDate getDataInicio();

        LocalDate getDataUltimoAtendimento();
    }
}
