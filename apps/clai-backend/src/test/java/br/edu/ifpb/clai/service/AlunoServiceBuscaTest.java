package br.edu.ifpb.clai.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.edu.ifpb.clai.model.Aluno;
import br.edu.ifpb.clai.repository.AlunoRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

@ExtendWith(MockitoExtension.class)
class AlunoServiceBuscaTest {

    @Mock
    private AlunoRepository alunoRepository;

    @InjectMocks
    private AlunoService alunoService;

    @Test
    void devePesquisarParcialmentePorNomeSemDiferenciarCaixa() {
        CriteriaContext criteria = criteriaContext();
        Specification<Aluno> specification = capturarSpecification("  AnA  ", null);
        when(criteria.root().<String>get("nome")).thenReturn(criteria.nome());
        when(criteria.root().<String>get("matricula")).thenReturn(criteria.matricula());
        prepararOr(criteria);
        when(criteria.criteriaBuilder().lower(criteria.nome())).thenReturn(criteria.nomeLower());
        when(criteria.criteriaBuilder().lower(criteria.matricula())).thenReturn(criteria.matriculaLower());
        when(criteria.criteriaBuilder().like(criteria.nomeLower(), "%ana%"))
                .thenReturn(criteria.nomePredicate());
        when(criteria.criteriaBuilder().like(criteria.matriculaLower(), "%ana%"))
                .thenReturn(criteria.matriculaPredicate());

        avaliar(specification, criteria);

        verify(criteria.criteriaBuilder()).lower(criteria.nome());
        verify(criteria.criteriaBuilder()).lower(criteria.matricula());
        verify(criteria.criteriaBuilder()).like(criteria.nomeLower(), "%ana%");
        verify(criteria.criteriaBuilder()).like(criteria.matriculaLower(), "%ana%");
        verificarOrEComposicao(criteria);
    }

    @Test
    void devePesquisarParcialmentePorMatriculaSemDiferenciarCaixa() {
        CriteriaContext criteria = criteriaContext();
        Specification<Aluno> specification = capturarSpecification("  ABC  ", null);
        when(criteria.root().<String>get("nome")).thenReturn(criteria.nome());
        when(criteria.root().<String>get("matricula")).thenReturn(criteria.matricula());
        prepararOr(criteria);
        when(criteria.criteriaBuilder().lower(criteria.nome())).thenReturn(criteria.nomeLower());
        when(criteria.criteriaBuilder().lower(criteria.matricula())).thenReturn(criteria.matriculaLower());
        when(criteria.criteriaBuilder().like(criteria.nomeLower(), "%abc%"))
                .thenReturn(criteria.nomePredicate());
        when(criteria.criteriaBuilder().like(criteria.matriculaLower(), "%abc%"))
                .thenReturn(criteria.matriculaPredicate());

        avaliar(specification, criteria);

        verify(criteria.criteriaBuilder()).lower(criteria.nome());
        verify(criteria.criteriaBuilder()).lower(criteria.matricula());
        verify(criteria.criteriaBuilder()).like(criteria.nomeLower(), "%abc%");
        verify(criteria.criteriaBuilder()).like(criteria.matriculaLower(), "%abc%");
        verificarOrEComposicao(criteria);
    }

    @Test
    void deveCombinarPredicadosDeNomeEMatriculaComOr() {
        CriteriaContext criteria = criteriaContext();
        Specification<Aluno> specification = capturarSpecification("Lia", null);
        when(criteria.root().<String>get("nome")).thenReturn(criteria.nome());
        when(criteria.root().<String>get("matricula")).thenReturn(criteria.matricula());
        prepararOr(criteria);
        when(criteria.criteriaBuilder().lower(criteria.nome())).thenReturn(criteria.nomeLower());
        when(criteria.criteriaBuilder().lower(criteria.matricula())).thenReturn(criteria.matriculaLower());
        when(criteria.criteriaBuilder().like(criteria.nomeLower(), "%lia%"))
                .thenReturn(criteria.nomePredicate());
        when(criteria.criteriaBuilder().like(criteria.matriculaLower(), "%lia%"))
                .thenReturn(criteria.matriculaPredicate());

        avaliar(specification, criteria);

        verify(criteria.root()).get("nome");
        verify(criteria.root()).get("matricula");
        verify(criteria.criteriaBuilder()).like(criteria.nomeLower(), "%lia%");
        verify(criteria.criteriaBuilder()).like(criteria.matriculaLower(), "%lia%");
        verificarOrEComposicao(criteria);
    }

    private Specification<Aluno> capturarSpecification(String busca, String curso) {
        Pageable pageable = PageRequest.of(0, 10);
        when(alunoRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(Page.empty());
        alunoService.listarAtivos(busca, curso, pageable);

        @SuppressWarnings({"unchecked", "rawtypes"})
        ArgumentCaptor<Specification<Aluno>> specificationCaptor =
                (ArgumentCaptor) ArgumentCaptor.forClass(Specification.class);
        verify(alunoRepository).findAll(specificationCaptor.capture(), eq(pageable));
        return specificationCaptor.getValue();
    }

    private void avaliar(Specification<Aluno> specification, CriteriaContext criteria) {
        specification.toPredicate(criteria.root(), mock(CriteriaQuery.class), criteria.criteriaBuilder());
    }

    private void prepararOr(CriteriaContext criteria) {
        when(criteria.criteriaBuilder().or(criteria.nomePredicate(), criteria.matriculaPredicate()))
                .thenReturn(criteria.buscaPredicate());
    }

    private void verificarOrEComposicao(CriteriaContext criteria) {
        verify(criteria.criteriaBuilder()).or(criteria.nomePredicate(), criteria.matriculaPredicate());
        verify(criteria.criteriaBuilder()).and(new Predicate[]{
                criteria.ativoPredicate(), criteria.buscaPredicate()});
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private CriteriaContext criteriaContext() {
        Root<Aluno> root = mock(Root.class);
        Path<String> nome = mock(Path.class);
        Path<String> matricula = mock(Path.class);
        Path<Boolean> ativo = mock(Path.class);
        CriteriaBuilder criteriaBuilder = mock(CriteriaBuilder.class);
        when(root.<Boolean>get("ativo")).thenReturn(ativo);
        Predicate ativoPredicate = mock(Predicate.class);
        when(criteriaBuilder.isTrue(ativo)).thenReturn(ativoPredicate);

        return new CriteriaContext(root, criteriaBuilder, nome, matricula, ativo,
                mock(Expression.class), mock(Expression.class), ativoPredicate,
                mock(Predicate.class), mock(Predicate.class), mock(Predicate.class));
    }

    private record CriteriaContext(
            Root<Aluno> root,
            CriteriaBuilder criteriaBuilder,
            Path<String> nome,
            Path<String> matricula,
            Path<Boolean> ativo,
            Expression<String> nomeLower,
            Expression<String> matriculaLower,
            Predicate ativoPredicate,
            Predicate nomePredicate,
            Predicate matriculaPredicate,
            Predicate buscaPredicate) {
    }
}
