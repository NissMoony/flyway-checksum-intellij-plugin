package ru.niss.flyway.checksum.calc;

import com.intellij.openapi.diagnostic.Logger;
import org.jetbrains.annotations.NotNull;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.CRC32;

/**
 * Flyway migration file checksum calculator.
 *
 * @author Niss
 */
public class FlywayChecksumCalculator {

    private static final Logger LOG = Logger.getInstance(FlywayChecksumCalculator.class);

    /**
     * Calculating checksum for Flyway migration file.
     *
     * @param file migration file
     */
    public static int calculateChecksum(@NotNull final File file) {
        final CRC32 crc32 = new CRC32();

        try (final var fileReader = new FileReader(file);
             final var bufferedReader = new BufferedReader(fileReader, 4096);) {
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                line = BomFilter.filterBomFromString(line);

                do {
                    crc32.update(StringUtils.trimLineBreak(line).getBytes(StandardCharsets.UTF_8));
                } while ((line = bufferedReader.readLine()) != null);

            }
        } catch (final IOException e) {
            LOG.error(String.format("Error while trying to read file %s: %s", file.getAbsoluteFile(), e.getMessage()),
                    e);
            return 0;
        }

        return (int) crc32.getValue();
    }

}
