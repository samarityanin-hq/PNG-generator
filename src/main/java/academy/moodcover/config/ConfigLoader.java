package academy.moodcover.config;

import academy.moodcover.config.exceptions.ConfigLoadException;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Загрузчик json конфигурации
public final class ConfigLoader {
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
            .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT);
    private static final Logger LOG = LoggerFactory.getLogger(ConfigLoader.class);

    private ConfigLoader() {}

    public static RawConfig loadPreset(Preset preset) {
        String path = preset.getResourcePath();
        try (InputStream input = ConfigLoader.class.getResourceAsStream(path)) {
            if (input == null) {
                throw new FileNotFoundException(path);
            }

            return MAPPER.readValue(input, RawConfig.class);
        } catch (IOException e) {
            throw new ConfigLoadException("Ошибка загрузки пресета " + path + ": " + e.getMessage(), e);
        }
    }

    public static RawConfig loadConfig(Path path) {
        if (path == null) {
            throw new IllegalArgumentException("Путь к конфигурации не должен быть пустым");
        }

        try {
            File file = path.toFile();

            RawConfig config = MAPPER.readValue(file, RawConfig.class);
            if (config == null) {
                throw new ConfigLoadException("Ожидается JSON-объект конфигурации");
            }

            LOG.debug("Конфигурация успешно загружена");
            return config;

        } catch (InvalidPathException e) {
            throw new ConfigLoadException("Передан некорректный формат пути: " + e.getInput(), e);
        } catch (FileNotFoundException e) {
            throw new ConfigLoadException("Файл не найден; путь: " + path.toAbsolutePath(), e);
        } catch (JsonMappingException | JsonParseException e) {
            throw new ConfigLoadException("Json файл имеет неверный формат: " + e.getOriginalMessage(), e);
        } catch (IOException e) {
            throw new ConfigLoadException("Ошибка чтения файла: " + e.getMessage(), e);
        }
    }
}
