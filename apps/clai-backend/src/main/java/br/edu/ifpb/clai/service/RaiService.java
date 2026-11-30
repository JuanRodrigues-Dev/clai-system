package br.edu.ifpb.clai.service;

import br.edu.ifpb.clai.model.PeaDisciplina;
import br.edu.ifpb.clai.model.Rai;
import br.edu.ifpb.clai.model.dto.RaiRequest;
import br.edu.ifpb.clai.model.dto.RaiResponse;
import br.edu.ifpb.clai.repository.PeaDisciplinaRepository;
import br.edu.ifpb.clai.repository.RaiRepository;
import br.edu.ifpb.clai.service.exception.RecursoNaoEncontradoException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RaiService {

    private final RaiRepository raiRepository;
    private final PeaDisciplinaRepository peaDisciplinaRepository;

    public RaiService(
            RaiRepository raiRepository,
            PeaDisciplinaRepository peaDisciplinaRepository) {
        this.raiRepository = raiRepository;
        this.peaDisciplinaRepository = peaDisciplinaRepository;
    }

    @Transactional
    public RaiResponse registrar(RaiRequest request) {
        PeaDisciplina pea = peaDisciplinaRepository.findById(request.peaDisciplinaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Plano de Ensino Adaptado (PEA) não encontrado para a disciplina informada."));

        Rai rai = new Rai();
        rai.setPeaDisciplina(pea);
        aplicarDados(rai, request);

        return RaiResponse.fromEntity(raiRepository.save(rai));
    }

    @Transactional(readOnly = true)
    public List<RaiResponse> listarPorPea(Long peaId) {
        if (!peaDisciplinaRepository.existsById(peaId)) {
            throw new RecursoNaoEncontradoException(
                    "Plano de Ensino Adaptado (PEA) não encontrado.");
        }
        return raiRepository.findByPeaDisciplinaIdOrderByDataAvaliacaoDescCriadoEmDesc(peaId)
                .stream()
                .map(RaiResponse::fromEntity)
                .toList();
    }

    @Transactional
    public RaiResponse atualizar(Long id, RaiRequest request) {
        Rai rai = raiRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Relatório de Acompanhamento Individualizado (RAI) não encontrado."));
        aplicarDados(rai, request);
        return RaiResponse.fromEntity(raiRepository.save(rai));
    }

    private void aplicarDados(Rai rai, RaiRequest request) {
        rai.setFrequenciaAvaliada(request.frequenciaAvaliada());
        rai.setEficaciaAdaptacoes(request.eficaciaAdaptacoes().trim());
        rai.setParecerDocente(request.parecerDocente().trim());
        rai.setAjustesRecomendados(request.ajustesRecomendados());
        rai.setDataAvaliacao(request.dataAvaliacao());
    }
}
