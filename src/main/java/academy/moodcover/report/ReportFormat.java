package academy.moodcover.report;

public enum ReportFormat {
    JSON("json"),
    MARKDOWN("md"),
    TXT("txt"),
    HTML("html");

    private final String extension;

    ReportFormat(String ext) {
        this.extension = ext;
    }

    public static ReportFormat fromName(String format) {
        format = format.trim().toLowerCase();
        int dotIndex = format.lastIndexOf(".");
        String ext = (dotIndex == -1) ? format : format.substring(dotIndex + 1);

        return switch (ext) {
            case "json" -> JSON;
            case "md" -> MARKDOWN;
            case "txt" -> TXT;
            case "html" -> HTML;
            default -> throw new IllegalArgumentException("Неизвестный формат: " + ext);
        };
    }
}
