package br.edu.ifpb.clai.service;

import static org.assertj.core.api.Assertions.assertThat;

import br.edu.ifpb.clai.model.Usuario;
import java.util.Base64;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mock.env.MockEnvironment;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

class JwtServiceTest {

    private static final long ACCESS_TOKEN_TTL_MINUTES = 15;
    private static final long FUTURE_EXPIRATION = 4_102_444_800L;
    private static final long PAST_ISSUED_AT = 1_600_000_000L;
    private static final long PAST_EXPIRATION = 1_600_000_900L;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(
                JwtTestTokenFactory.TEST_SECRET,
                ACCESS_TOKEN_TTL_MINUTES,
                objectMapper);
    }

    @Test
    void deveEmitirJwtComIatExpEValidadeConfiguradaDeQuinzeMinutos() throws Exception {
        String token = jwtService.gerarToken(new Usuario("teste@ifpb.edu.br", "hash-ficticio"));

        Map<String, Object> claims = extrairClaims(token);
        long issuedAt = ((Number) claims.get("iat")).longValue();
        long expiration = ((Number) claims.get("exp")).longValue();

        assertThat(claims.get("sub")).isEqualTo("teste@ifpb.edu.br");
        assertThat(issuedAt).isPositive();
        assertThat(expiration).isGreaterThan(issuedAt);
        assertThat(expiration - issuedAt).isEqualTo(ACCESS_TOKEN_TTL_MINUTES * 60);
    }

    @Test
    void deveCarregarDefaultDeQuinzeMinutosDaConfiguracaoSpring() throws Exception {
        MockEnvironment environment = new MockEnvironment()
                .withProperty("JWT_SECRET", JwtTestTokenFactory.TEST_SECRET);
        new YamlPropertySourceLoader()
                .load("application", new ClassPathResource("application.yaml"))
                .forEach(environment.getPropertySources()::addLast);

        new ApplicationContextRunner()
                .withInitializer(context -> context.setEnvironment(environment))
                .withUserConfiguration(JwtServiceTest.JwtServiceConfiguration.class)
                .withBean(ObjectMapper.class, ObjectMapper::new)
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context.getEnvironment()
                                    .getProperty("clai.jwt.expiration-minutes", Long.class))
                            .isEqualTo(15);

                    String token = context.getBean(JwtService.class)
                            .gerarToken(new Usuario("teste@ifpb.edu.br", "hash-ficticio"));
                    try {
                        Map<String, Object> claims = extrairClaims(token);
                        long issuedAt = ((Number) claims.get("iat")).longValue();
                        long expiration = ((Number) claims.get("exp")).longValue();

                        assertThat(expiration - issuedAt).isEqualTo(900);
                    } catch (Exception e) {
                        throw new AssertionError("Não foi possível extrair as claims do JWT gerado.", e);
                    }
                });
    }

    @Test
    void deveValidarJwtAssinadoAindaValido() {
        String token = JwtTestTokenFactory.tokenAssinado(
                "teste@ifpb.edu.br", PAST_ISSUED_AT, FUTURE_EXPIRATION);

        assertThat(jwtService.validarEExtrairSubject(token)).contains("teste@ifpb.edu.br");
    }

    @Test
    void deveRejeitarJwtCorretamenteAssinadoMasExpirado() {
        String token = JwtTestTokenFactory.tokenAssinado(
                "teste@ifpb.edu.br", PAST_ISSUED_AT, PAST_EXPIRATION);

        assertThat(jwtService.validarEExtrairSubject(token)).isEmpty();
    }

    private Map<String, Object> extrairClaims(String token) throws Exception {
        String payload = token.split("\\.")[1];
        byte[] payloadBytes = Base64.getUrlDecoder().decode(payload);
        return objectMapper.readValue(payloadBytes, new TypeReference<Map<String, Object>>() {});
    }

    @Configuration(proxyBeanMethods = false)
    @Import(JwtService.class)
    static class JwtServiceConfiguration {}
}
