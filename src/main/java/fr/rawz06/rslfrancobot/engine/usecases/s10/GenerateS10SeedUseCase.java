package fr.rawz06.rslfrancobot.engine.usecases.s10;

import fr.rawz06.rslfrancobot.engine.domain.entities.*;
import fr.rawz06.rslfrancobot.engine.domain.ports.PresetRepository;
import fr.rawz06.rslfrancobot.engine.domain.ports.RandomizerApi;
import org.springframework.stereotype.Component;

/**
 * Use Case: Generates a seed in S10 mode.
 * Uses fixed settings from s10.json - no user configuration.
 */
@Component
public class GenerateS10SeedUseCase {

    private final PresetRepository presetRepository;
    private final RandomizerApi randomizerApi;

    public GenerateS10SeedUseCase(
            PresetRepository presetRepository,
            RandomizerApi randomizerApi
    ) {
        this.presetRepository = presetRepository;
        this.randomizerApi = randomizerApi;
    }

    public SeedResult execute(SeedRequest request) throws GenerationException {
        // 1. Retrieve S10 preset (contains fixed settings from s10.json)
        Preset s10Preset = presetRepository.getPreset("s10")
                .orElseThrow(() -> new GenerationException("S10 preset not found"));

        // 2. Create SettingsFile from preset's base settings (already complete)
        SettingsFile settings = new SettingsFile(s10Preset.baseSettings());

        // 3. Generate seed via API
        try {
            return randomizerApi.generateSeed(request.mode(), settings);
        } catch (RandomizerApi.RandomizerApiException e) {
            throw new GenerationException("Error during seed generation", e);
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
