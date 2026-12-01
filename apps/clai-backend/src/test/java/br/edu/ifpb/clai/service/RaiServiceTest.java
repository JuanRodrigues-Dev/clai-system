package br.edu.ifpb.clai.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.edu.ifpb.clai.model.Disciplina;
import br.edu.ifpb.clai.model.PeaDisciplina;
import br.edu.ifpb.clai.model.Rai;
import br.edu.ifpb.clai.model.dto.RaiRequest;
import br.edu.ifpb.clai.repository.PeaDisciplinaRepository;
import br.edu.ifpb.clai.repository.RaiRepository;
import br.edu.ifpb.clai.service.exception.ConflitoDeDadosException;
import br.edu.ifpb.clai.service.exception.RecursoNaoEncontradoException;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class RaiServiceTest {

    @Mock
    private RaiRepository raiRepository;

    @Mock
    private PeaDisciplinaRepository peaDisciplinaRepository;

    @InjectMocks
    private RaiService service;

    @Test
    void deveRegistrarRaiParaDisciplinaExistente() {
        when(peaDisciplinaRepository.findById(3L))
            .thenReturn(Optional.of(peaDisciplina()));

        when(raiRepository.save(any(Rai.class)))
            .thenAnswer(invocation -> {
                Rai rai = invocation.getArgument(0);
                ReflectionTestUtils.setField(rai, "id", 10L);
                ReflectionTestUtils.setField(rai, "criadoEm", Instant.now());
                return rai;
            });

        var response = service.registrar(request());

        assertEquals(10L, response.id());
        assertEquals(3L, response.peaDisciplinaId());
        assertEquals("Matemática", response.disciplinaNome());
        assertEquals("Professor", response.nomeProfessor());
        assertEquals("Frequência mensal", response.frequenciaAvaliada());

        verify(raiRepository).save(any(Rai.class));
    }

    @Test
    void deveRejeitarRegistroQuandoDisciplinaDoPeaNaoExistir() {
        when(peaDisciplinaRepository.findById(3L))
            .thenReturn(Optional.empty());

        assertThrows(
            RecursoNaoEncontradoException.class,
            () -> service.registrar(request())
        );

        verify(raiRepository, never()).save(any(Rai.class));
    }

    @Test
    void deveListarRaisDaDisciplina() {
        when(peaDisciplinaRepository.findById(3L))
            .thenReturn(Optional.of(peaDisciplina()));

        Rai rai = rai();
        when(raiRepository
            .findByPeaDisciplinaIdOrderByDataAvaliacaoDescCriadoEmDesc(3L))
            .thenReturn(List.of(rai));

        var response = service.listarPorPea(3L);

        assertEquals(1, response.size());
        assertEquals(10L, response.get(0).id());
        assertEquals("Matemática", response.get(0).disciplinaNome());

        verify(raiRepository)
            .findByPeaDisciplinaIdOrderByDataAvaliacaoDescCriadoEmDesc(3L);
    }

    @Test
    void deveRejeitarListagemQuandoDisciplinaDoPeaNaoExistir() {
        when(peaDisciplinaRepository.findById(3L))
            .thenReturn(Optional.empty());

        assertThrows(
            RecursoNaoEncontradoException.class,
            () -> service.listarPorPea(3L)
        );

        verify(raiRepository, never())
            .findByPeaDisciplinaIdOrderByDataAvaliacaoDescCriadoEmDesc(3L);
    }

    @Test
    void deveAtualizarRaiExistente() {
        Rai rai = rai();

        when(raiRepository.findById(10L))
            .thenReturn(Optional.of(rai));

        when(raiRepository.save(rai)).thenReturn(rai);

        var response = service.atualizar(10L, requestAtualizada());

        assertEquals("Frequência semanal", response.frequenciaAvaliada());
        assertEquals("Adaptações eficazes", response.eficaciaAdaptacoes());
        assertEquals("Manter acompanhamento", response.parecerDocente());
        assertEquals(LocalDate.of(2026, 11, 30), response.dataAvaliacao());

        verify(raiRepository).save(rai);
    }

    @Test
    void deveRejeitarAtualizacaoQuandoRaiNaoExistir() {
        when(raiRepository.findById(10L))
            .thenReturn(Optional.empty());

        assertThrows(
            RecursoNaoEncontradoException.class,
            () -> service.atualizar(10L, request())
        );

        verify(raiRepository, never()).save(any(Rai.class));
    }

    @Test
    void deveRejeitarAtualizacaoQuandoDisciplinaForDiferente() {
        Rai rai = rai();

        RaiRequest requestOutraDisciplina = new RaiRequest(
            99L,
            "Frequência mensal",
            "Adaptações eficazes",
            "Parecer pedagógico",
            null,
            LocalDate.of(2026, 11, 30)
        );

        when(raiRepository.findById(10L))
            .thenReturn(Optional.of(rai));

        assertThrows(
            ConflitoDeDadosException.class,
            () -> service.atualizar(10L, requestOutraDisciplina)
        );

        verify(raiRepository, never()).save(any(Rai.class));
    }

    private static RaiRequest request() {
        return new RaiRequest(
            3L,
            "Frequência mensal",
            "Adaptações eficazes",
            "Parecer pedagógico",
            "Manter apoio visual",
            LocalDate.of(2026, 11, 25)
        );
    }

    private static RaiRequest requestAtualizada() {
        return new RaiRequest(
            3L,
            "Frequência semanal",
            " Adaptações eficazes ",
            " Manter acompanhamento ",
            null,
            LocalDate.of(2026, 11, 30)
        );
    }

    private static Rai rai() {
        Rai rai = new Rai();
        ReflectionTestUtils.setField(rai, "id", 10L);
        ReflectionTestUtils.setField(rai, "criadoEm", Instant.now());

        rai.setPeaDisciplina(peaDisciplina());
        rai.setFrequenciaAvaliada("Frequência mensal");
        rai.setEficaciaAdaptacoes("Adaptações anteriores");
        rai.setParecerDocente("Parecer anterior");
        rai.setAjustesRecomendados("Manter apoio visual");
        rai.setDataAvaliacao(LocalDate.of(2026, 11, 25));

        return rai;
    }

    private static PeaDisciplina peaDisciplina() {
        PeaDisciplina pea = new PeaDisciplina();
        ReflectionTestUtils.setField(pea, "id", 3L);

        Disciplina disciplina = new Disciplina();
        ReflectionTestUtils.setField(disciplina, "id", 2L);
        disciplina.setNome("Matemática");

        pea.setDisciplina(disciplina);
        pea.setNomeProfessor("Professor");

        return pea;
    }
}
