package br.com.alura.adopet.api.controller;

import br.com.alura.adopet.api.dto.AtualizacaoTutorDto;
import br.com.alura.adopet.api.dto.CadastroTutorDto;
import br.com.alura.adopet.api.service.TutorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.AutoConfigureJsonTesters;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureJsonTesters
class TutorControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private TutorService service;

    @Autowired
    private JacksonTester<CadastroTutorDto> cadastroTutorDto;

    @Autowired
    private JacksonTester<AtualizacaoTutorDto> atualizacaoTutorDto;

    @Test
    void deveRetornarCodigo200ParaCadastrarTutorComSucesso() throws Exception {
        CadastroTutorDto dto = new CadastroTutorDto("Teste", "11999999999", "email@email.com");

        mvc.perform(
                post("/tutores")
                        .content(cadastroTutorDto.write(dto).getJson())
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isOk());

    }

    @Test
    void deveRetornarCodigo400ParaCadastrarTutorComFalha() throws Exception {
        mvc.perform(
                post("/tutores")
                        .content("{}")
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isBadRequest());
    }

    @Test
    void deveRetornarCodigo200ParaAtualizarTutorComSucesso() throws Exception {
        AtualizacaoTutorDto dto = new AtualizacaoTutorDto(1L,"Teste", "11999999999", "email@email.com");

        mvc.perform(
                put("/tutores")
                        .content(atualizacaoTutorDto.write(dto).getJson())
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isOk());
    }

    @Test
    void deveRetornarCodigo400ParaAtualizarTutorComFalha() throws Exception {
        mvc.perform(
                put("/tutores")
                        .content("{}")
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isBadRequest());
    }
}