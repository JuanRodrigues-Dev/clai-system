package br.edu.ifpb.clai.model.dto;

import br.edu.ifpb.clai.model.Rai;
import java.time.Instant;
import java.time.LocalDate;

public record RaiResponse(
    Long id,
    Long peaDisciplinaId,
    String disciplinaNome,
    String nomeProfessor,
    String frequenciaAvaliada,
    String eficaciaAdaptacoes,
    String parecerDocente,
    String ajustesRecomendados,
    LocalDate dataAvaliacao,
    Instant criadoEm
) {

    public static RaiResponse fromEntity(Rai rai) {
        return new RaiResponse(
            rai.getId(),
            rai.getPeaDisciplina().getId(),
            rai.getPeaDisciplina().getDisciplina().getNome(),
            rai.getPeaDisciplina().getNomeProfessor(),
            rai.getFrequenciaAvaliada(),
            rai.getEficaciaAdaptacoes(),
            rai.getParecerDocente(),
            rai.getAjustesRecomendados(),
            rai.getDataAvaliacao(),
            rai.getCriadoEm()
        );
    }
}
