package br.edu.ifpb.clai.service;

import br.edu.ifpb.clai.config.Auditar;
import br.edu.ifpb.clai.model.Rai;
import br.edu.ifpb.clai.model.PeaDisciplina;
import br.edu.ifpb.clai.model.dto.RaiRequest;
import br.edu.ifpb.clai.model.dto.RaiResponse;
import br.edu.ifpb.clai.repository.PeaDisciplinaRepository;
import br.edu.ifpb.clai.repository.RaiRepository;
import br.edu.ifpb.clai.service.exception.ConflitoDeDadosException;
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
        PeaDisciplinaRepository peaDisciplinaRepository
    ) {
        this.raiRepository = raiRepository;
        this.peaDisciplinaRepository = peaDisciplinaRepository;
    }

    @Auditar(recurso = "RAI", acao = "CRIACAO")
    @Transactional
    public RaiResponse registrar(RaiRequest request) {
        PeaDisciplina peaDisciplina = buscarPeaDisciplina(request.peaDisciplinaId());

        Rai rai = new Rai();
        rai.setPeaDisciplina(peaDisciplina);

        aplicarDados(rai, request);

        return RaiResponse.fromEntity(raiRepository.save(rai));
    }

    @Auditar(recurso = "RAI", acao = "LEITURA")
    @Transactional(readOnly = true)
    public List<RaiResponse> listarPorPea(Long peaDisciplinaId) {
        buscarPeaDisciplina(peaDisciplinaId);

        return raiRepository
            .findByPeaDisciplinaIdOrderByDataAvaliacaoDescCriadoEmDesc(peaDisciplinaId)
            .stream()
            .map(RaiResponse::fromEntity)
            .toList();
    }

    @Auditar(recurso = "RAI", acao = "ATUALIZACAO")
    @Transactional
    public RaiResponse atualizar(Long id, RaiRequest request) {
        Rai rai = raiRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException(
                "RAI não encontrado com o identificador: " + id
            ));

        Long peaDisciplinaAtual = rai.getPeaDisciplina().getId();

        if (!peaDisciplinaAtual.equals(request.peaDisciplinaId())) {
            throw new ConflitoDeDadosException(
                "Não é permitido alterar a disciplina do PEA vinculada ao RAI."
            );
        }

        aplicarDados(rai, request);

        return RaiResponse.fromEntity(raiRepository.save(rai));
    }

    private PeaDisciplina buscarPeaDisciplina(Long id) {
        return peaDisciplinaRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException(
                "Disciplina do PEA não encontrada com o identificador: " + id
            ));
    }

    private void aplicarDados(Rai rai, RaiRequest request) {
        rai.setFrequenciaAvaliada(request.frequenciaAvaliada());
        rai.setEficaciaAdaptacoes(request.eficaciaAdaptacoes().trim());
        rai.setParecerDocente(request.parecerDocente().trim());
        rai.setAjustesRecomendados(request.ajustesRecomendados());
        rai.setDataAvaliacao(request.dataAvaliacao());
    }
}
