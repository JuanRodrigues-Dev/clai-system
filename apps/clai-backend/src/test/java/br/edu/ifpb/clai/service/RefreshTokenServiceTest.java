package br.edu.ifpb.clai.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.edu.ifpb.clai.model.RefreshToken;
import br.edu.ifpb.clai.model.Usuario;
import br.edu.ifpb.clai.repository.RefreshTokenRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mock.env.MockEnvironment;

class RefreshTokenServiceTest {

    private static final Instant EMISSION_INSTANT = Instant.parse("2026-01-02T03:04:05Z");

    @Test
    void deveUsarDefaultSpringDe168HorasAoEmitir() throws Exception {
        MockEnvironment environment = ambienteComConfiguracaoAplicacao();

        new ApplicationContextRunner()
                .withInitializer(context -> context.setEnvironment(environment))
                .withUserConfiguration(RefreshTokenServiceConfiguration.class)
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context.getEnvironment()
                                    .getProperty("clai.refresh-token.expiration-hours", Long.class))
                            .isEqualTo(168);
                    assertExpiration(context.getBean(RefreshTokenService.class),
                            context.getBean(RefreshTokenRepository.class), 168);
                });
    }

    @Test
    void devePermitirSobrescreverExpiracaoPorVariavelDeAmbiente() throws Exception {
        MockEnvironment environment = ambienteComConfiguracaoAplicacao()
                .withProperty("REFRESH_TOKEN_EXPIRATION_HOURS", "36");

        new ApplicationContextRunner()
                .withInitializer(context -> context.setEnvironment(environment))
                .withUserConfiguration(RefreshTokenServiceConfiguration.class)
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context.getEnvironment()
                                    .getProperty("clai.refresh-token.expiration-hours", Long.class))
                            .isEqualTo(36);
                    assertExpiration(context.getBean(RefreshTokenService.class),
                            context.getBean(RefreshTokenRepository.class), 36);
                });
    }

    @ParameterizedTest
    @ValueSource(longs = {0, -1})
    void deveRejeitarExpiracaoNaoPositiva(long hours) throws Exception {
        MockEnvironment environment = ambienteComConfiguracaoAplicacao()
                .withProperty("REFRESH_TOKEN_EXPIRATION_HOURS", Long.toString(hours));

        new ApplicationContextRunner()
                .withInitializer(context -> context.setEnvironment(environment))
                .withUserConfiguration(RefreshTokenServiceConfiguration.class)
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure())
                            .hasRootCauseInstanceOf(IllegalArgumentException.class);
                });
    }

    private static MockEnvironment ambienteComConfiguracaoAplicacao() throws Exception {
        MockEnvironment environment = new MockEnvironment();
        new YamlPropertySourceLoader()
                .load("application", new ClassPathResource("application.yaml"))
                .forEach(environment.getPropertySources()::addLast);
        return environment;
    }

    private static void assertExpiration(
            RefreshTokenService service, RefreshTokenRepository repository, long hours) {
        when(repository.save(org.mockito.ArgumentMatchers.any(RefreshToken.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        try (MockedStatic<Instant> instantMock = mockStatic(Instant.class, CALLS_REAL_METHODS)) {
            instantMock.when(Instant::now).thenReturn(EMISSION_INSTANT);
            service.emitir(new Usuario("refresh-test@ifpb.edu.br", "hash-ficticio"));
        }

        ArgumentCaptor<RefreshToken> tokenCaptor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(repository).save(tokenCaptor.capture());
        assertThat(tokenCaptor.getValue().getExpiraEm())
                .isEqualTo(EMISSION_INSTANT.plus(hours, ChronoUnit.HOURS));
    }

    @Configuration(proxyBeanMethods = false)
    @Import(RefreshTokenService.class)
    static class RefreshTokenServiceConfiguration {

        @Bean
        RefreshTokenRepository refreshTokenRepository() {
            return mock(RefreshTokenRepository.class);
        }
    }
}
