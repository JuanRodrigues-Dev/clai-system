package br.edu.ifpb.clai.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "plano_acao")
public class PlanoDeAcao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "acompanhamento_id", nullable = false)
    private Acompanhamento acompanhamento;

    @Column(name = "semestre_vigencia", nullable = false, length = 20)
    private String semestreVigencia;

    @Column(name = "diretrizes_objetivos", nullable = false, columnDefinition = "text")
    private String diretrizesObjetivos;

    @Column(name = "acoes_previstas", columnDefinition = "text")
    private String acoesPrevistas;

    @Column(name = "responsaveis_setor", columnDefinition = "text")
    private String responsaveisSetor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private StatusPlanoAcao status = StatusPlanoAcao.RASCUNHO;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private Instant atualizadoEm;

    @PrePersist
    protected void aoCriar() {
        Instant agora = Instant.now();
        criadoEm = agora;
        atualizadoEm = agora;
        if (status == null) {
            status = StatusPlanoAcao.RASCUNHO;
        }
    }

    @PreUpdate
    protected void aoAtualizar() {
        atualizadoEm = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Acompanhamento getAcompanhamento() {
        return acompanhamento;
    }

    public void setAcompanhamento(Acompanhamento acompanhamento) {
        this.acompanhamento = acompanhamento;
    }

    public String getSemestreVigencia() {
        return semestreVigencia;
    }

    public void setSemestreVigencia(String semestreVigencia) {
        this.semestreVigencia = semestreVigencia;
    }

    public String getDiretrizesObjetivos() {
        return diretrizesObjetivos;
    }

    public void setDiretrizesObjetivos(String diretrizesObjetivos) {
        this.diretrizesObjetivos = diretrizesObjetivos;
    }

    public String getAcoesPrevistas() {
        return acoesPrevistas;
    }

    public void setAcoesPrevistas(String acoesPrevistas) {
        this.acoesPrevistas = acoesPrevistas;
    }

    public String getResponsaveisSetor() {
        return responsaveisSetor;
    }

    public void setResponsaveisSetor(String responsaveisSetor) {
        this.responsaveisSetor = responsaveisSetor;
    }

    public StatusPlanoAcao getStatus() {
        return status;
    }

    public void setStatus(StatusPlanoAcao status) {
        this.status = status;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public Instant getAtualizadoEm() {
        return atualizadoEm;
    }
}
