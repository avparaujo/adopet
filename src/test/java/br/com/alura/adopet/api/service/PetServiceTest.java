package br.com.alura.adopet.api.service;

import br.com.alura.adopet.api.dto.CadastroPetDto;
import br.com.alura.adopet.api.dto.PetDto;
import br.com.alura.adopet.api.model.Abrigo;
import br.com.alura.adopet.api.model.Adocao;
import br.com.alura.adopet.api.model.Pet;
import br.com.alura.adopet.api.model.TipoPet;
import br.com.alura.adopet.api.repository.PetRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class PetServiceTest {

    @InjectMocks
    private PetService petService;

    @Mock
    private PetRepository repository;

    @Mock
    private Abrigo abrigo;

    @Captor
    private ArgumentCaptor<Pet> petCaptor;

    @Test
    void deveBuscarPetsDisponiveisRetornarPreenchido() {
        Pet gato = new Pet(new CadastroPetDto(TipoPet.GATO, "Miau", "Siames", 4, "Cinza", 5F),abrigo);
        Pet cachorro = new Pet(new CadastroPetDto(TipoPet.CACHORRO, "Auau", "Beagle", 5, "Marron", 10F),abrigo);
        given(repository.findAllByAdotadoFalse()).willReturn(List.of(gato,  cachorro));

        var resultado = petService.buscarPetsDisponiveis();

        assertFalse(resultado.isEmpty());
        assertEquals(2, resultado.size());
        assertEquals(gato.getNome(), resultado.get(0).nome());
        assertEquals(cachorro.getNome(), resultado.get(1).nome());
    }

    @Test
    void deveBuscarPetsDisponiveisRetornarVazia() {
        given(repository.findAllByAdotadoFalse()).willReturn(List.of());

        var resultado = petService.buscarPetsDisponiveis();

        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveCadastrarPetComSucesso() {
        CadastroPetDto dto = new CadastroPetDto(TipoPet.GATO, "Miau", "Siames", 4, "Cinza", 5F);

        assertDoesNotThrow(() -> petService.cadastrarPet(abrigo, dto));
        then(repository).should(times(1)).save(petCaptor.capture());
        Pet petSalvo =  petCaptor.getValue();
        assertEquals(dto.tipo(), petSalvo.getTipo());
        assertEquals(dto.nome(), petSalvo.getNome());
        assertEquals(dto.raca(), petSalvo.getRaca());
        assertEquals(dto.idade(), petSalvo.getIdade());
        assertEquals(dto.cor(), petSalvo.getCor());
        assertEquals(dto.peso(), petSalvo.getPeso());
        assertEquals(abrigo,  petSalvo.getAbrigo());


    }

    @Test
    void deveCadastrarPetFalha() {
        assertThrows(Exception.class, () -> petService.cadastrarPet(abrigo, null));
    }

}