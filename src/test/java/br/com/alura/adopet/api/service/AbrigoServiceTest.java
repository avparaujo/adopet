package br.com.alura.adopet.api.service;

import br.com.alura.adopet.api.dto.CadastroAbrigoDto;
import br.com.alura.adopet.api.dto.CadastroPetDto;
import br.com.alura.adopet.api.exception.ValidacaoException;
import br.com.alura.adopet.api.model.Abrigo;
import br.com.alura.adopet.api.model.Pet;
import br.com.alura.adopet.api.model.TipoPet;
import br.com.alura.adopet.api.repository.AbrigoRepository;
import br.com.alura.adopet.api.repository.PetRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class AbrigoServiceTest {
    @Spy
    @InjectMocks
    private AbrigoService abrigoService;

    @Mock
    private AbrigoRepository abrigoRepository;

    @Captor
    private ArgumentCaptor<Abrigo> abrigoCaptor;

    @Mock
    private PetRepository petRepository;

    @Mock
    private Abrigo abrigo;

    @Test
    void deveRetornarListaDeAbrigosPreenchida(){
        //Arrange
        Abrigo abrigo1 = new Abrigo(new CadastroAbrigoDto("Abrigo Esperança", "11999999999", "email@email.com"));
        Abrigo abrigo2 = new Abrigo(new CadastroAbrigoDto("Abrigo Luz", "11999999999", "email@email.com"));
        given(abrigoRepository.findAll()).willReturn(List.of(abrigo1,abrigo2));

        // Act
        var resultado = abrigoService.listar();

        //Assert
        assertEquals(2, resultado.size());
        assertEquals("Abrigo Esperança", resultado.get(0).nome());
        assertEquals("Abrigo Luz", resultado.get(1).nome());
        then(abrigoRepository).should(times(1)).findAll();

    }

    @Test
    void deveRetornarListaDeAbrigosVazia(){
        //Arrange
        given(abrigoRepository.findAll()).willReturn(List.of());

        // Act
        var resultado = abrigoService.listar();

        //Assert
        assertTrue(resultado.isEmpty());
        then(abrigoRepository).should(times(1)).findAll();

    }

    @Test
    void deveCadastrarAbrigoComSucesso(){
        CadastroAbrigoDto dto = new CadastroAbrigoDto("Abrigo Esperança", "11999999999", "email@email.com");
        given(abrigoRepository.existsByNomeOrTelefoneOrEmail(dto.nome(), dto.telefone(), dto.email())).willReturn(false);


        assertDoesNotThrow(() -> abrigoService.cadatrar(dto));
        then(abrigoRepository).should(times(1)).save(abrigoCaptor.capture());
        Abrigo abrigoSalvo = abrigoCaptor.getValue();
        assertEquals(dto.nome(), abrigoSalvo.getNome());
        assertEquals(dto.telefone(), abrigoSalvo.getTelefone());
        assertEquals(dto.email(), abrigoSalvo.getEmail());
    }

    @Test
    void deveRetornarExcecaoNoCadastroDoAbrigo(){
        CadastroAbrigoDto dto = new CadastroAbrigoDto("Abrigo Esperança", "11999999999", "email@email.com");
        given(abrigoRepository.existsByNomeOrTelefoneOrEmail(dto.nome(), dto.telefone(), dto.email())).willReturn(true);

        assertThrows(ValidacaoException.class, () -> abrigoService.cadatrar(dto));
    }

    @Test
    void deveListarPetsDoAbrigoERetornarListaPreenchida(){
        //Arrange
        doReturn(abrigo).when(abrigoService).carregarAbrigo("1");
        Pet gato = new Pet(new CadastroPetDto(TipoPet.GATO, "Miau", "Siames", 4, "Cinza", 5F),abrigo);
        Pet cachorro = new Pet(new CadastroPetDto(TipoPet.CACHORRO, "Auau", "Beagle", 5, "Marron", 10F),abrigo);
        given(petRepository.findByAbrigo(abrigo)).willReturn(List.of(gato, cachorro));

        //Act
        var resultado = abrigoService.listarPetsDoAbrigo("1");

        //Assert
        assertFalse(resultado.isEmpty());
        assertEquals(2, resultado.size());
        assertEquals(gato.getNome(), resultado.get(0).nome());
        assertEquals(cachorro.getNome(), resultado.get(1).nome());

    }

    @Test
    void deveListarPetsDoAbrigoERetornarListaVazia(){
        //Arrange
        doReturn(abrigo).when(abrigoService).carregarAbrigo("1");
        given(petRepository.findByAbrigo(abrigo)).willReturn(List.of());

        //Act
        var resultado = abrigoService.listarPetsDoAbrigo("1");

        //Assert
        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveCarregarAbrigoPeloIdComSucesso(){
        //Arrange
        Optional<Abrigo> abrigoOptional1 = Optional.of(new Abrigo(new CadastroAbrigoDto("Abrigo Esperança", "11999999999", "email@email.com")));
        given(abrigoRepository.findById(1L)).willReturn(abrigoOptional1);

        //Act
        var resultado = abrigoService.carregarAbrigo("1");

        //Assert
        assertEquals(abrigoOptional1.get().getNome(), resultado.getNome());
        assertEquals(abrigoOptional1.get().getTelefone(), resultado.getTelefone());
        assertEquals(abrigoOptional1.get().getEmail(), resultado.getEmail());
    }

    @Test
    void deveCarregarAbrigoPeloNomeComSucesso(){
        //Arrange
        Optional<Abrigo> abrigoOptional1 = Optional.of(new Abrigo(new CadastroAbrigoDto("Abrigo Esperança", "11999999999", "email@email.com")));
        given(abrigoRepository.findByNome("Abrigo Esperança")).willReturn(abrigoOptional1);

        //Act
        var resultado = abrigoService.carregarAbrigo("Abrigo Esperança");

        //Assert
        assertEquals(abrigoOptional1.get().getNome(), resultado.getNome());
        assertEquals(abrigoOptional1.get().getTelefone(), resultado.getTelefone());
        assertEquals(abrigoOptional1.get().getEmail(), resultado.getEmail());
    }

    @Test
    void deveCarregarAbrigoPeloIdRetornandoExcecao(){
        //Arrange
        given(abrigoRepository.findById(1L)).willReturn(Optional.empty());

        //Act + Assert
        assertThrows(ValidacaoException.class, () -> abrigoService.carregarAbrigo("1"));
    }

    @Test
    void deveCarregarAbrigoPeloNomeRetornandoExcecao(){
        //Arrange
        given(abrigoRepository.findByNome("Abrigo Esperança")).willReturn(Optional.empty());

        //Act + Assert
        assertThrows(ValidacaoException.class, () -> abrigoService.carregarAbrigo("Abrigo Esperança"));
    }

}