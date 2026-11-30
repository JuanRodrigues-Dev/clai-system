
package br.edu.ifpb.clai.repository;

import br.edu.ifpb.clai.model.Atendimento;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AtendimentoRepository extends JpaRepository<Atendimento, Long> {

    List<Atendimento> findByAcompanhamentoAlunoMatriculaOrderByDataAtendimentoDescHoraInicioDesc(
            String matricula
    );

    long countByDataAtendimentoBetween(LocalDate dataInicio, LocalDate dataFim);
}
