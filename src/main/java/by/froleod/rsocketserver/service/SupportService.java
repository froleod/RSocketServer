package by.froleod.rsocketserver.service;

import by.froleod.rsocketserver.model.Question;
import by.froleod.rsocketserver.repository.QuestionRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class SupportService {

    private final QuestionRepository questionRepository;

    public SupportService(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    public Mono<Void> saveQuestion(String text, String type) {
        return Mono.fromRunnable(() -> {
            Question q = new Question();
            q.setText(text);
            q.setType(type);
            questionRepository.save(q);
        }).then();
    }
}
