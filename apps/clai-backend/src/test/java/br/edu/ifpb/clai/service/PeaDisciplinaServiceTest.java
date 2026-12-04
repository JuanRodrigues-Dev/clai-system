package br.edu.ifpb.clai.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.edu.ifpb.clai.model.Disciplina;
import br.edu.ifpb.clai.model.PeaDisciplina;
import br.edu.ifpb.clai.model.Pei;
import br.edu.ifpb.clai.model.dto.PeaRequest;
import br.edu.ifpb.clai.model.dto.PeaUpdateRequest;
import br.edu.ifpb.clai.repository.DisciplinaRepository;
import br.edu.ifpb.clai.repository.PeaDisciplinaRepository;
import br.edu.ifpb.clai.repository.PeiRepository;
import br.edu.ifpb.clai.service.exception.ConflitoDeDadosException;
import br.edu.ifpb.clai.service.exception.RecursoNaoEncontradoException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class PeaDisciplinaServiceTest {

    @Mock private PeaDisciplinaRepository peaRepository;
    @Mock private PeiRepository peiRepository;
    @Mock private DisciplinaRepository disciplinaRepository;
    @InjectMocks private PeaDisciplinaService service;

    @Test
    void deveAdicionarPeaParaDisciplinaAtiva() {
        when(peiRepository.findById(1L)).thenReturn(Optional.of(pei()));
        when(disciplinaRepository.findByIdAndAtivoTrue(2L)).thenReturn(Optional.of(disciplina()));
        when(peaRepository.existsByPeiIdAndDisciplinaId(1L, 2L)).thenReturn(false);
        when(peaRepository.save(any(PeaDisciplina.class)))
                .thenAnswer(invocation -> peaSalvo(invocation.getArgument(0)));

        var response = service.adicionar(1L, request());

        assertEquals(1L, response.peiId());
        assertEquals(2L, response.disciplinaId());
        assertEquals("Professora", response.nomeProfessor());
    }

    @Test
    void deveRejeitarDisciplinaInexistenteOuInativa() {
        when(peiRepository.findById(1L)).thenReturn(Optional.of(pei()));
        when(disciplinaRepository.findByIdAndAtivoTrue(2L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.adicionar(1L, request()));
        verify(peaRepository, never()).save(any(PeaDisciplina.class));
    }

    @Test
    void deveRejeitarPeaDuplicadoParaDisciplinaNoMesmoPei() {
        when(peiRepository.findById(1L)).thenReturn(Optional.of(pei()));
        when(disciplinaRepository.findByIdAndAtivoTrue(2L)).thenReturn(Optional.of(disciplina()));
        when(peaRepository.existsByPeiIdAndDisciplinaId(1L, 2L)).thenReturn(true);

        assertThrows(ConflitoDeDadosException.class, () -> service.adicionar(1L, request()));
        verify(peaRepository, never()).save(any(PeaDisciplina.class));
    }

    @Test
    void deveRetornar404QuandoPeiNaoExistir() {
        when(peiRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.listarPorPei(1L));
        verify(peaRepository, never()).findByPeiId(1L);
    }

    @Test
    void deveListarPeasDoPei() {
        when(peiRepository.findById(1L)).thenReturn(Optional.of(pei()));
        when(peaRepository.findByPeiId(1L)).thenReturn(List.of(pea()));

        var response = service.listarPorPei(1L);

        assertEquals(1, response.size());
        assertEquals(2L, response.get(0).disciplinaId());
    }

    @Test
    void deveAtualizarSomenteCriteriosEMetodologias() {
        PeaDisciplina pea = pea();
        when(peiRepository.findById(1L)).thenReturn(Optional.of(pei()));
        when(peaRepository.findByIdAndPeiId(3L, 1L)).thenReturn(Optional.of(pea));
        when(peaRepository.save(pea)).thenReturn(pea);

        var response = service.atualizar(1L, 3L, new PeaUpdateRequest("Novas adaptações", "Novos critérios"));

        assertEquals("Novas adaptações", response.adaptacoesMetodologicas());
        assertEquals("Novos critérios", response.criteriosAvaliacao());
        assertEquals("Professora", response.nomeProfessor());
        assertEquals("Manter apoio visual", response.observacoes());
        verify(peaRepository).save(pea);
    }

    @Test
    void deveRetornar404QuandoPeaNaoPertencerAoPeiInformado() {
        when(peiRepository.findById(1L)).thenReturn(Optional.of(pei()));
        when(peaRepository.findByIdAndPeiId(3L, 1L)).thenReturn(Optional.empty());

        assertThrows(
                RecursoNaoEncontradoException.class,
                () -> service.atualizar(1L, 3L, new PeaUpdateRequest("Adaptação", "Critério")));
    }

    private static PeaRequest request() {
        return new PeaRequest(2L, "Professora", "Adaptações", "Critérios", "Manter apoio visual");
    }

    private static Pei pei() {
        Pei pei = new Pei();
        ReflectionTestUtils.setField(pei, "id", 1L);
        return pei;
    }

    private static Disciplina disciplina() {
        Disciplina disciplina = new Disciplina();
        ReflectionTestUtils.setField(disciplina, "id", 2L);
        disciplina.setAtivo(true);
        return disciplina;
    }

    private static PeaDisciplina pea() {
        PeaDisciplina pea = new PeaDisciplina();
        ReflectionTestUtils.setField(pea, "id", 3L);
        pea.setPei(pei());
        pea.setDisciplina(disciplina());
        pea.setNomeProfessor("Professora");
        pea.setAdaptacoesMetodologicas("Adaptações originais");
        pea.setCriteriosAvaliacao("Critérios originais");
        pea.setObservacoes("Manter apoio visual");
        return pea;
    }

    private static PeaDisciplina peaSalvo(PeaDisciplina pea) {
        ReflectionTestUtils.setField(pea, "id", 3L);
        return pea;
    }
}
