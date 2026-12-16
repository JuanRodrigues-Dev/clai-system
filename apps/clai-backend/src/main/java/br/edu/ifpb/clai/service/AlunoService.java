package br.edu.ifpb.clai.service;

import br.edu.ifpb.clai.config.Auditar;
import br.edu.ifpb.clai.model.Aluno;
import br.edu.ifpb.clai.model.dto.AlunoRequest;
import br.edu.ifpb.clai.model.dto.AlunoResponse;
import br.edu.ifpb.clai.model.dto.AlunoUpdateRequest;
import br.edu.ifpb.clai.model.dto.AlunoUpdateStatusRequest;
import br.edu.ifpb.clai.repository.AlunoRepository;
import br.edu.ifpb.clai.service.exception.ConflitoDeDadosException;
import br.edu.ifpb.clai.service.exception.RecursoNaoEncontradoException;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AlunoService {

    private final AlunoRepository alunoRepository;
    private final ConfirmacaoSenhaService confirmacaoSenhaService;

    public AlunoService(
            AlunoRepository alunoRepository,
            ConfirmacaoSenhaService confirmacaoSenhaService) {
        this.alunoRepository = alunoRepository;
        this.confirmacaoSenhaService = confirmacaoSenhaService;
    }

    @Auditar(recurso = "ESTUDANTE", acao = "CRIACAO")
    @Transactional
    public AlunoResponse criar(AlunoRequest request) {
        if (alunoRepository.existsByMatricula(request.matricula())) {
            throw new ConflitoDeDadosException("Já existe um aluno cadastrado com esta matrícula.");
        }

        Aluno aluno = new Aluno();
        aluno.setMatricula(request.matricula());
        aluno.setNome(request.nome());
        aluno.setCurso(request.curso());
        aluno.setOrigemIdentificacao(request.origemIdentificacao());

        Aluno salvo = alunoRepository.save(aluno);
        return AlunoResponse.fromEntity(salvo);
    }

    @Transactional(readOnly = true)
    public Page<AlunoResponse> listarAtivos(Pageable pageable) {
        return listarAtivos(null, null, pageable);
    }

    @Transactional(readOnly = true)
    public Page<AlunoResponse> listarAtivos(String busca, String curso, Pageable pageable) {
        Specification<Aluno> specification = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.isTrue(root.get("ativo")));

            if (busca != null && !busca.isBlank()) {
                String termo = busca.trim().toLowerCase(Locale.ROOT);
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("nome")), "%" + termo + "%"),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("matricula")), "%" + termo + "%")));
            }

            if (curso != null && !curso.isBlank()) {
                predicates.add(criteriaBuilder.equal(
                        criteriaBuilder.lower(root.get("curso")),
                        curso.trim().toLowerCase(Locale.ROOT)));
            }

            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };

        return alunoRepository.findAll(specification, pageable).map(AlunoResponse::fromEntity);
    }

    @Auditar(recurso = "ESTUDANTE", acao = "LEITURA")
    @Transactional(readOnly = true)
    public AlunoResponse buscarPorMatricula(String matricula) {
        Aluno aluno = alunoRepository.findByMatriculaAndAtivoTrue(matricula)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aluno não encontrado ou inativo."));
        return AlunoResponse.fromEntity(aluno);
    }

    @Auditar(recurso = "ESTUDANTE", acao = "ATUALIZACAO")
    @Transactional
    public AlunoResponse atualizar(String matricula, AlunoUpdateRequest request) {
        Aluno aluno = alunoRepository.findByMatriculaAndAtivoTrue(matricula)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aluno não encontrado ou inativo."));

        aluno.setNome(request.nome());
        aluno.setCurso(request.curso());
        aluno.setOrigemIdentificacao(request.origemIdentificacao());

        Aluno salvo = alunoRepository.save(aluno);
        return AlunoResponse.fromEntity(salvo);
    }

    @Auditar(recurso = "ESTUDANTE", acao = "ATUALIZACAO")
    @Transactional
    public void atualizarStatus(String matricula, AlunoUpdateStatusRequest request) {
        if (!request.ativo()) {
            confirmacaoSenhaService.validarSenhaUsuarioAutenticado(request.senha());
        }

        Aluno aluno = alunoRepository.findByMatricula(matricula)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aluno não encontrado."));

        aluno.setAtivo(request.ativo());
        alunoRepository.save(aluno);
    }
}
