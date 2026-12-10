package fr.rawz06.rslfrancobot.engine.usecases.franco;

import fr.rawz06.rslfrancobot.engine.domain.entities.SeedRequest;
import fr.rawz06.rslfrancobot.engine.domain.entities.SeedResult;
import fr.rawz06.rslfrancobot.engine.domain.entities.SettingsFile;
import fr.rawz06.rslfrancobot.engine.domain.ports.RandomizerApi;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Use Case: Generates a seed in Franco mode.
 * Sends parameters directly to external API as query parameters.
 * No local validation or settings transformation needed.
 */
@Component
public class GenerateFrancoSeedUseCase {

    private final RandomizerApi randomizerApi;

    public GenerateFrancoSeedUseCase(RandomizerApi randomizerApi) {
        this.randomizerApi = randomizerApi;
    }

    /**
     * Generates a Franco seed by sending settings directly to external API.
     * Settings are passed as query parameters.
     */
    public SeedResult execute(SeedRequest request) throws GenerationException {
        try {
            Map<String, Object> settings = new HashMap<>(request.userSettings());
            SettingsFile settingsFile = new SettingsFile(settings);
            return randomizerApi.generateSeed(request.mode(), settingsFile);
        } catch (RandomizerApi.RandomizerApiException e) {
            throw new GenerationException("Error during Franco seed generation", e);
        }
    }

    public static class GenerationException extends Exception {
        public GenerationException(String message) {
            super(message);
        }

        public GenerationException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
