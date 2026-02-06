package br.com.alura.adopet.api.controller;

import br.com.alura.adopet.api.dto.AprovacaoAdocaoDto;
import br.com.alura.adopet.api.dto.ReprovacaoAdocaoDto;
import br.com.alura.adopet.api.dto.SolicitacaoAdocaoDto;
import br.com.alura.adopet.api.service.AdocaoService;
import org.junit.jupiter.api.Assertions;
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

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureJsonTesters
class AdocaoControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private AdocaoService adocaoService;

    @Autowired
    private JacksonTester<SolicitacaoAdocaoDto> jsonDtoSolicitacao;

    @Autowired
    private JacksonTester<AprovacaoAdocaoDto> jsonDtoAprovacao;

    @Autowired
    private JacksonTester<ReprovacaoAdocaoDto> jsonDtoReprovacao;

    @Test
    void deveRetornarCodigo400ParaSolicitacaoComErro() throws Exception {
        //ARRANGE
        String json = "{}";

        //ACT
        var response = mvc.perform(
                post("/adocoes")
                        .content(json)
                        .contentType(MediaType.APPLICATION_JSON)
        ).andReturn().getResponse();

        //ASSERT
        Assertions.assertEquals(400, response.getStatus());
    }

    @Test
    void deveRetornarCodigo200ParaSolicitacaoComSucesso() throws Exception {
        //ARRANGE
        SolicitacaoAdocaoDto dto = new SolicitacaoAdocaoDto(1L, 1L, "Motivo teste");

        //ACT
        var response = mvc.perform(
                post("/adocoes")
                        .content(jsonDtoSolicitacao.write(dto).getJson())
                        .contentType(MediaType.APPLICATION_JSON)
        ).andReturn().getResponse();

        //ASSERT
        Assertions.assertEquals(200, response.getStatus());
    }

    @Test
    void deveRetorarCodigo200ParaAprovacaoComSucesso() throws Exception {
        //Arrange
        AprovacaoAdocaoDto dto = new AprovacaoAdocaoDto(1L);

        //Act
        var response = mvc.perform(
                put("/adocoes/aprovar")
                .content(jsonDtoAprovacao.write(dto).getJson())
                .contentType(MediaType.APPLICATION_JSON)
        ).andReturn().getResponse();

        //Assert
        Assertions.assertEquals(200, response.getStatus());

    }

    @Test
    void deveRetorarCodigo400ParaAprovacaoComErro() throws Exception {
        //Arrange
        String json = "{}";

        //Act
        var response = mvc.perform(
                put("/adocoes/aprovar")
                        .content(json)
                        .contentType(MediaType.APPLICATION_JSON)
        ).andReturn().getResponse();

        //Assert
        Assertions.assertEquals(400, response.getStatus());

    }

    @Test
    void deveRetornarCodigo200ParaReprovacaoComSucesso() throws Exception {
        ReprovacaoAdocaoDto dto = new ReprovacaoAdocaoDto(1L, "Motivo teste");

        var response = mvc.perform(
            put("/adocoes/reprovar")
                    .content(jsonDtoReprovacao.write(dto).getJson())
                    .contentType(MediaType.APPLICATION_JSON)
        ).andReturn().getResponse();

        Assertions.assertEquals(200, response.getStatus());
    }

    @Test
    void deveRetornarCodigo400ParaReprovacaoComSucesso() throws Exception {
        String json = "{}";

        var response = mvc.perform(
                put("/adocoes/reprovar")
                        .content(json)
                        .contentType(MediaType.APPLICATION_JSON)
        ).andReturn().getResponse();

        Assertions.assertEquals(400, response.getStatus());
    }

}