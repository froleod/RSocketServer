package by.froleod.rsocketserver.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "questions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String text;

    @Column(nullable = false)
    private String type; // "OSAGO", "KASKO", "OTHER"

    @Column(nullable = false)
    private LocalDateTime timestamp = LocalDateTime.now();
}
