package br.edu.ifpb.clai.repository;

import br.edu.ifpb.clai.model.PlanoDeAcao;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlanoAcaoRepository extends JpaRepository<PlanoDeAcao, Long> {

    Optional<PlanoDeAcao> findByAcompanhamentoAlunoMatricula(String matricula);

    Optional<PlanoDeAcao> findFirstByAcompanhamentoAlunoMatriculaOrderByAtualizadoEmDesc(String matricula);

    boolean existsByAcompanhamentoIdAndSemestreVigencia(Long acompanhamentoId, String semestreVigencia);
}
