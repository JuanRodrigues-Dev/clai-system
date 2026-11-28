package br.edu.ifpb.clai.service;

import br.edu.ifpb.clai.config.Auditar;
import br.edu.ifpb.clai.model.Disciplina;
import br.edu.ifpb.clai.model.PeaDisciplina;
import br.edu.ifpb.clai.model.Pei;
import br.edu.ifpb.clai.model.dto.PeaRequest;
import br.edu.ifpb.clai.model.dto.PeaResponse;
import br.edu.ifpb.clai.model.dto.PeaUpdateRequest;
import br.edu.ifpb.clai.repository.DisciplinaRepository;
import br.edu.ifpb.clai.repository.PeaDisciplinaRepository;
import br.edu.ifpb.clai.repository.PeiRepository;
import br.edu.ifpb.clai.service.exception.ConflitoDeDadosException;
import br.edu.ifpb.clai.service.exception.RecursoNaoEncontradoException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PeaDisciplinaService {

    private final PeaDisciplinaRepository peaRepository;
    private final PeiRepository peiRepository;
    private final DisciplinaRepository disciplinaRepository;

    public PeaDisciplinaService(
            PeaDisciplinaRepository peaRepository,
            PeiRepository peiRepository,
            DisciplinaRepository disciplinaRepository) {
        this.peaRepository = peaRepository;
        this.peiRepository = peiRepository;
        this.disciplinaRepository = disciplinaRepository;
    }

    @Auditar(recurso = "PEA_DISCIPLINA", acao = "CRIACAO")
    @Transactional
    public PeaResponse adicionar(Long peiId, PeaRequest request) {
        Pei pei = buscarPei(peiId);
        Disciplina disciplina = disciplinaRepository.findByIdAndAtivoTrue(request.disciplinaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Disciplina não encontrada ou inativa."));

        if (peaRepository.existsByPeiIdAndDisciplinaId(peiId, disciplina.getId())) {
            throw new ConflitoDeDadosException(
                    "Já existe uma adaptação cadastrada para esta disciplina neste PEI.");
        }

        PeaDisciplina pea = new PeaDisciplina();
        pea.setPei(pei);
        pea.setDisciplina(disciplina);
        pea.setNomeProfessor(request.nomeProfessor());
        pea.setAdaptacoesMetodologicas(request.adaptacoesMetodologicas());
        pea.setCriteriosAvaliacao(request.criteriosAvaliacao());
        pea.setObservacoes(request.observacoes());
        return toResponse(peaRepository.save(pea));
    }

    @Auditar(recurso = "PEA_DISCIPLINA", acao = "LEITURA")
    @Transactional(readOnly = true)
    public List<PeaResponse> listarPorPei(Long peiId) {
        buscarPei(peiId);
        return peaRepository.findByPeiId(peiId).stream().map(this::toResponse).toList();
    }

    @Auditar(recurso = "PEA_DISCIPLINA", acao = "ATUALIZACAO")
    @Transactional
    public PeaResponse atualizar(Long peiId, Long peaId, PeaUpdateRequest request) {
        buscarPei(peiId);
        PeaDisciplina pea = peaRepository.findByIdAndPeiId(peaId, peiId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Adaptação da disciplina não encontrada para este PEI."));

        pea.setAdaptacoesMetodologicas(request.adaptacoesMetodologicas());
        pea.setCriteriosAvaliacao(request.criteriosAvaliacao());
        return toResponse(peaRepository.save(pea));
    }

    private Pei buscarPei(Long id) {
        return peiRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("PEI não encontrado."));
    }

    private PeaResponse toResponse(PeaDisciplina pea) {
        return new PeaResponse(
                pea.getId(),
                pea.getPei().getId(),
                pea.getDisciplina().getId(),
                pea.getNomeProfessor(),
                pea.getAdaptacoesMetodologicas(),
                pea.getCriteriosAvaliacao(),
                pea.getObservacoes(),
                pea.getCriadoEm(),
                pea.getAtualizadoEm());
    }
}
