package br.edu.ifpb.clai.model.dto;

import br.edu.ifpb.clai.model.StatusPlanoAcao;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PlanoAcaoRequest(
    @Size(max = 50, message = "Matrícula deve ter no máximo 50 caracteres")
    String matriculaAluno,

    Long acompanhamentoId,

    @NotBlank(message = "Semestre de vigência é obrigatório")
    @Size(max = 20, message = "Semestre de vigência deve ter no máximo 20 caracteres")
    String semestreVigencia,

    @NotBlank(message = "Diretrizes e objetivos são obrigatórios")
    String diretrizesObjetivos,

    String acoesPrevistas,

    String responsaveisSetor,

    StatusPlanoAcao status
) {}
