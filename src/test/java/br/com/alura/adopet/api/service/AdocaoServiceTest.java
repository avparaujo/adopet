package br.com.alura.adopet.api.service;

import br.com.alura.adopet.api.dto.AprovacaoAdocaoDto;
import br.com.alura.adopet.api.dto.ReprovacaoAdocaoDto;
import br.com.alura.adopet.api.dto.SolicitacaoAdocaoDto;
import br.com.alura.adopet.api.model.*;
import br.com.alura.adopet.api.repository.AdocaoRepository;
import br.com.alura.adopet.api.repository.PetRepository;
import br.com.alura.adopet.api.repository.TutorRepository;
import br.com.alura.adopet.api.validacoes.ValidacaoSolicitacaoAdocao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class AdocaoServiceTest {

    @InjectMocks
    private AdocaoService adocaoService;

    @Mock
    private AdocaoRepository repository;

    @Mock
    private PetRepository petRepository;

    @Mock
    private TutorRepository tutorRepository;

    @Mock
    private EmailService emailService;

    @Spy
    private List<ValidacaoSolicitacaoAdocao> validacoes = new ArrayList<>();

    @Mock
    private ValidacaoSolicitacaoAdocao validador1;

    @Mock
    private ValidacaoSolicitacaoAdocao validador2;

    private SolicitacaoAdocaoDto dto;

    @Mock
    private Adocao adocao;

    @Mock
    private Pet pet;

    @Mock
    private Tutor tutor;

    @Mock
    private Abrigo abrigo;

    @Captor
    private ArgumentCaptor<Adocao> adocaoCaptor;

    @Test
    @DisplayName("Verifica se está gravando adoção")
    void solicitacaoAdocaoCenario01() {
        this.dto = new SolicitacaoAdocaoDto(10L, 20L, "motivo teste");
        BDDMockito.given(petRepository.getReferenceById(dto.idPet())).willReturn(pet);
        BDDMockito.given(tutorRepository.getReferenceById(dto.idTutor())).willReturn(tutor);
        BDDMockito.given(pet.getAbrigo()).willReturn(abrigo);

        adocaoService.solicitar(dto);

        then(repository).should().save(adocaoCaptor.capture());
        Adocao adocaoSalva = adocaoCaptor.getValue();
        assertEquals(pet, adocaoSalva.getPet());
        assertEquals(tutor, adocaoSalva.getTutor());
        assertEquals(dto.motivo(), adocaoSalva.getMotivo());

    }

    @Test
    @DisplayName("Verifica se está validando adoção")
    void solicitacaoAdocaoCenario02() {
        this.dto = new SolicitacaoAdocaoDto(10L, 20L, "motivo teste");
        BDDMockito.given(petRepository.getReferenceById(dto.idPet())).willReturn(pet);
        BDDMockito.given(tutorRepository.getReferenceById(dto.idTutor())).willReturn(tutor);
        BDDMockito.given(pet.getAbrigo()).willReturn(abrigo);
        validacoes.add(validador1);
        validacoes.add(validador2);

        adocaoService.solicitar(dto);

        then(validador1).should().validar(dto);
        then(validador2).should().validar(dto);
    }

    @Test
    @DisplayName("verifica se está enviando email solicitacao da adoção")
    void solicitacaoAdocaoCenario03() {
        this.dto = new SolicitacaoAdocaoDto(10L, 20L, "motivo teste");
        BDDMockito.given(petRepository.getReferenceById(dto.idPet())).willReturn(pet);
        BDDMockito.given(tutorRepository.getReferenceById(dto.idTutor())).willReturn(tutor);
        BDDMockito.given(pet.getAbrigo()).willReturn(abrigo);
        BDDMockito.given(adocao.getPet()).willReturn(pet);

        adocaoService.solicitar(dto);

        then(emailService).should().enviarEmail(adocao.getPet().getAbrigo().getEmail(),
                "Solicitação de adoção",
                "Olá " +adocao.getPet().getAbrigo().getNome() +"!\n\nUma solicitação de adoção foi registrada hoje para o pet: " +adocao.getPet().getNome() +". \nFavor avaliar para aprovação ou reprovação.");

    }

    @Test
    @DisplayName("Aprovação de adoção")
    void aprovacaoAdocaoCenario04(){
        AprovacaoAdocaoDto aprovacaoAdocaoDto = new AprovacaoAdocaoDto(1L);
        BDDMockito.given(repository.getReferenceById(aprovacaoAdocaoDto.idAdocao())).willReturn(adocao);
        BDDMockito.given(adocao.getPet()).willReturn(pet);
        BDDMockito.given(adocao.getTutor()).willReturn(tutor);
        BDDMockito.given(adocao.getData()).willReturn(LocalDateTime.now());
        BDDMockito.given(pet.getAbrigo()).willReturn(abrigo);

        adocaoService.aprovar(aprovacaoAdocaoDto);

        then(adocao).should().marcarComoAprovada();

    }

    @Test
    @DisplayName("Envio de e-mail da aprovação de adoção")
    void aprovacaoAdocaoCenario05(){
        AprovacaoAdocaoDto aprovacaoAdocaoDto = new AprovacaoAdocaoDto(1L);
        BDDMockito.given(repository.getReferenceById(aprovacaoAdocaoDto.idAdocao())).willReturn(adocao);
        BDDMockito.given(adocao.getPet()).willReturn(pet);
        BDDMockito.given(adocao.getTutor()).willReturn(tutor);
        BDDMockito.given(adocao.getData()).willReturn(LocalDateTime.now());
        BDDMockito.given(pet.getAbrigo()).willReturn(abrigo);

        adocaoService.aprovar(aprovacaoAdocaoDto);

        then(emailService).should().enviarEmail(adocao.getPet().getAbrigo().getEmail(),
                "Adoção aprovada",
                "Parabéns " +adocao.getTutor().getNome() +"!\n\nSua adoção do pet " +adocao.getPet().getNome() +", solicitada em " +adocao.getData().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")) +", foi aprovada.\nFavor entrar em contato com o abrigo " +adocao.getPet().getAbrigo().getNome() +" para agendar a busca do seu pet.");


    }

    @Test
    @DisplayName("Reprovação da adoção")
    void reprovacaoAdocaoCenario06(){
        ReprovacaoAdocaoDto reprovacaoAdocaoDto = new ReprovacaoAdocaoDto(1L, "motivo teste");
        BDDMockito.given(repository.getReferenceById(reprovacaoAdocaoDto.idAdocao())).willReturn(adocao);
        BDDMockito.given(adocao.getPet()).willReturn(pet);
        BDDMockito.given(adocao.getTutor()).willReturn(tutor);
        BDDMockito.given(adocao.getData()).willReturn(LocalDateTime.now());
        BDDMockito.given(pet.getAbrigo()).willReturn(abrigo);

        adocaoService.reprovar(reprovacaoAdocaoDto);

        then(adocao).should().marcarComoReprovada(reprovacaoAdocaoDto.justificativa());

    }

    @Test
    @DisplayName("Envio de e-mail da reprovação de adoção")
    void reprovacaoAdocaoCenario07(){
        ReprovacaoAdocaoDto reprovacaoAdocaoDto = new ReprovacaoAdocaoDto(1L, "motivo teste");
        BDDMockito.given(repository.getReferenceById(reprovacaoAdocaoDto.idAdocao())).willReturn(adocao);
        BDDMockito.given(adocao.getPet()).willReturn(pet);
        BDDMockito.given(adocao.getTutor()).willReturn(tutor);
        BDDMockito.given(adocao.getData()).willReturn(LocalDateTime.now());
        BDDMockito.given(pet.getAbrigo()).willReturn(abrigo);

        adocaoService.reprovar(reprovacaoAdocaoDto);

        then(emailService).should().enviarEmail(
                adocao.getPet().getAbrigo().getEmail(),
                "Solicitação de adoção",
                "Olá " +adocao.getTutor().getNome() +"!\n\nInfelizmente sua adoção do pet " +adocao.getPet().getNome() +", solicitada em " +adocao.getData().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")) +", foi reprovada pelo abrigo " +adocao.getPet().getAbrigo().getNome() +" com a seguinte justificativa: " +adocao.getJustificativaStatus());
    }

}