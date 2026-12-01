package br.edu.ifpb.clai.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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
import br.edu.ifpb.clai.model.dto.PeaRequest;
import br.edu.ifpb.clai.model.dto.PeaResponse;
import br.edu.ifpb.clai.model.dto.PeaUpdateRequest;
import br.edu.ifpb.clai.service.JwtService;
import br.edu.ifpb.clai.service.PeaDisciplinaService;
import br.edu.ifpb.clai.service.PeiService;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = PeiController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class, JwtAuthenticationFilter.class, JwtService.class})
class PeiControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private PeiService peiService;
    @MockitoBean private PeaDisciplinaService peaService;

    @Test
    @WithMockUser(roles = "PEDAGOGICO")
    void deveCriarPeaERetornar201() throws Exception {
        when(peaService.adicionar(eq(1L), any(PeaRequest.class))).thenReturn(response());

        mockMvc.perform(post("/peis/1/peas").header("X-API-Version", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"disciplinaId":2,"nomeProfessor":"Professora","adaptacoesMetodologicas":"Adaptações","criteriosAvaliacao":"Critérios","observacoes":"Observação"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.endsWith("/peis/1/peas/3")))
                .andExpect(jsonPath("$.disciplinaId").value(2));
    }

    @Test
    @WithMockUser(roles = "PEDAGOGICO")
    void deveListarPeasDoPei() throws Exception {
        when(peaService.listarPorPei(1L)).thenReturn(List.of(response()));

        mockMvc.perform(get("/peis/1/peas").header("X-API-Version", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(3));
    }

    @Test
    @WithMockUser(roles = "PEDAGOGICO")
    void deveAtualizarCamposPermitidosAceitandoPayloadCompletoDoFrontend() throws Exception {
        when(peaService.atualizar(eq(1L), eq(3L), any(PeaUpdateRequest.class))).thenReturn(response());

        mockMvc.perform(put("/peis/1/peas/3").header("X-API-Version", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"disciplinaId":2,"nomeProfessor":"Outro professor","adaptacoesMetodologicas":"Novas adaptações","criteriosAvaliacao":"Novos critérios","observacoes":"Outra observação"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nomeProfessor").value("Professora"))
                .andExpect(jsonPath("$.observacoes").value("Observação original"));

        verify(peaService).atualizar(eq(1L), eq(3L), any(PeaUpdateRequest.class));
    }

    @Test
    @WithMockUser(roles = "PROFESSOR")
    void devePermitirConsultaDePeasParaProfessorENegarEscrita() throws Exception {
        mockMvc.perform(get("/peis/1/peas").header("X-API-Version", "1"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/peis/1/peas")
                        .header("X-API-Version", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"disciplinaId":2,"nomeProfessor":"Prof","adaptacoesMetodologicas":"A","criteriosAvaliacao":"B"}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "PEDAGOGICO")
    void deveRetornar400QuandoPayloadDeCriacaoForInvalido() throws Exception {
        mockMvc.perform(post("/peis/1/peas").header("X-API-Version", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"disciplinaId\":null}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    private static PeaResponse response() {
        return new PeaResponse(3L, 1L, 2L, "Professora", "Adaptações", "Critérios",
                "Observação original", Instant.now(), Instant.now());
    }
}
