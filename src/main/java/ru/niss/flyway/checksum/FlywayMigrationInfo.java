package ru.niss.flyway.checksum;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import ru.niss.flyway.checksum.calc.FlywayChecksumCalculator;

import java.io.File;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Flyway migration file data.
 *
 * @author Niss
 */
public class FlywayMigrationInfo {

    private final File file;

    private final String version;

    private final String description;

    private final int checksum;

    public FlywayMigrationInfo(@NotNull File file) {
        this.file = file;
        this.checksum = FlywayChecksumCalculator.calculateChecksum(file);

        // Format: V<version>__<description>.sql
        final String fileName = file.getName();

        final Pattern pattern = Pattern.compile(
                "^V(?<version>[0-9]+(?:[._][0-9]+)*)__(?<description>.*?)\\.(sql|java)$",
                Pattern.CASE_INSENSITIVE);
        final Matcher matcher = pattern.matcher(fileName);

        if (matcher.matches()) {
            this.version = matcher.group("version");
            this.description = matcher.group("description").replace("_", " ").trim();
        } else {
            this.version = null;
            this.description = null;
        }
    }

    @Nullable
    public String getVersion() {
        return version;
    }

    @Nullable
    public String getDescription() {
        return description;
    }

    public int getChecksum() {
        return checksum;
    }

    public String getHexChecksum() {
        return String.format("%08x", checksum);
    }

    public String getDecimalChecksum() {
        return String.valueOf(checksum);
    }

    @NotNull
    public File getFile() {
        return file;
    }

    public String getFileName() {
        return file.getName();
    }

    public boolean isValidMigration() {
        return version != null && checksum != 0;
    }

    public String getUpdateSql() {
        if (version == null || checksum == 0) {
            return "-- Cannot generate SQL: Invalid migration file";
        }

        return String.format("""
                        UPDATE flyway_schema_history
                        SET checksum = %s
                        WHERE version = '%s';
                        """,
                getDecimalChecksum(),
                version
        );
    }

}
