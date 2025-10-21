package by.froleod.rsocketserver;

import by.froleod.rsocketserver.controller.SupportController;
import by.froleod.rsocketserver.service.SupportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class SupportControllerTest {

    private SupportService supportService;
    private SupportController controller;

    @BeforeEach
    void setUp() {
        supportService = Mockito.mock(SupportService.class);
        controller = new SupportController(supportService);
    }

    @Test
    void ask_withKasko_returnsProperResponse_andSavesQuestion() {
        when(supportService.saveQuestion(anyString(), anyString())).thenReturn(Mono.empty());

        Mono<String> result = controller.ask("Расскажите про КАСКО");

        StepVerifier.create(result)
                .expectNext("КАСКО покрывает ущерб при ДТП, угоне, стихийных бедствиях.")
                .verifyComplete();

        verify(supportService, times(1)).saveQuestion("Расскажите про КАСКО", "KASKO");
    }

    @Test
    void ask_withOsago_returnsProperResponse_andSavesQuestion() {
        when(supportService.saveQuestion(anyString(), anyString())).thenReturn(Mono.empty());

        Mono<String> result = controller.ask("Что такое ОСАГО?");

        StepVerifier.create(result)
                .expectNext("ОСАГО — обязательная страховка, покрывает ущерб другим участникам ДТП.")
                .verifyComplete();

        verify(supportService, times(1)).saveQuestion("Что такое ОСАГО?", "OSAGO");
    }

    @Test
    void ask_withUnknown_returnsClarification_andSavesQuestion() {
        when(supportService.saveQuestion(anyString(), anyString())).thenReturn(Mono.empty());

        Mono<String> result = controller.ask("Привет, как дела?");

        StepVerifier.create(result)
                .expectNext("Уточните, КАСКО или ОСАГО?")
                .verifyComplete();

        verify(supportService, times(1)).saveQuestion("Привет, как дела?", "OTHER");
    }

    @Test
    void faq_returnsFilteredUppercaseFaqs() {
        StepVerifier.create(controller.faq())
                .expectNext("ЧТО ТАКОЕ ОСАГО?")
                .expectNext("ЧТО ТАКОЕ КАСКО?")
                .verifyComplete();
    }
}
