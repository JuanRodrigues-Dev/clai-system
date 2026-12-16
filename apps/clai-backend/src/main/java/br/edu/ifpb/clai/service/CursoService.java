
package br.edu.ifpb.clai.service;

import br.edu.ifpb.clai.config.Auditar;
import br.edu.ifpb.clai.model.Curso;
import br.edu.ifpb.clai.model.dto.CursoRequest;
import br.edu.ifpb.clai.model.dto.CursoResponse;
import br.edu.ifpb.clai.model.dto.CursoUpdateStatusRequest;
import br.edu.ifpb.clai.repository.CursoRepository;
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
public class CursoService {

    private final CursoRepository cursoRepository;
    private final ConfirmacaoSenhaService confirmacaoSenhaService;

    public CursoService(
            CursoRepository cursoRepository,
            ConfirmacaoSenhaService confirmacaoSenhaService) {
        this.cursoRepository = cursoRepository;
        this.confirmacaoSenhaService = confirmacaoSenhaService;
    }

    @Auditar(recurso = "CURSO", acao = "CRIACAO")
    @Transactional
    public CursoResponse criar(CursoRequest request) {
        if (cursoRepository.existsByNomeIgnoreCase(request.nome())) {
            throw new ConflitoDeDadosException(
                "Já existe um curso cadastrado com este nome."
            );
        }

        Curso curso = new Curso();
        curso.setNome(request.nome());
        curso.setNivel(request.nivel());

        Curso salvo = cursoRepository.save(curso);
        return CursoResponse.fromEntity(salvo);
    }

    @Transactional(readOnly = true)
    public List<CursoResponse> listarAtivos() {
        return cursoRepository.findByAtivoTrue()
            .stream()
            .map(CursoResponse::fromEntity)
            .toList();
    }

    @Transactional(readOnly = true)
    public Page<CursoResponse> listar(String busca, Boolean ativo, Pageable pageable) {
        Specification<Curso> specification = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (ativo != null) {
                predicates.add(criteriaBuilder.equal(root.get("ativo"), ativo));
            }
            if (busca != null && !busca.isBlank()) {
                String termo = busca.trim().toLowerCase(Locale.ROOT);
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("nome")), "%" + termo + "%"),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("nivel")), "%" + termo + "%")));
            }
            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
        return cursoRepository.findAll(specification, pageable).map(CursoResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public CursoResponse buscarPorId(Long id) {
        Curso curso = cursoRepository.findByIdAndAtivoTrue(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException(
                "Curso não encontrado ou inativo."
            ));

        return CursoResponse.fromEntity(curso);
    }

    @Auditar(recurso = "CURSO", acao = "ATUALIZACAO")
    @Transactional
    public CursoResponse atualizar(Long id, CursoRequest request) {
        Curso curso = cursoRepository.findByIdAndAtivoTrue(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException(
                "Curso não encontrado ou inativo."
            ));

        if (cursoRepository.existsByNomeIgnoreCaseAndIdNot(
                request.nome(), id)) {
            throw new ConflitoDeDadosException(
                "Já existe outro curso cadastrado com este nome."
            );
        }

        curso.setNome(request.nome());
        curso.setNivel(request.nivel());

        Curso atualizado = cursoRepository.save(curso);
        return CursoResponse.fromEntity(atualizado);
    }

    @Auditar(recurso = "CURSO", acao = "ATUALIZACAO")
    @Transactional
    public void atualizarStatus(Long id, CursoUpdateStatusRequest request) {
        if (!request.ativo()) {
            confirmacaoSenhaService.validarSenhaUsuarioAutenticado(request.senha());
        }

        Curso curso = cursoRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException(
                "Curso não encontrado."
            ));

        curso.setAtivo(request.ativo());
        cursoRepository.save(curso);
    }
}
