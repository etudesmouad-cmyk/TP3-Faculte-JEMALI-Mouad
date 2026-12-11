package ma.uae.faculte.etudiant.messaging;

import ma.uae.faculte.etudiant.dto.FiliereEvent;
import ma.uae.faculte.etudiant.entity.FiliereProjection;
import ma.uae.faculte.etudiant.repository.FiliereProjectionRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class FiliereEventListener {

    private static final Logger log =
            LoggerFactory.getLogger(FiliereEventListener.class);

    private final FiliereProjectionRepository repository;

    public FiliereEventListener(FiliereProjectionRepository repository) {
        this.repository = repository;
    }

    @KafkaListener(
            topics = "${app.kafka.topic.filieres}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consume(FiliereEvent event) {

        if (event == null || event.code() == null
                || event.code().isBlank()) {
            log.warn("Evenement filiere ignore : donnees invalides");
            return;
        }

        FiliereProjection projection = repository.findById(event.code())
                .orElseGet(FiliereProjection::new);

        Instant eventDate = event.occurredAt() != null
                ? event.occurredAt()
                : Instant.now();

        if (projection.getLastEventAt() != null
                && eventDate.isBefore(projection.getLastEventAt())) {
            log.warn("Evenement ancien ignore pour la filiere {}",
                    event.code());
            return;
        }

        projection.setCode(event.code());
        projection.setFiliereId(event.filiereId());
        projection.setNom(event.nom());
        projection.setDescription(event.description());
        projection.setLastEventAt(eventDate);

        switch (event.eventType()) {
            case "FILIERE_CREATED", "FILIERE_UPDATED" ->
                    projection.setActive(true);

            case "FILIERE_DELETED" ->
                    projection.setActive(false);

            default -> {
                log.warn("Type evenement inconnu : {}",
                        event.eventType());
                return;
            }
        }

        repository.save(projection);

        log.info("Evenement {} traite pour la filiere {}",
                event.eventType(), event.code());
    }
}
