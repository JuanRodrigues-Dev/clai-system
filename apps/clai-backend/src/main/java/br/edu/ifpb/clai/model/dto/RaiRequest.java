package br.edu.ifpb.clai.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record RaiRequest(

    @NotNull(message = "Identificador da disciplina adaptada (PEA) é obrigatório")
    Long peaDisciplinaId,

    @Size(max = 120, message = "Frequência avaliada deve ter no máximo 120 caracteres")
    String frequenciaAvaliada,

    @NotBlank(message = "Avaliação da eficácia das adaptações é obrigatória")
    String eficaciaAdaptacoes,

    @NotBlank(message = "Parecer pedagógico docente é obrigatório")
    String parecerDocente,

    String ajustesRecomendados,

    @NotNull(message = "Data da avaliação é obrigatória")
    LocalDate dataAvaliacao

) {}
