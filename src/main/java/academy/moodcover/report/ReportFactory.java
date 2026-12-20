package academy.moodcover.report;

import academy.moodcover.report.formatters.HtmlFormatter;
import academy.moodcover.report.formatters.JsonFormatter;
import academy.moodcover.report.formatters.MdFormatter;
import academy.moodcover.report.formatters.ReportHandler;
import academy.moodcover.report.formatters.TXTformatter;

public final class ReportFactory {
    private ReportFactory() {}

    public static ReportHandler toReport(ReportFormat format) {
        return switch (format) {
            case JSON -> new JsonFormatter();
            case MARKDOWN -> new MdFormatter();
            case TXT -> new TXTformatter();
            case HTML -> new HtmlFormatter();
        };
    }
}
