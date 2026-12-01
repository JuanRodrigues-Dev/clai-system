package br.edu.ifpb.clai.model.dto;

import br.edu.ifpb.clai.model.Aluno;
import br.edu.ifpb.clai.model.PlanoDeAcao;
import br.edu.ifpb.clai.model.StatusPlanoAcao;
import java.time.Instant;

public record PlanoAcaoResponse(
    Long id,
    Long acompanhamentoId,
    String matriculaAluno,
    String nomeAluno,
    String semestreVigencia,
    String diretrizesObjetivos,
    String acoesPrevistas,
    String responsaveisSetor,
    StatusPlanoAcao status,
    Instant criadoEm,
    Instant atualizadoEm
) {
    public static PlanoAcaoResponse fromEntity(PlanoDeAcao plano) {
        Aluno aluno = plano.getAcompanhamento().getAluno();
        return new PlanoAcaoResponse(
                plano.getId(),
                plano.getAcompanhamento().getId(),
                aluno.getMatricula(),
                aluno.getNome(),
                plano.getSemestreVigencia(),
                plano.getDiretrizesObjetivos(),
                plano.getAcoesPrevistas(),
                plano.getResponsaveisSetor(),
                plano.getStatus(),
                plano.getCriadoEm(),
                plano.getAtualizadoEm()
        );
    }
}
