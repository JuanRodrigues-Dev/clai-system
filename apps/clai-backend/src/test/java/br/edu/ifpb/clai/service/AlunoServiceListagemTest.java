package br.edu.ifpb.clai.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.edu.ifpb.clai.model.Aluno;
import br.edu.ifpb.clai.model.dto.AlunoResponse;
import br.edu.ifpb.clai.repository.AlunoRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

@ExtendWith(MockitoExtension.class)
class AlunoServiceListagemTest {

    @Mock
    private AlunoRepository alunoRepository;

    @InjectMocks
    private AlunoService alunoService;

    @Test
    void deveListarAlunosAtivosComConversaoCompletaParaResponse() {
        Pageable pageable = PageRequest.of(0, 10);
        Aluno aluno = aluno();
        when(alunoRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(aluno), pageable, 1));

        Page<AlunoResponse> pagina = alunoService.listarAtivos(null, null, pageable);

        AlunoResponse respostaEsperada = new AlunoResponse(
                aluno.getId(), aluno.getMatricula(), aluno.getNome(), aluno.getCurso(),
                aluno.getOrigemIdentificacao(), aluno.getDtCriacao(), aluno.isAtivo());
        assertEquals(respostaEsperada, pagina.getContent().getFirst());

        @SuppressWarnings({"unchecked", "rawtypes"})
        ArgumentCaptor<Specification<Aluno>> specificationCaptor =
                (ArgumentCaptor) ArgumentCaptor.forClass(Specification.class);
        verify(alunoRepository).findAll(specificationCaptor.capture(), eq(pageable));

        Root<Aluno> root = mock(Root.class);
        Path<Boolean> ativo = mock(Path.class);
        CriteriaBuilder criteriaBuilder = mock(CriteriaBuilder.class);
        Predicate predicadoAtivo = mock(Predicate.class);
        when(root.<Boolean>get("ativo")).thenReturn(ativo);
        when(criteriaBuilder.isTrue(ativo)).thenReturn(predicadoAtivo);

        specificationCaptor.getValue().toPredicate(root, mock(CriteriaQuery.class), criteriaBuilder);

        verify(root).get("ativo");
        verify(criteriaBuilder).isTrue(ativo);
        verify(criteriaBuilder).and(new Predicate[]{predicadoAtivo});
    }

    private static Aluno aluno() {
        Aluno aluno = new Aluno();
        aluno.setId(UUID.fromString("d290f1ee-6c54-4b01-90e6-d701748f0851"));
        aluno.setMatricula("2024001");
        aluno.setNome("Ana Lima");
        aluno.setCurso("TSI");
        aluno.setOrigemIdentificacao("Cadastro de teste");
        aluno.setDtCriacao(Instant.parse("2026-01-01T00:00:00Z"));
        aluno.setAtivo(true);
        return aluno;
    }
}
