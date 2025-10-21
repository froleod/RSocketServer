package by.froleod.rsocketserver.controller;

import by.froleod.rsocketserver.service.SupportService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;

@Controller
public class SupportController {

    private final SupportService supportService;

    public SupportController(SupportService supportService) {
        this.supportService = supportService;
    }

    @MessageMapping("ask")
    public Mono<String> ask(String question) {
        String lower = question.toLowerCase();
        String type = lower.contains("каско") ? "KASKO" : lower.contains("осаго") ? "OSAGO" : "OTHER";

        return supportService.saveQuestion(question, type)
                .then(Mono.defer(() -> {
                    if (type.equals("KASKO")) {
                        return Mono.just("КАСКО покрывает ущерб при ДТП, угоне, стихийных бедствиях.");
                    } else if (type.equals("OSAGO")) {
                        return Mono.just("ОСАГО — обязательная страховка, покрывает ущерб другим участникам ДТП.");
                    } else {
                        return Mono.just("Уточните, КАСКО или ОСАГО?");
                    }
                }))
                .doOnTerminate(() -> System.out.println("Поток Request-Response завершён"));
    }

    @MessageMapping("faq")
    public Flux<String> faq() {
        List<String> faqs = List.of(
                "Что такое ОСАГО?",
                "Что такое КАСКО?",
                "Какие документы нужны для оформления?",
                "Как подать заявление о страховом случае?"
        );

        return Flux.fromIterable(faqs)
                .map(String::toUpperCase)
                .filter(q -> q.contains("ОСАГО") || q.contains("КАСКО"))
                .delayElements(Duration.ofMillis(100)); // для тестов ускорим
    }
}
