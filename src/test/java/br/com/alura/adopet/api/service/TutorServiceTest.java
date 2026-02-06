package br.com.alura.adopet.api.service;

import br.com.alura.adopet.api.dto.AtualizacaoTutorDto;
import br.com.alura.adopet.api.dto.CadastroTutorDto;
import br.com.alura.adopet.api.exception.ValidacaoException;
import br.com.alura.adopet.api.model.Tutor;
import br.com.alura.adopet.api.repository.TutorRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class TutorServiceTest {

    @InjectMocks
    private TutorService tutorService;

    @Mock
    private TutorRepository repository;

    @Captor
    private ArgumentCaptor<Tutor> tutorCaptor;

    @Captor
    private ArgumentCaptor<AtualizacaoTutorDto> atualizacaoCaptor;

    @Mock
    private Tutor tutor;

    @Test
    void deveCadastrarTutorComSucesso() {
        CadastroTutorDto dto = new CadastroTutorDto("teste", "11999999999", "email@email.com");
        given(repository.existsByTelefoneOrEmail(dto.telefone(), dto.email())).willReturn(false);

        tutorService.cadastrar(dto);

        then(repository).should(times(1)).save(tutorCaptor.capture());
        Tutor tutor = tutorCaptor.getValue();
        assertEquals(dto.nome(), tutor.getNome());
        assertEquals(dto.telefone(), tutor.getTelefone());
        assertEquals(dto.email(), tutor.getEmail());
    }

    @Test
    void deveCadastrarTutorRetornarException() {
        CadastroTutorDto dto = new CadastroTutorDto("teste", "11999999999", "email@email.com");
        given(repository.existsByTelefoneOrEmail(dto.telefone(), dto.email())).willReturn(true);

        assertThrows(ValidacaoException.class, () -> tutorService.cadastrar(dto));
    }

    @Test
    void deveAtualizarTutorComSucesso() {
        AtualizacaoTutorDto dto = new AtualizacaoTutorDto(1L, "Teste", "11999999998", "email@email.com");
        given(repository.getReferenceById(dto.id())).willReturn(tutor);

        tutorService.atualizar(dto);

        then(tutor).should().atualizarDados(atualizacaoCaptor.capture());
        AtualizacaoTutorDto atualizacao = atualizacaoCaptor.getValue();
        assertEquals(dto.id(), atualizacao.id());
        assertEquals(dto.nome(), atualizacao.nome());
        assertEquals(dto.telefone(), atualizacao.telefone());
        assertEquals(dto.email(), atualizacao.email());
    }
}