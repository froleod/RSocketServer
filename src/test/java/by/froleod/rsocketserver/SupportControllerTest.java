package by.froleod.rsocketserver;

import by.froleod.rsocketserver.model.Question;
import by.froleod.rsocketserver.repository.QuestionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.messaging.rsocket.RSocketRequester;
import org.springframework.test.context.TestPropertySource;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.time.Duration;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@SpringBootTest
@Import(TestConfig.class)
@TestPropertySource(properties = {
        "spring.rsocket.server.port=7001",
        "server.port=0",
        "spring.main.allow-bean-definition-overriding=true"
})
@AutoConfigureWebTestClient
public class SupportControllerTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private RSocketRequester.Builder rsocketRequesterBuilder;

    private RSocketRequester rsocketRequester;

    private by.froleod.rsocketserver.repository.QuestionRepository questionRepositoryMock;

    @BeforeEach
    void setup() {

        this.questionRepositoryMock = TestConfig.QUESTION_REPOSITORY_MOCK;
        this.rsocketRequester = rsocketRequesterBuilder
                .connectTcp("localhost", 7001)
                .block();
    }

    @Test
    void shouldHandleAsk_RequestResponse() {
        when(questionRepositoryMock.save(any(Question.class)))
                .thenAnswer(invocation -> {
                    Question q = invocation.getArgument(0);
                    q.setId(1L);
                    return q;
                });

        var response = rsocketRequester
                .route("ask")
                .data("Что такое каско?")
                .retrieveMono(String.class);

        StepVerifier.create(response)
                .expectNext("КАСКО покрывает ущерб при ДТП, угоне, стихийных бедствиях.")
                .expectComplete()
                .verify(Duration.ofSeconds(5));

        verify(questionRepositoryMock).save(argThat(q ->
                "Что такое каско?".equals(q.getText()) && "KASKO".equals(q.getType())
        ));
    }

    @Test
    void shouldHandleLog_FireAndForget() {
        var result = rsocketRequester
                .route("log")
                .data("Ошибка подключения")
                .send();

        StepVerifier.create(result)
                .verifyComplete();

        verify(questionRepositoryMock).save(argThat(q ->
                "Ошибка подключения".equals(q.getText()) && "LOG".equals(q.getType())
        ));
    }

    @Test
    void shouldHandleFaq_RequestStream() {
        var stream = rsocketRequester
                .route("faq")
                .retrieveFlux(String.class);

        StepVerifier.create(stream)
                .expectNext("ЧТО ТАКОЕ ОСАГО?")
                .expectNext("ЧТО ТАКОЕ КАСКО?")
                .expectNext("КАК ПОДАТЬ ЗАЯВЛЕНИЕ О СТРАХОВОМ СЛУЧАЕ?")
                .expectComplete()
                .verify(Duration.ofSeconds(5));
    }

    @Test
    void shouldHandleChat_Channel() {
        var messages = Flux.just("Привет!", "Короткое", "Как оформить ОСАГО?")
                .delayElements(Duration.ofMillis(100));

        var responses = rsocketRequester
                .route("chat")
                .data(messages)
                .retrieveFlux(String.class);

        StepVerifier.create(responses)
                .expectNext("Оператор: мы получили ваше сообщение: 'Привет'")
                .expectNext("Оператор: мы получили ваше сообщение: 'Как оформить ОСАГО'")
                .expectComplete()
                .verify(Duration.ofSeconds(3));

        verify(questionRepositoryMock, times(2)).save(any(Question.class));
    }
}