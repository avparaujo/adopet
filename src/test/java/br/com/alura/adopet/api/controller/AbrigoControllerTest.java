package br.com.alura.adopet.api.controller;

import br.com.alura.adopet.api.dto.CadastroAbrigoDto;
import br.com.alura.adopet.api.dto.CadastroPetDto;
import br.com.alura.adopet.api.model.TipoPet;
import br.com.alura.adopet.api.service.AbrigoService;
import br.com.alura.adopet.api.service.PetService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.AutoConfigureJsonTesters;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureJsonTesters
class AbrigoControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private AbrigoService abrigoService;

    @MockBean
    private PetService petService;

    @Autowired
    private JacksonTester<CadastroAbrigoDto> cadastroAbrigoDto;

    @Autowired
    private JacksonTester<CadastroPetDto> cadastroPetDto;

    @Test
    void deveRetornaCodigo200ParaListarComSucesso() throws Exception {
        //ARRANGE
        String json = "{}";

        //ACT
        mvc.perform(
                get("/abrigos")
                        .content(json)
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isOk());
    }

    @Test
    void deveRetornarCodigo200ParaCadastroDeAbrigoComSucesso() throws Exception {
        CadastroAbrigoDto dto = new CadastroAbrigoDto("Teste", "11999999999", "email@email.com");

        mvc.perform(
                post("/abrigos")
                        .content(cadastroAbrigoDto.write(dto).getJson())
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isOk());
    }

    @Test
    void deveRetornarCodigo400ParaCadastroDeAbrigoComErro() throws Exception {
        String json = "{}";

        mvc.perform(
                post("/abrigos")
                        .content(json)
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isBadRequest());
    }

    @Test
    void deveRetornarCodigo200ParaListarPetsPeloIdComSucesso() throws Exception {
        String json = "{}";

        mvc.perform(
                get("/abrigos/1/pets")
                        .content(json)
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isOk());
    }

    @Test
    void deveRetornarCodigo200ParaListarPetsPeloNomeComSucesso() throws Exception {
        String json = "{}";

        mvc.perform(
                get("/abrigos/Teste/pets")
                        .content(json)
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isOk());
    }

    @Test
    void deveRetornarCodigo404ParaListarPetsComFalha() throws Exception {
        String json = "{}";

        mvc.perform(
                get("/abrigos//pets")
                        .content(json)
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isNotFound());
    }


    @Test
    void deveRetornarCodigo200ParaCadastrarPetPeloIdComSucesso() throws Exception {
        CadastroPetDto dto = new CadastroPetDto(TipoPet.GATO, "Miau", "Siames", 4, "Cinza", 5F);

        mvc.perform(
                post("/abrigos/1/pets")
                        .content(cadastroPetDto.write(dto).getJson())
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isOk());
    }

    @Test
    void deveRetornarCodigo200ParaCadastrarPetPeloNomeComSucesso() throws Exception {
        CadastroPetDto dto = new CadastroPetDto(TipoPet.GATO, "Miau", "Siames", 4, "Cinza", 5F);

        mvc.perform(
                post("/abrigos/Teste/pets")
                        .content(cadastroPetDto.write(dto).getJson())
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isOk());
    }

    @Test
    void deveRetornarCodigo404ParaCadastrarPetComFalhaSemAbrigo() throws Exception {
        CadastroPetDto dto = new CadastroPetDto(TipoPet.GATO, "Miau", "Siames", 4, "Cinza", 5F);

        mvc.perform(
                post("/abrigos//pets")
                        .content(cadastroPetDto.write(dto).getJson())
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isNotFound());
    }

    @Test
    void deveRetornarCodigo400ParaCadastrarPetComFalhaSemBody() throws Exception {
        String json = "{}";

        mvc.perform(
                post("/abrigos/1/pets")
                        .content(json)
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isBadRequest());
    }
}