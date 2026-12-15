package br.edu.ifpb.clai.service;

import static org.assertj.core.api.Assertions.assertThat;

import br.edu.ifpb.clai.model.Usuario;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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
}
