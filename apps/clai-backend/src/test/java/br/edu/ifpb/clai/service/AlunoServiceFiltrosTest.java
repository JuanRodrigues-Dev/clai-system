package br.edu.ifpb.clai.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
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
class AlunoServiceFiltrosTest {

    @Mock
    private AlunoRepository alunoRepository;

    @InjectMocks
    private AlunoService alunoService;

    @Test
    void deveFiltrarCursoComIgualdadeSemDiferenciarCaixa() {
        CriteriaContext criteria = criteriaContext();
        Specification<Aluno> specification = capturarSpecification(null, "  TSI  ");
        when(criteria.root().<String>get("curso")).thenReturn(criteria.curso());
        when(criteria.criteriaBuilder().lower(criteria.curso())).thenReturn(criteria.cursoLower());
        when(criteria.criteriaBuilder().equal(criteria.cursoLower(), (Object) "tsi"))
                .thenReturn(criteria.cursoPredicate());

        avaliar(specification, criteria);

        verify(criteria.root()).get("curso");
        verify(criteria.criteriaBuilder()).lower(criteria.curso());
        verify(criteria.criteriaBuilder()).equal(criteria.cursoLower(), (Object) "tsi");
        verify(criteria.criteriaBuilder()).and(new Predicate[]{
                criteria.ativoPredicate(), criteria.cursoPredicate()});
        verificarFiltroAtivo(criteria);
    }

    @Test
    void deveCombinarBuscaECursoNaSpecification() {
        CriteriaContext criteria = criteriaContext();
        Specification<Aluno> specification = capturarSpecification("Lia", "TSI");
        stubsDeBusca(criteria, "%lia%");
        when(criteria.root().<String>get("curso")).thenReturn(criteria.curso());
        when(criteria.criteriaBuilder().lower(criteria.curso())).thenReturn(criteria.cursoLower());
        when(criteria.criteriaBuilder().equal(criteria.cursoLower(), (Object) "tsi"))
                .thenReturn(criteria.cursoPredicate());

        avaliar(specification, criteria);

        verify(criteria.criteriaBuilder()).and(new Predicate[]{
                criteria.ativoPredicate(), criteria.buscaPredicate(), criteria.cursoPredicate()});
        verify(criteria.criteriaBuilder()).equal(criteria.cursoLower(), (Object) "tsi");
        verificarBusca(criteria, "%lia%");
        verificarFiltroAtivo(criteria);
    }

    @Test
    void deveIgnorarBuscaECursoEmBrancoMantendoFiltroDeAtivos() {
        CriteriaContext criteria = criteriaContext();
        Specification<Aluno> specification = capturarSpecification("  ", "\t");

        avaliar(specification, criteria);

        verify(criteria.root()).get("ativo");
        verify(criteria.root(), never()).get("nome");
        verify(criteria.root(), never()).get("matricula");
        verify(criteria.root(), never()).get("curso");
        verify(criteria.criteriaBuilder()).and(new Predicate[]{criteria.ativoPredicate()});
        verificarFiltroAtivo(criteria);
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

    private void stubsDeBusca(CriteriaContext criteria, String termo) {
        when(criteria.root().<String>get("nome")).thenReturn(criteria.nome());
        when(criteria.root().<String>get("matricula")).thenReturn(criteria.matricula());
        when(criteria.criteriaBuilder().lower(criteria.nome())).thenReturn(criteria.nomeLower());
        when(criteria.criteriaBuilder().lower(criteria.matricula())).thenReturn(criteria.matriculaLower());
        when(criteria.criteriaBuilder().like(criteria.nomeLower(), termo)).thenReturn(criteria.nomePredicate());
        when(criteria.criteriaBuilder().like(criteria.matriculaLower(), termo))
                .thenReturn(criteria.matriculaPredicate());
        when(criteria.criteriaBuilder().or(criteria.nomePredicate(), criteria.matriculaPredicate()))
                .thenReturn(criteria.buscaPredicate());
    }

    private void avaliar(Specification<Aluno> specification, CriteriaContext criteria) {
        specification.toPredicate(criteria.root(), mock(CriteriaQuery.class), criteria.criteriaBuilder());
    }

    private void verificarBusca(CriteriaContext criteria, String termo) {
        verify(criteria.criteriaBuilder()).like(criteria.nomeLower(), termo);
        verify(criteria.criteriaBuilder()).like(criteria.matriculaLower(), termo);
        verify(criteria.criteriaBuilder()).or(criteria.nomePredicate(), criteria.matriculaPredicate());
    }

    private void verificarFiltroAtivo(CriteriaContext criteria) {
        verify(criteria.root()).get("ativo");
        verify(criteria.criteriaBuilder()).isTrue(criteria.ativo());
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private CriteriaContext criteriaContext() {
        Root<Aluno> root = mock(Root.class);
        Path<String> nome = mock(Path.class);
        Path<String> matricula = mock(Path.class);
        Path<String> curso = mock(Path.class);
        Path<Boolean> ativo = mock(Path.class);
        CriteriaBuilder criteriaBuilder = mock(CriteriaBuilder.class);
        when(root.<Boolean>get("ativo")).thenReturn(ativo);
        Predicate ativoPredicate = mock(Predicate.class);
        when(criteriaBuilder.isTrue(ativo)).thenReturn(ativoPredicate);

        return new CriteriaContext(root, criteriaBuilder, nome, matricula, curso, ativo,
                mock(Expression.class), mock(Expression.class), mock(Expression.class),
                ativoPredicate, mock(Predicate.class), mock(Predicate.class),
                mock(Predicate.class), mock(Predicate.class));
    }

    private record CriteriaContext(
            Root<Aluno> root,
            CriteriaBuilder criteriaBuilder,
            Path<String> nome,
            Path<String> matricula,
            Path<String> curso,
            Path<Boolean> ativo,
            Expression<String> nomeLower,
            Expression<String> matriculaLower,
            Expression<String> cursoLower,
            Predicate ativoPredicate,
            Predicate nomePredicate,
            Predicate matriculaPredicate,
            Predicate buscaPredicate,
            Predicate cursoPredicate) {
    }
}
