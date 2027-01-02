
package group23.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import io.cucumber.plugin.ConcurrentEventListener;
import io.cucumber.plugin.event.EventPublisher;
import io.cucumber.plugin.event.Status;
import io.cucumber.plugin.event.TestCaseFinished;
import io.cucumber.plugin.event.TestRunFinished;

public class MemberSummary implements ConcurrentEventListener {

    private static final Map<String, String> MEMBERS = Map.of(
            "@M1", "224038C",
            "@M2", "224171C",
            "@M3", "224113D",
            "@M4", "224245H",
            "@M5", "224045U",
            "@M6", "224087A"
    );

    private static class ScenarioRecord {
        String name;
        String status;
        String failureReason;
        List<String> bugs;

        ScenarioRecord(String name, String status,
                       String failureReason, List<String> bugs) {
            this.name = name;
            this.status = status;
            this.failureReason = failureReason;
            this.bugs = bugs;
        }
    }

    private static class Result {
        int total, passed, failed, other;
        final Set<String> bugs = new TreeSet<>();
        final List<String> failedCases = new ArrayList<>();
        final List<ScenarioRecord> scenarios = new ArrayList<>();
    }

    private final Map<String, Result> results = new TreeMap<>();

    public MemberSummary() {
        // Create an entry for all six members, even if no tests run.
        MEMBERS.keySet().forEach(module ->
                results.put(module, new Result()));
    }

    @Override
    public void setEventPublisher(EventPublisher publisher) {
        publisher.registerHandlerFor(
                TestCaseFinished.class, this::testFinished);

        publisher.registerHandlerFor(
                TestRunFinished.class, event -> generateReports());
    }

    private synchronized void testFinished(TestCaseFinished event) {

        List<String> tags = event.getTestCase().getTags();

        String module = tags.stream()
                .filter(MEMBERS::containsKey)
                .findFirst()
                .orElse(null);

        if (module == null) {
            return;
        }

        Result r = results.get(module);
        r.total++;

        Status status = event.getResult().getStatus();

        String statusText;
        String failureReason = "";

        List<String> bugs = tags.stream()
                .filter(t -> t.startsWith("@BUG-"))
                .map(t -> t.substring(1))
                .toList();

        if (status == Status.PASSED) {
            r.passed++;
            statusText = "PASSED";

        } else if (status == Status.FAILED) {
            r.failed++;
            statusText = "FAILED";

            r.bugs.addAll(bugs);

            Throwable error = event.getResult().getError();

            if (error != null) {
                failureReason = error.getMessage();

                if (failureReason == null || failureReason.isBlank()) {
                    failureReason = error.getClass().getName();
                }
            } else {
                failureReason = "Test failed. No error message available.";
            }

            String id = event.getTestCase().getName().split(" ")[0];

            r.failedCases.add(id + " -> " +
                    (bugs.isEmpty()
                            ? "no bug linked, please check"
                            : String.join(", ", bugs)));

        } else {
            r.other++;
            statusText = status.name();
        }

        r.scenarios.add(new ScenarioRecord(
                event.getTestCase().getName(),
                statusText,
                failureReason,
                bugs
        ));
    }

    private synchronized void generateReports() {

        printSummary();

        for (String module : MEMBERS.keySet()) {
            generateHtmlReport(module, results.get(module));
        }
    }

    private void printSummary() {

        StringBuilder out = new StringBuilder(
                "\n================ SUMMARY BY MEMBER ================\n");

        out.append(String.format(
                "%-9s %-6s %6s %7s %7s %6s %5s%n",
                "Member", "Module", "Tests",
                "Passed", "Failed", "Other", "Bugs"));

        results.forEach((module, r) ->
                out.append(String.format(
                        "%-9s %-6s %6d %7d %7d %6d %5d%n",
                        MEMBERS.get(module),
                        module.substring(1),
                        r.total, r.passed, r.failed,
                        r.other, r.bugs.size()
                ))
        );

        results.forEach((module, r) -> {
            if (r.failedCases.isEmpty()) return;

            out.append(String.format(
                    "%nFailed test cases of %s (%s)%n",
                    MEMBERS.get(module), module.substring(1)));

            r.failedCases.stream().sorted().forEach(line ->
                    out.append("  ").append(line).append('\n'));
        });

        out.append("===================================================\n");

        System.out.println(out);

        try {
            Files.createDirectories(Path.of("target"));
            Files.writeString(
                    Path.of("target", "summary.txt"), out.toString());

        } catch (IOException e) {
            System.out.println(
                    "Could not write summary.txt: " + e.getMessage());
        }
    }

    private void generateHtmlReport(String module, Result r) {

        String member = MEMBERS.get(module);

        StringBuilder html = new StringBuilder();

        html.append("""
                <!DOCTYPE html>
                <html>
                <head>
                <meta charset="UTF-8">
                <title>Member Test Report</title>
                <style>
                    body {
                        font-family: Arial, sans-serif;
                        margin: 30px;
                        background: #f5f7fa;
                    }
                    h1 { color: #263445; }
                    .summary {
                        display: flex;
                        gap: 15px;
                        margin: 20px 0;
                        flex-wrap: wrap;
                    }
                    .card {
                        background: white;
                        padding: 18px;
                        border-radius: 8px;
                        min-width: 100px;
                    }
                    table {
                        width: 100%;
                        border-collapse: collapse;
                        background: white;
                    }
                    th, td {
                        padding: 12px;
                        border: 1px solid #ddd;
                        text-align: left;
                    }
                    th { background: #263445; color: white; }
                    .PASSED { color: green; font-weight: bold; }
                    .FAILED { color: red; font-weight: bold; }
                    .error { color: #b00020; white-space: pre-wrap; }
                </style>
                </head>
                <body>
                """);

        html.append("<h1>")
                .append(escape(module.substring(1)))
                .append(" Test Report</h1>");

        html.append("<p><b>Member ID:</b> ")
                .append(escape(member))
                .append("</p>");

        html.append("""
                <div class="summary">
                """);

        addCard(html, "Total Tests", r.total);
        addCard(html, "Passed", r.passed);
        addCard(html, "Failed", r.failed);
        addCard(html, "Other", r.other);
        addCard(html, "Linked Bugs", r.bugs.size());

        html.append("</div>");

        html.append("""
                <h2>Test Case Results</h2>
                <table>
                <tr>
                    <th>No.</th>
                    <th>Test Case</th>
                    <th>Status</th>
                    <th>Linked Bugs</th>
                    <th>Failure Reason</th>
                </tr>
                """);

        int number = 1;

        for (ScenarioRecord s : r.scenarios) {

            html.append("<tr>");

            html.append("<td>").append(number++).append("</td>");

            html.append("<td>")
                    .append(escape(s.name))
                    .append("</td>");

            html.append("<td class=\"")
                    .append(escape(s.status))
                    .append("\">")
                    .append(escape(s.status))
                    .append("</td>");

            html.append("<td>")
                    .append(escape(String.join(", ", s.bugs)))
                    .append("</td>");

            html.append("<td class=\"error\">")
                    .append(escape(s.failureReason))
                    .append("</td>");

            html.append("</tr>");
        }

        html.append("""
                </table>
                </body>
                </html>
                """);

        try {
            Files.createDirectories(Path.of("target"));

            Path file = Path.of(
                    "target",
                    module.substring(1) + "-Report.html"
            );

            Files.writeString(file, html.toString());

            System.out.println("Generated: " + file);

        } catch (IOException e) {
            System.out.println(
                    "Could not generate report for " + module
                    + ": " + e.getMessage());
        }
    }

    private void addCard(StringBuilder html, String title, int value) {
        html.append("<div class=\"card\"><b>")
                .append(escape(title))
                .append("</b><h2>")
                .append(value)
                .append("</h2></div>");
    }

    private String escape(String value) {

        if (value == null) {
            return "";
        }

        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
