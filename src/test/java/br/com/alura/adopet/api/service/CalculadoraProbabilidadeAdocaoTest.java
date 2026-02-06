package br.com.alura.adopet.api.service;

import br.com.alura.adopet.api.dto.CadastroAbrigoDto;
import br.com.alura.adopet.api.dto.CadastroPetDto;
import br.com.alura.adopet.api.model.Abrigo;
import br.com.alura.adopet.api.model.Pet;
import br.com.alura.adopet.api.model.ProbabilidadeAdocao;
import br.com.alura.adopet.api.model.TipoPet;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CalculadoraProbabilidadeAdocaoTest {

    @Test
    @DisplayName("Probabilidade alta para gatos jovens com peso baixo")
    void probabilidadeAltaCenario01(){
        //idade 4 anos e peso 4kg - ALTA

        //Arrange
        Abrigo abrigo = new Abrigo(
                new CadastroAbrigoDto("abrigo teste",
                        "11999999999",
                        "abrigoteste@email.com"));
        Pet pet = new Pet(new CadastroPetDto(TipoPet.GATO,
                "Miau",
                "Siames",
                4,
                "cinza",
                4.0f),
                abrigo);
        CalculadoraProbabilidadeAdocao calc = new CalculadoraProbabilidadeAdocao();

        //Act
        ProbabilidadeAdocao probabilidade = calc.calcular(pet);

        //Assert
        Assertions.assertEquals(ProbabilidadeAdocao.ALTA, probabilidade);
    }

    @Test
    @DisplayName("Probabilidade média para gatos idosos com peso baixo")
    void probabilidadeMediaCenario01(){
        //idade 15 anos e peso 4kg - Media
        Abrigo abrigo = new Abrigo(
                new CadastroAbrigoDto("abrigo teste",
                        "11999999999",
                        "abrigoteste@email.com"));
        Pet pet = new Pet(new CadastroPetDto(TipoPet.GATO,
                "Miau",
                "Siames",
                15,
                "cinza",
                4.0f),
                abrigo);
        CalculadoraProbabilidadeAdocao calc = new CalculadoraProbabilidadeAdocao();
        ProbabilidadeAdocao probabilidade = calc.calcular(pet);
        Assertions.assertEquals(ProbabilidadeAdocao.MEDIA, probabilidade);
    }

}