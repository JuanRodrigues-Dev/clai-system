package br.edu.ifpb.clai.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.edu.ifpb.clai.model.Aluno;
import br.edu.ifpb.clai.model.dto.AlunoResponse;
import br.edu.ifpb.clai.repository.AlunoRepository;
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
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

@ExtendWith(MockitoExtension.class)
class AlunoServicePaginacaoTest {

    @Mock
    private AlunoRepository alunoRepository;

    @InjectMocks
    private AlunoService alunoService;

    @Test
    void devePreservarPaginaTamanhoOrdenacaoEPageableEnviadoAoRepositorio() {
        Pageable pageable = PageRequest.of(2, 5, Sort.by(Sort.Direction.DESC, "matricula"));
        Aluno aluno = new Aluno();
        aluno.setId(UUID.randomUUID());
        aluno.setMatricula("2024001");
        aluno.setNome("Ana Lima");
        aluno.setCurso("TSI");
        aluno.setOrigemIdentificacao("Cadastro de teste");
        aluno.setAtivo(true);
        when(alunoRepository.findAll(any(Specification.class), org.mockito.ArgumentMatchers.eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(aluno), pageable, 16));

        Page<AlunoResponse> pagina = alunoService.listarAtivos(null, null, pageable);

        assertEquals(2, pagina.getNumber());
        assertEquals(5, pagina.getSize());
        assertEquals(Sort.by(Sort.Direction.DESC, "matricula"), pagina.getSort());

        ArgumentCaptor<Specification<Aluno>> specificationCaptor = captorSpecification();
        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(alunoRepository).findAll(specificationCaptor.capture(), pageableCaptor.capture());
        assertEquals(pageable, pageableCaptor.getValue());
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static ArgumentCaptor<Specification<Aluno>> captorSpecification() {
        return (ArgumentCaptor) ArgumentCaptor.forClass(Specification.class);
    }
}
