package academy.moodcover.report.formatters;

import academy.moodcover.benchmark.BenchmarkResult;
import java.util.Comparator;
import java.util.Locale;
import org.jspecify.annotations.NonNull;

public final class HtmlFormatter implements ReportHandler {
    @Override
    public String render(BenchmarkResult result) {
        ReportData data = ReportData.from(result);
        var best = data.results().stream()
                .min(Comparator.comparingDouble(ReportData.Row::timeMs))
                .orElseThrow();
        StringBuilder rows = getRows(data, best);
        return String.format(
                Locale.ROOT, """
                <!doctype html>
                <html lang="ru">
                <meta charset="utf-8">
                <meta name="viewport" content="width=device-width, initial-scale=1">
                <title>Mood Cover · Скорость рендера</title>
                <style>
                  body {margin:auto;max-width:760px;padding:5vh 4vw;background:#10131c;color:#edf0fa;
                        font:16px/1.5 system-ui,sans-serif;font-variant-numeric:tabular-nums}
                  header {color:#b1a3ff;letter-spacing:.14em;font-size:.8rem;font-weight:700}
                  h1 {font-size:clamp(1.7rem,5vw,2.7rem);margin:.3em 0}
                  strong {color:#6be4c4;font-size:1.6rem}
                  table {border-collapse:collapse;width:100%%;background:#191e2c;margin:2rem 0}
                  th,td {padding:.8rem;text-align:right;border-bottom:1px solid #30364a}
                  th:first-child {text-align:left}
                  thead,dt {color:#b9c1d6;font-size:.9rem}
                  .best {background:#143631;color:#6be4c4}
                  meter {width:clamp(3rem,20vw,14rem);margin-right:.6em;vertical-align:middle}
                  dl {display:grid;grid-template-columns:auto 1fr;gap:.6rem 1rem}
                  dd {margin:0;overflow-wrap:anywhere;font-family:monospace}
                  @media(max-width:500px) {th,td {padding:.55rem .3rem} meter {display:none}}
                </style>
                <main>
                  <header>MOOD COVER / BENCHMARK</header>
                  <h1>Скорость рендера</h1>
                  <p><strong>%.2f×</strong> · Лучшее ускорение относительно одного потока</p>
                  <table>
                    <thead><tr><th>Потоки</th><th>Время, мс</th><th>Ускорение</th></tr></thead>
                    <tbody>%s</tbody>
                  </table>
                  <dl>
                    <dt>Конфигурация</dt><dd>%s</dd>
                    <dt>Seed</dt><dd>%d</dd>
                    <dt>PNG</dt><dd>%s</dd>
                  </dl>
                </main>
                </html>
                """, best.speedup(), rows, escape(data.config()), data.seed(), escape(data.pngPath()));
    }

    private static @NonNull StringBuilder getRows(ReportData data, ReportData.Row best) {
        StringBuilder rows = new StringBuilder();
        for (var row : data.results()) {
            rows.append(String.format(
                    Locale.ROOT,
                    """
                    <tr class="%s">
                      <th scope="row">%d</th><td>%.3f</td>
                      <td><meter min="0" max="%f" value="%f"></meter> %.2f×</td>
                    </tr>
                    """,
                    row.equals(best) ? "best" : "",
                    row.threads(),
                    row.timeMs(),
                    best.speedup(),
                    row.speedup(),
                    row.speedup()));
        }
        return rows;
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
