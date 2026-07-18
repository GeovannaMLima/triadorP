package com.triadorplus.core.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.triadorplus.core.dto.RegisterRequest;
import com.triadorplus.core.model.Usuario;
import com.triadorplus.core.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UsuarioRepository usuarioRepository;

    @MockBean
    private PasswordEncoder passwordEncoder;

    @MockBean
    private JwtEncoder jwtEncoder;

    @Test
    void deveRetornarConflitoQuandoEmailJaCadastrado() throws Exception {
        RegisterRequest request = new RegisterRequest("Teste", "existente@teste.com", "senha123");

        when(usuarioRepository.findByEmail("existente@teste.com"))
            .thenReturn(Optional.of(new Usuario()));

        mockMvc.perform(post("/auth/register")
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isConflict());
    }

    @Test
    void deveRetornarNaoAutorizadoQuandoUsuarioNaoExiste() throws Exception {
        String loginJson = """
            {"email":"inexistente@teste.com","senha":"qualquer"}
            """;

        when(usuarioRepository.findByEmail("inexistente@teste.com"))
            .thenReturn(Optional.empty());

        mockMvc.perform(post("/auth/login")
                .contentType("application/json")
                .content(loginJson))
            .andExpect(status().isUnauthorized());
    }
}
