package io.github.defalt.blockselector.application;

import io.github.defalt.blockselector.domain.OutlineSettings;

import java.io.IOException;

public final class ManageSettings {
    private final SettingsRepository repository;
    private OutlineSettings current = OutlineSettings.DEFAULTS;

    public ManageSettings(SettingsRepository repository) {
        this.repository = repository;
    }

    public void load() throws IOException {
        var saved = repository.load();
        if (saved.isPresent()) {
            current = saved.get();
        } else {
            save(OutlineSettings.DEFAULTS);
        }
    }

    public OutlineSettings current() {
        return current;
    }

    public void save(OutlineSettings settings) throws IOException {
        repository.save(settings);
        current = settings;
    }

}
