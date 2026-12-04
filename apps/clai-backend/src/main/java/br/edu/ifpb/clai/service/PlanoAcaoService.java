package br.edu.ifpb.clai.service;

import br.edu.ifpb.clai.config.Auditar;
import br.edu.ifpb.clai.model.Acompanhamento;
import br.edu.ifpb.clai.model.Aluno;
import br.edu.ifpb.clai.model.PlanoDeAcao;
import br.edu.ifpb.clai.model.StatusPlanoAcao;
import br.edu.ifpb.clai.model.dto.PlanoAcaoRequest;
import br.edu.ifpb.clai.model.dto.PlanoAcaoResponse;
import br.edu.ifpb.clai.model.dto.PlanoAcaoUpdateRequest;
import br.edu.ifpb.clai.repository.AcompanhamentoRepository;
import br.edu.ifpb.clai.repository.PlanoAcaoRepository;
import br.edu.ifpb.clai.service.exception.ConflitoDeDadosException;
import br.edu.ifpb.clai.service.exception.RecursoNaoEncontradoException;
import br.edu.ifpb.clai.service.exception.RegraDeNegocioException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlanoAcaoService {

    private final PlanoAcaoRepository planoAcaoRepository;
    private final AcompanhamentoRepository acompanhamentoRepository;

    public PlanoAcaoService(
            PlanoAcaoRepository planoAcaoRepository,
            AcompanhamentoRepository acompanhamentoRepository) {
        this.planoAcaoRepository = planoAcaoRepository;
        this.acompanhamentoRepository = acompanhamentoRepository;
    }

    @Auditar(recurso = "PLANO_ACAO", acao = "CRIACAO")
    @Transactional
    public PlanoAcaoResponse criar(PlanoAcaoRequest request) {
        Acompanhamento acompanhamento = localizarAcompanhamento(request);
        Aluno aluno = acompanhamento.getAluno();

        if (!aluno.isAtivo()) {
            throw new RegraDeNegocioException("Não é possível criar Plano de Ação para estudante inativo.");
        }

        String semestre = request.semestreVigencia().trim();
        if (planoAcaoRepository.existsByAcompanhamentoIdAndSemestreVigencia(acompanhamento.getId(), semestre)) {
            throw new ConflitoDeDadosException(
                    "Já existe um Plano de Ação cadastrado para este estudante no semestre " + semestre + ".");
        }

        PlanoDeAcao plano = new PlanoDeAcao();
        plano.setAcompanhamento(acompanhamento);
        plano.setSemestreVigencia(semestre);
        plano.setDiretrizesObjetivos(request.diretrizesObjetivos().trim());
        plano.setAcoesPrevistas(request.acoesPrevistas());
        plano.setResponsaveisSetor(request.responsaveisSetor());
        plano.setStatus(request.status() != null ? request.status() : StatusPlanoAcao.RASCUNHO);

        return PlanoAcaoResponse.fromEntity(planoAcaoRepository.save(plano));
    }

    @Auditar(recurso = "PLANO_ACAO", acao = "LEITURA")
    @Transactional(readOnly = true)
    public PlanoAcaoResponse buscarPorMatriculaAluno(String matricula) {
        PlanoDeAcao plano = planoAcaoRepository
                .findFirstByAcompanhamentoAlunoMatriculaOrderByAtualizadoEmDesc(matricula)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Plano de Ação não encontrado para a matrícula informada."));
        return PlanoAcaoResponse.fromEntity(plano);
    }

    @Auditar(recurso = "PLANO_ACAO", acao = "ATUALIZACAO")
    @Transactional
    public PlanoAcaoResponse atualizar(Long id, PlanoAcaoUpdateRequest request) {
        PlanoDeAcao plano = planoAcaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Plano de Ação não encontrado."));

        String novoSemestre = request.semestreVigencia().trim();
        if (!plano.getSemestreVigencia().equalsIgnoreCase(novoSemestre)
                && planoAcaoRepository.existsByAcompanhamentoIdAndSemestreVigencia(
                        plano.getAcompanhamento().getId(), novoSemestre)) {
            throw new ConflitoDeDadosException(
                    "Já existe outro Plano de Ação para este estudante no semestre " + novoSemestre + ".");
        }

        plano.setSemestreVigencia(novoSemestre);
        plano.setDiretrizesObjetivos(request.diretrizesObjetivos().trim());
        plano.setAcoesPrevistas(request.acoesPrevistas());
        plano.setResponsaveisSetor(request.responsaveisSetor());
        if (request.status() != null) {
            plano.setStatus(request.status());
        }

        return PlanoAcaoResponse.fromEntity(planoAcaoRepository.save(plano));
    }

    private Acompanhamento localizarAcompanhamento(PlanoAcaoRequest request) {
        if (request.acompanhamentoId() != null) {
            return acompanhamentoRepository.findById(request.acompanhamentoId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException(
                            "Acompanhamento não encontrado para o identificador informado."));
        }
        if (request.matriculaAluno() != null && !request.matriculaAluno().isBlank()) {
            return acompanhamentoRepository.findByAlunoMatricula(request.matriculaAluno().trim())
                    .orElseThrow(() -> new RecursoNaoEncontradoException(
                            "Acompanhamento não encontrado para a matrícula informada. "
                                    + "Inicie o acompanhamento contínuo antes de emitir o Plano de Ação."));
        }
        throw new RegraDeNegocioException("Informe a matrícula do aluno ou o identificador do acompanhamento.");
    }
}
