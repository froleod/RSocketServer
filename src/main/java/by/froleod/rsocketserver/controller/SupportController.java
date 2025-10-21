package by.froleod.rsocketserver.controller;

import by.froleod.rsocketserver.model.Question;
import by.froleod.rsocketserver.repository.QuestionRepository;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;

@Controller
public class SupportController {

    private final QuestionRepository questionRepository;

    public SupportController(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    // Request-Response: сохраняем вопрос и возвращаем ответ
    @MessageMapping("ask")
    public Mono<String> ask(String question) {
        String lower = question.toLowerCase();
        String type = lower.contains("каско") ? "KASKO" : lower.contains("осаго") ? "OSAGO" : "OTHER";

        // Сохраняем в БД асинхронно через Reactor
        return Mono.fromCallable(() -> {
                    Question q = new Question();
                    q.setText(question);
                    q.setType(type);
                    return questionRepository.save(q);
                })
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

    // Fire-and-Forget: логируем и сохраняем
    @MessageMapping("log")
    public Mono<Void> log(String message) {
        return Mono.fromRunnable(() -> {
                    System.out.println("[ЛОГ]: " + message);
                    Question logEntry = new Question();
                    logEntry.setText(message);
                    logEntry.setType("LOG");
                    questionRepository.save(logEntry);
                })
                .then()
                .doOnTerminate(() -> System.out.println("Поток Fire-and-Forget завершён"));
    }

    // Request-Stream: возвращаем FAQ с задержкой и преобразованием
    @MessageMapping("faq")
    public Flux<String> faq() {
        List<String> faqs = List.of(
                "Что такое ОСАГО?",
                "Что такое КАСКО?",
                "Какие документы нужны для оформления?",
                "Как подать заявление о страховом случае?"
        );

        return Flux.fromIterable(faqs)
                .map(String::toUpperCase) // оператор преобразования
                .filter(q -> q.contains("ОСАГО") || q.contains("КАСКО")) // фильтрация
                .delayElements(Duration.ofSeconds(1))
                .doOnNext(q -> System.out.println("Отправлено: " + q))
                .doOnComplete(() -> System.out.println("Поток FAQ завершён"));
    }

    // Channel: чат с преобразованием и сохранением
    @MessageMapping("chat")
    public Flux<String> chat(Flux<String> messages) {
        return messages
                .map(msg -> msg.replaceAll("[^a-zA-Zа-яА-Я0-9\\s]", "")) // очистка
                .filter(msg -> msg.length() > 3) // фильтрация коротких
                .map(msg -> {
                    Question q = new Question();
                    q.setText(msg);
                    q.setType("CHAT");
                    questionRepository.save(q);
                    return "Оператор: мы получили ваше сообщение: '" + msg + "'";
                })
                .doOnTerminate(() -> System.out.println("Поток Channel завершён"));
    }
}