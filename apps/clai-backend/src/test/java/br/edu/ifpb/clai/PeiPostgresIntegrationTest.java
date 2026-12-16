package br.edu.ifpb.clai;

import static org.assertj.core.api.Assertions.assertThat;

import br.edu.ifpb.clai.model.*;
import br.edu.ifpb.clai.model.dto.*;
import br.edu.ifpb.clai.repository.*;
import br.edu.ifpb.clai.service.PeaDisciplinaService;
import br.edu.ifpb.clai.service.PeiService;
import br.edu.ifpb.clai.service.AuthService;
import br.edu.ifpb.clai.service.AuditoriaService;
import br.edu.ifpb.clai.service.EventoAutenticacao;
import br.edu.ifpb.clai.service.RefreshTokenService;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(properties = {"spring.profiles.active=test", "spring.datasource.url=jdbc:postgresql://localhost:1/disabled", "spring.datasource.username=test", "spring.datasource.password=test", "clai.jwt.secret=test-secret-key-with-at-least-32-characters"})
@Testcontainers
@Transactional
class PeiPostgresIntegrationTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("clai_test").withUsername("test").withPassword("test");

    @DynamicPropertySource
    static void postgresProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired PeiService peiService;
    @Autowired PeaDisciplinaService peaService;
    @Autowired AlunoRepository alunoRepository;
    @Autowired AcompanhamentoRepository acompanhamentoRepository;
    @Autowired CursoRepository cursoRepository;
    @Autowired DisciplinaRepository disciplinaRepository;
    @Autowired PeiRepository peiRepository;
    @Autowired PeaDisciplinaRepository peaRepository;
    @Autowired AuditoriaLogRepository auditoriaRepository;
    @Autowired AuditoriaService auditoriaService;
    @Autowired PlatformTransactionManager transactionManager;
    @Autowired UsuarioRepository usuarioRepository;
    @Autowired RefreshTokenRepository refreshTokenRepository;
    @Autowired RefreshTokenService refreshTokenService;
    @Autowired AuthService authService;
    @Value("${clai.refresh-token.expiration-hours}") long refreshTokenExpirationHours;

    private Aluno aluno;
    private Disciplina disciplina;

    @BeforeEach
    void preparar() {
        Curso curso = new Curso();
        curso.setNome("Curso Integração " + UUID.randomUUID());
        curso.setNivel("Graduação");
        curso = cursoRepository.save(curso);
        disciplina = new Disciplina();
        disciplina.setNome("Integração de Sistemas");
        disciplina.setCurso(curso);
        disciplina = disciplinaRepository.save(disciplina);

        aluno = new Aluno();
        aluno.setMatricula("TEST-" + UUID.randomUUID());
        aluno.setNome("Estudante de Teste");
        aluno.setCurso("Curso Integração");
        aluno.setOrigemIdentificacao("Teste automatizado");
        aluno = alunoRepository.save(aluno);
        Acompanhamento acompanhamento = new Acompanhamento();
        acompanhamento.setAluno(aluno);
        acompanhamento.setDataInicio(LocalDate.now());
        acompanhamento.setFrequencia("Semanal");
        acompanhamento.setProfissionaisResponsaveis("Equipe de teste");
        acompanhamento.setObjetivos("Objetivo de integração");
        acompanhamentoRepository.save(acompanhamento);
    }

    @Test
    void deveCompletarCicloDoPeiEAssociarAtualizarEConsultarPea() {
        PeiResponse pei = peiService.criar(new PeiRequest(aluno.getMatricula(), null, "Diagnóstico de teste", "Tecnologia assistiva", null));
        assertThat(pei.status()).isEqualTo(StatusPei.EM_ELABORACAO);
        PeaRequest peaRequest = new PeaRequest(disciplina.getId(), "Professora de Teste", "Tempo ampliado", "Avaliação oral", "Observação");
        PeaResponse pea = peaService.adicionar(pei.id(), peaRequest);
        assertThat(pea.peiId()).isEqualTo(pei.id());
        assertThat(peaService.listarPorPei(pei.id())).extracting(PeaResponse::id).contains(pea.id());
        PeaResponse atualizado = peaService.atualizar(pei.id(), pea.id(), new PeaUpdateRequest("Material adaptado", "Rubrica"));
        assertThat(atualizado.adaptacoesMetodologicas()).isEqualTo("Material adaptado");
        PeiResponse aguardando = peiService.atualizarStatus(pei.id(), new PeiUpdateStatusRequest(StatusPei.AGUARDANDO_ASSINATURAS));
        PeiResponse homologado = peiService.atualizarStatus(pei.id(), new PeiUpdateStatusRequest(StatusPei.HOMOLOGADO));
        assertThat(aguardando.status()).isEqualTo(StatusPei.AGUARDANDO_ASSINATURAS);
        assertThat(homologado.status()).isEqualTo(StatusPei.HOMOLOGADO);
        assertThat(peiService.buscarPorMatriculaAluno(aluno.getMatricula()).id()).isEqualTo(pei.id());
        assertThat(peiRepository.findById(pei.id())).isPresent();
    }

    @Test
    void trilhaDeAuditoriaPermaneceImutavelAposMutacaoDeDados() {
        AuditoriaLog log = auditoriaRepository.saveAndFlush(new AuditoriaLog("teste@ifpb.edu.br", "CRIACAO", "PEI", "original", "127.0.0.1", "registro original"));
        peiService.criar(new PeiRequest(aluno.getMatricula(), null, "Diagnóstico", null, null));
        peaService.adicionar(peiRepository.findByAcompanhamentoAlunoMatricula(aluno.getMatricula()).orElseThrow().getId(),
                new PeaRequest(disciplina.getId(), "Professora", "Adaptação", "Critério", null));
        auditoriaRepository.flush();
        AuditoriaLog persistido = auditoriaRepository.findById(log.getId()).orElseThrow();
        assertThat(persistido.getUsuarioEmail()).isEqualTo("teste@ifpb.edu.br");
        assertThat(persistido.getAcao()).isEqualTo("CRIACAO");
        assertThat(persistido.getRecurso()).isEqualTo("PEI");
        assertThat(persistido.getIdentificadorRecurso()).isEqualTo("original");
        assertThat(persistido.getDetalhes()).isEqualTo("registro original");
    }

    @Test
    void refreshTokenPersistidoEAtualizadoComRotacaoNoPostgres() {
        Instant inicioEmissao = Instant.now();
        Usuario usuario = usuarioRepository.saveAndFlush(new Usuario("refresh-" + UUID.randomUUID() + "@ifpb.edu.br", "hash"));
        String anterior = refreshTokenService.emitir(usuario);

        TokenResponse resposta = authService.renovar(new RefreshTokenRequest(anterior));

        assertThat(refreshTokenRepository.findByTokenForUpdate(anterior).orElseThrow().isRevogado()).isTrue();
        RefreshToken novo = refreshTokenRepository.findByTokenForUpdate(resposta.refreshToken()).orElseThrow();
        assertThat(novo.isRevogado()).isFalse();
        assertThat(novo.getUsuario().getId()).isEqualTo(usuario.getId());
        Instant fimVerificacao = Instant.now();
        assertThat(novo.getExpiraEm()).isAfter(inicioEmissao.plus(refreshTokenExpirationHours, ChronoUnit.HOURS));
        assertThat(novo.getExpiraEm()).isBefore(fimVerificacao.plus(refreshTokenExpirationHours, ChronoUnit.HOURS));
        assertThat(resposta.token()).isNotBlank();
    }

    @Test
    void eventoDeAutenticacaoPersisteMesmoQuandoTransacaoExternaFalha() {
        TransactionTemplate transacaoOperacional = new TransactionTemplate(transactionManager);
        transacaoOperacional.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> transacaoOperacional.executeWithoutResult(status -> {
                    auditoriaService.registrarEventoAutenticacao(
                            EventoAutenticacao.LOGIN_SUCESSO, 987654L, "192.0.2.45");
                    throw new IllegalStateException("falha funcional simulada");
                }))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("falha funcional simulada");

        AuditoriaLog evento = auditoriaRepository.findAll().stream()
                .filter(log -> "LOGIN_SUCESSO".equals(log.getAcao()))
                .filter(log -> "987654".equals(log.getIdentificadorRecurso()))
                .findFirst()
                .orElseThrow();
        assertThat(evento.getUsuarioEmail()).isEqualTo("sistema");
        assertThat(evento.getRecurso()).isEqualTo("AUTENTICACAO");
        assertThat(evento.getIpOrigem()).isEqualTo("192.0.2.45");
        assertThat(evento.getDetalhes()).isEqualTo("resultado=SUCESSO");
    }

    @Test
    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.NOT_SUPPORTED)
    void reutilizacaoDeRefreshTokenRevogaSessoesAtivasMesmoCom401() {
        Usuario usuario = usuarioRepository.saveAndFlush(
                new Usuario("reuse-" + UUID.randomUUID() + "@ifpb.edu.br", "hash"));

        String tokenReutilizado = refreshTokenService.emitir(usuario);
        refreshTokenService.revogar(tokenReutilizado);

        String tokenAtivo = refreshTokenService.emitir(usuario);

        org.assertj.core.api.Assertions.assertThatThrownBy(
                () -> authService.renovar(new RefreshTokenRequest(tokenReutilizado)))
                .isInstanceOf(br.edu.ifpb.clai.service.CredenciaisInvalidasException.class);

        Boolean tokenFoiRevogado = new TransactionTemplate(transactionManager)
                .execute(status -> refreshTokenRepository
                        .findByTokenForUpdate(tokenAtivo)
                        .orElseThrow()
                        .isRevogado());

        assertThat(tokenFoiRevogado).isTrue();

        AuditoriaLog evento = auditoriaRepository.findAll().stream()
                .filter(log -> "REFRESH_TOKEN_REUTILIZADO".equals(log.getAcao()))
                .filter(log -> usuario.getId().toString().equals(log.getIdentificadorRecurso()))
                .findFirst()
                .orElseThrow();

        assertThat(evento.getRecurso()).isEqualTo("AUTENTICACAO");
        assertThat(evento.getDetalhes()).isEqualTo("resultado=FALHA");
    }

    @Test
    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.NOT_SUPPORTED)
    void requisicoesConcorrentesComMesmoRefreshTokenRevogamNovaSessao() throws Exception {
        Usuario usuario = usuarioRepository.saveAndFlush(
                new Usuario("concorrencia-" + UUID.randomUUID() + "@ifpb.edu.br", "hash"));

        String tokenOriginal = refreshTokenService.emitir(usuario);

        java.util.concurrent.ExecutorService executor =
                java.util.concurrent.Executors.newFixedThreadPool(2);
        java.util.concurrent.CountDownLatch prontas =
                new java.util.concurrent.CountDownLatch(2);
        java.util.concurrent.CountDownLatch iniciar =
                new java.util.concurrent.CountDownLatch(1);

        java.util.concurrent.Callable<Object> requisicao = () -> {
            prontas.countDown();
            iniciar.await();

            try {
                return authService.renovar(new RefreshTokenRequest(tokenOriginal));
            } catch (br.edu.ifpb.clai.service.CredenciaisInvalidasException ex) {
                return ex;
            }
        };

        try {
            java.util.concurrent.Future<Object> primeira = executor.submit(requisicao);
            java.util.concurrent.Future<Object> segunda = executor.submit(requisicao);

            assertThat(prontas.await(10, java.util.concurrent.TimeUnit.SECONDS)).isTrue();
            iniciar.countDown();

            Object resultado1 = primeira.get(30, java.util.concurrent.TimeUnit.SECONDS);
            Object resultado2 = segunda.get(30, java.util.concurrent.TimeUnit.SECONDS);

            assertThat(resultado1 instanceof TokenResponse)
                    .isNotEqualTo(resultado2 instanceof TokenResponse);

            TokenResponse respostaSucesso = resultado1 instanceof TokenResponse
                    ? (TokenResponse) resultado1
                    : (TokenResponse) resultado2;

            Boolean tokenOriginalRevogado = new TransactionTemplate(transactionManager)
                    .execute(status -> refreshTokenRepository
                            .findByTokenForUpdate(tokenOriginal)
                            .orElseThrow()
                            .isRevogado());

            Boolean novoTokenRevogado = new TransactionTemplate(transactionManager)
                    .execute(status -> refreshTokenRepository
                            .findByTokenForUpdate(respostaSucesso.refreshToken())
                            .orElseThrow()
                            .isRevogado());

            assertThat(tokenOriginalRevogado).isTrue();
            assertThat(novoTokenRevogado).isTrue();
        } finally {
            executor.shutdownNow();
        }
    }
}
