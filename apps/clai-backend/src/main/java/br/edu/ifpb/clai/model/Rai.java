package br.edu.ifpb.clai.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
import java.time.LocalDate;

@Entity
@Table(name = "rai")
public class Rai {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pea_disciplina_id", nullable = false)
    private PeaDisciplina peaDisciplina;

    @Column(name = "frequencia_avaliada", length = 100)
    private String frequenciaAvaliada;

    @Column(name = "eficacia_adaptacoes", nullable = false, columnDefinition = "text")
    private String eficaciaAdaptacoes;

    @Column(name = "parecer_docente", nullable = false, columnDefinition = "text")
    private String parecerDocente;

    @Column(name = "ajustes_recomendados", columnDefinition = "text")
    private String ajustesRecomendados;

    @Column(name = "data_avaliacao", nullable = false)
    private LocalDate dataAvaliacao;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private Instant atualizadoEm;

    @PrePersist
    protected void aoCriar() {
        Instant agora = Instant.now();
        criadoEm = agora;
        atualizadoEm = agora;
    }

    @PreUpdate
    protected void aoAtualizar() {
        atualizadoEm = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public PeaDisciplina getPeaDisciplina() {
        return peaDisciplina;
    }

    public void setPeaDisciplina(PeaDisciplina peaDisciplina) {
        this.peaDisciplina = peaDisciplina;
    }

    public String getFrequenciaAvaliada() {
        return frequenciaAvaliada;
    }

    public void setFrequenciaAvaliada(String frequenciaAvaliada) {
        this.frequenciaAvaliada = frequenciaAvaliada;
    }

    public String getEficaciaAdaptacoes() {
        return eficaciaAdaptacoes;
    }

    public void setEficaciaAdaptacoes(String eficaciaAdaptacoes) {
        this.eficaciaAdaptacoes = eficaciaAdaptacoes;
    }

    public String getParecerDocente() {
        return parecerDocente;
    }

    public void setParecerDocente(String parecerDocente) {
        this.parecerDocente = parecerDocente;
    }

    public String getAjustesRecomendados() {
        return ajustesRecomendados;
    }

    public void setAjustesRecomendados(String ajustesRecomendados) {
        this.ajustesRecomendados = ajustesRecomendados;
    }

    public LocalDate getDataAvaliacao() {
        return dataAvaliacao;
    }

    public void setDataAvaliacao(LocalDate dataAvaliacao) {
        this.dataAvaliacao = dataAvaliacao;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public Instant getAtualizadoEm() {
        return atualizadoEm;
    }
}
