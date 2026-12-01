package br.edu.ifpb.clai.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.edu.ifpb.clai.config.GlobalExceptionHandler;
import br.edu.ifpb.clai.config.JwtAuthenticationFilter;
import br.edu.ifpb.clai.config.SecurityConfig;
import br.edu.ifpb.clai.model.dto.RaiRequest;
import br.edu.ifpb.clai.model.dto.RaiResponse;
import br.edu.ifpb.clai.service.JwtService;
import br.edu.ifpb.clai.service.RaiService;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = RaiController.class)
@Import({
    SecurityConfig.class,
    GlobalExceptionHandler.class,
    JwtAuthenticationFilter.class,
    JwtService.class
})
class RaiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RaiService raiService;

    @Test
    @WithMockUser(roles = "PROFESSOR")
    void deveRegistrarRaiERetornar201() throws Exception {
        when(raiService.registrar(any(RaiRequest.class)))
            .thenReturn(response());

        mockMvc.perform(post("/rais")
                .header("X-API-Version", "1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "peaDisciplinaId": 3,
                        "frequenciaAvaliada": "Frequência mensal",
                        "eficaciaAdaptacoes": "Adaptações eficazes",
                        "parecerDocente": "Parecer pedagógico",
                        "ajustesRecomendados": "Manter apoio visual",
                        "dataAvaliacao": "2026-11-25"
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(header().string(
                "Location",
                org.hamcrest.Matchers.endsWith("/rais/pea/3")
            ))
            .andExpect(jsonPath("$.id").value(10))
            .andExpect(jsonPath("$.disciplinaNome").value("Matemática"));
    }

    @Test
    @WithMockUser(roles = "PROFESSOR")
    void deveListarRaisDaDisciplina() throws Exception {
        when(raiService.listarPorPea(3L))
            .thenReturn(List.of(response()));

        mockMvc.perform(get("/rais/pea/3")
                .header("X-API-Version", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(10))
            .andExpect(jsonPath("$[0].disciplinaNome").value("Matemática"));

        verify(raiService).listarPorPea(3L);
    }

    @Test
    @WithMockUser(roles = "PROFESSOR")
    void deveAtualizarRaiERetornar200() throws Exception {
        when(raiService.atualizar(
            org.mockito.ArgumentMatchers.eq(10L),
            any(RaiRequest.class)
        )).thenReturn(response());

        mockMvc.perform(put("/rais/10")
                .header("X-API-Version", "1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "peaDisciplinaId": 3,
                        "frequenciaAvaliada": "Frequência mensal",
                        "eficaciaAdaptacoes": "Adaptações eficazes",
                        "parecerDocente": "Parecer atualizado",
                        "ajustesRecomendados": "Manter apoio visual",
                        "dataAvaliacao": "2026-11-25"
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(10));

        verify(raiService).atualizar(
            org.mockito.ArgumentMatchers.eq(10L),
            any(RaiRequest.class)
        );
    }

    @Test
    @WithMockUser(roles = "PROFESSOR")
    void deveRetornar400QuandoPayloadForInvalido() throws Exception {
        mockMvc.perform(post("/rais")
                .header("X-API-Version", "1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "peaDisciplinaId": null,
                        "eficaciaAdaptacoes": "",
                        "parecerDocente": "",
                        "dataAvaliacao": null
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @WithMockUser(roles = "PEDAGOGICO")
    void deveBloquearPerfilSemPermissaoParaRai() throws Exception {
        mockMvc.perform(get("/rais/pea/3")
                .header("X-API-Version", "1"))
            .andExpect(status().isForbidden());
    }

    private static RaiResponse response() {
        return new RaiResponse(
            10L,
            3L,
            "Matemática",
            "Professor",
            "Frequência mensal",
            "Adaptações eficazes",
            "Parecer pedagógico",
            "Manter apoio visual",
            LocalDate.of(2026, 11, 25),
            Instant.now()
        );
    }
}
