package by.froleod.rsocketserver;

import by.froleod.rsocketserver.repository.QuestionRepository;
import org.mockito.Mockito;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;


@Configuration
public class TestConfig {

    public static final QuestionRepository QUESTION_REPOSITORY_MOCK = Mockito.mock(QuestionRepository.class);

    @Bean
    @Primary
    public QuestionRepository questionRepository() {
        return QUESTION_REPOSITORY_MOCK;
    }
}