package br.com.alura.adopet.api.validacoes;

import br.com.alura.adopet.api.dto.SolicitacaoAdocaoDto;
import br.com.alura.adopet.api.exception.ValidacaoException;
import br.com.alura.adopet.api.model.StatusAdocao;
import br.com.alura.adopet.api.repository.AdocaoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.BDDMockito;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ValidacaoTutorComLimiteDeAdocoesTest {

    @InjectMocks
    private ValidacaoTutorComLimiteDeAdocoes validacao;

    @Mock
    private AdocaoRepository adocaoRepository;

    @Mock
    private SolicitacaoAdocaoDto dto;

    @Test
    @DisplayName("Tutor não atingiu o limite de adoções - 0 adoções")
    void validacaoLimiteDeAdocoesTutorCenario01(){
        BDDMockito.given(adocaoRepository.countByTutorIdAndStatus(dto.idTutor(), StatusAdocao.APROVADO)).willReturn(0);

        assertDoesNotThrow(() -> validacao.validar(dto));

    }

    @Test
    @DisplayName("Tutor não atingiu o limite de adoções - 4 adoções")
    void validacaoLimiteDeAdocoesTutorCenario02(){
        BDDMockito.given(adocaoRepository.countByTutorIdAndStatus(dto.idTutor(), StatusAdocao.APROVADO)).willReturn(4);

        assertDoesNotThrow(() -> validacao.validar(dto));

    }

    @Test
    @DisplayName("Tutor atingiu o limite de adoções - 5 adoções")
    void validacaoLimiteDeAdocoesTutorCenario03(){
        BDDMockito.given(adocaoRepository.countByTutorIdAndStatus(dto.idTutor(), StatusAdocao.APROVADO)).willReturn(5);

        assertThrows(ValidacaoException.class, () -> validacao.validar(dto));

    }

}