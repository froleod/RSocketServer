package by.froleod.rsocketserver.controller;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;

@Controller
public class SupportController {

    // Request-Response
    @MessageMapping("ask")
    public Mono<String> ask(String question) {
        if (question.toLowerCase().contains("каско")) {
            return Mono.just("КАСКО покрывает ущерб при ДТП, угоне, стихийных бедствиях.");
        } else if (question.toLowerCase().contains("осаго")) {
            return Mono.just("ОСАГО — обязательная страховка, покрывает ущерб другим участникам ДТП.");
        } else {
            return Mono.just("Уточните, КАСКО или ОСАГО?");
        }
    }

    // Fire-and-Forget
    @MessageMapping("log")
    public Mono<Void> log(String message) {
        System.out.println("[ЛОГ]: " + message);
        return Mono.empty();
    }

    // Request-Stream
    @MessageMapping("faq")
    public Flux<String> faq() {
        List<String> faqs = List.of(
                "Что такое ОСАГО?",
                "Что такое КАСКО?",
                "Какие документы нужны для оформления?",
                "Как подать заявление о страховом случае?"
        );
        return Flux.fromIterable(faqs).delayElements(Duration.ofSeconds(1));
    }

    // Channel (чат клиент - сервер)
    @MessageMapping("chat")
    public Flux<String> chat(Flux<String> messages) {
        return messages.map(msg -> "Оператор: мы получили ваше сообщение: " + msg);
    }
}

