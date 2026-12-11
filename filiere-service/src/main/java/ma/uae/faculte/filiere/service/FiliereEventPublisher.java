package ma.uae.faculte.filiere.service;

import ma.uae.faculte.filiere.dto.FiliereEvent;
import ma.uae.faculte.filiere.entity.Filiere;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class FiliereEventPublisher {

    private final KafkaTemplate<String, FiliereEvent> kafkaTemplate;
    private final String topic;

    public FiliereEventPublisher(
            KafkaTemplate<String, FiliereEvent> kafkaTemplate,
            @Value("${app.kafka.topic.filieres}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void publish(String eventType, Filiere filiere) {
        FiliereEvent event = new FiliereEvent(
                eventType,
                filiere.getId(),
                filiere.getCode(),
                filiere.getNom(),
                filiere.getDescription(),
                Instant.now()
        );

        kafkaTemplate.send(topic, filiere.getCode(), event);
    }
}
