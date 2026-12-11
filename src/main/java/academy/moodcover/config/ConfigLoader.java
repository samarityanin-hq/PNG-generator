package academy.moodcover.config;

import academy.moodcover.config.exceptions.ConfigLoadException;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Загрузчик json конфигурации
public final class ConfigLoader {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final Logger LOG = LoggerFactory.getLogger(ConfigLoader.class);

    private ConfigLoader() {}

    public static RawConfig loadConfig(Path path) {
        if (path == null) {
            throw new IllegalArgumentException("Путь к конфигурации не должен быть пустым");
        }

        try {
            File file = path.toFile();

            RawConfig config = MAPPER.readValue(file, RawConfig.class);
            ConfigValidator.validate(config);

            LOG.info("Конфигурация успешно загружена");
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
