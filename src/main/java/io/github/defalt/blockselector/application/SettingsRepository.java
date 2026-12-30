package io.github.defalt.blockselector.application;

import io.github.defalt.blockselector.domain.OutlineSettings;

import java.io.IOException;
import java.util.Optional;

public interface SettingsRepository {
    Optional<OutlineSettings> load() throws IOException;

    void save(OutlineSettings settings) throws IOException;
}
