package java4.practice7;

import java.util.Objects;

public class CatalogImportException extends Exception {
    private final CatalogImporter.ImportReport report;

    public CatalogImportException(CatalogImporter.ImportReport report) {
        super("Импорт отклонён, ошибок: " + Objects.requireNonNull(report, "report").errors().size());
        this.report = report;
    }

    public CatalogImporter.ImportReport report() {
        return report;
    }
}
