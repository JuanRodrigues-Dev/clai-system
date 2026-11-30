package br.edu.ifpb.clai.model.dto;

import br.edu.ifpb.clai.model.PeaDisciplina;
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
        PeaDisciplina pea = rai.getPeaDisciplina();
        return new RaiResponse(
                rai.getId(),
                pea.getId(),
                pea.getDisciplina() != null ? pea.getDisciplina().getNome() : null,
                pea.getNomeProfessor(),
                rai.getFrequenciaAvaliada(),
                rai.getEficaciaAdaptacoes(),
                rai.getParecerDocente(),
                rai.getAjustesRecomendados(),
                rai.getDataAvaliacao(),
                rai.getCriadoEm()
        );
    }
}
