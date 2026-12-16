package br.edu.ifpb.clai.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.edu.ifpb.clai.config.GlobalExceptionHandler;
import br.edu.ifpb.clai.config.JwtAuthenticationFilter;
import br.edu.ifpb.clai.config.SecurityConfig;
import br.edu.ifpb.clai.model.dto.UsuarioCreateRequest;
import br.edu.ifpb.clai.model.dto.UsuarioGestaoResponse;
import br.edu.ifpb.clai.service.JwtService;
import br.edu.ifpb.clai.service.UsuarioService;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = UsuarioController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class, JwtAuthenticationFilter.class, JwtService.class})
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsuarioService usuarioService;

    @Test
    @WithMockUser(username = "admin@ifpb.edu.br", roles = "ADMIN")
    void deveListarECriarUsuarioParaAdministrador() throws Exception {
        UsuarioGestaoResponse response = new UsuarioGestaoResponse(
                2L,
                "docente@ifpb.edu.br",
                true,
                Instant.parse("2026-12-01T15:00:00Z"),
                List.of("ROLE_PROFESSOR"));
        when(usuarioService.listarPaginado(eq(null), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(response), PageRequest.of(0, 20), 1));
        when(usuarioService.criar(any(UsuarioCreateRequest.class))).thenReturn(response);

        mockMvc.perform(get("/usuarios").header("X-API-Version", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].email").value("docente@ifpb.edu.br"))
                .andExpect(jsonPath("$.content[0].roles[0]").value("ROLE_PROFESSOR"))
                .andExpect(jsonPath("$.totalElements").value(1));

        mockMvc.perform(post("/usuarios")
                        .header("X-API-Version", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "docente@ifpb.edu.br",
                                  "senha": "SenhaSegura123",
                                  "roles": ["ROLE_PROFESSOR"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("docente@ifpb.edu.br"));
    }

    @Test
    @WithMockUser(username = "admin@ifpb.edu.br", roles = "ADMIN")
    void deveEncaminharBuscaEPaginacaoAoListarUsuarios() throws Exception {
        UsuarioGestaoResponse response = new UsuarioGestaoResponse(
                2L,
                "docente@ifpb.edu.br",
                true,
                Instant.parse("2026-12-01T15:00:00Z"),
                List.of("ROLE_PROFESSOR"));
        when(usuarioService.listarPaginado(eq("docente"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(response), PageRequest.of(1, 10), 11));

        mockMvc.perform(get("/usuarios")
                        .header("X-API-Version", "1")
                        .param("busca", "docente")
                        .param("page", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(11));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(usuarioService).listarPaginado(eq("docente"), captor.capture());
        assertEquals(1, captor.getValue().getPageNumber());
        assertEquals(10, captor.getValue().getPageSize());
    }

    @Test
    @WithMockUser(username = "admin@ifpb.edu.br", roles = "ADMIN")
    void deveAlterarStatusDeUsuario() throws Exception {
        UsuarioGestaoResponse inativo = new UsuarioGestaoResponse(
                2L,
                "docente@ifpb.edu.br",
                false,
                Instant.parse("2026-12-01T15:00:00Z"),
                List.of("ROLE_PROFESSOR"));
        when(usuarioService.alterarStatus(
                eq(2L), eq(false), eq("admin@ifpb.edu.br"), eq("SenhaCorreta123")))
                .thenReturn(inativo);

        mockMvc.perform(patch("/usuarios/2/status")
                        .header("X-API-Version", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ativo\": false, \"senha\": \"SenhaCorreta123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(false));
    }

    @Test
    @WithMockUser(roles = "CLAI")
    void deveNegarAcessoParaNaoAdministrador() throws Exception {
        mockMvc.perform(get("/usuarios").header("X-API-Version", "1"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(usuarioService);
    }
}
