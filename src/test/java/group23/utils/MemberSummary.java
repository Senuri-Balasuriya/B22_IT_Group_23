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

/** Prints a summary for each member (module) when the test run ends. */
public class MemberSummary implements ConcurrentEventListener {

    /** Module tag and the member who owns it. Add a line here for a new module. */
    private static final Map<String, String> MEMBERS = Map.of(
            "@M3", "224113D",
            "@M4", "224245H",
            "@M5", "224045U",
            "@M6", "224087A");

    private static final class Result {
        int total, passed, failed, other;
        final Set<String> bugs = new TreeSet<>();
        final List<String> failedCases = new ArrayList<>();
    }

    private final Map<String, Result> results = new TreeMap<>();

    @Override
    public void setEventPublisher(EventPublisher publisher) {
        publisher.registerHandlerFor(TestCaseFinished.class, this::testFinished);
        publisher.registerHandlerFor(TestRunFinished.class, event -> print());
    }

    private synchronized void testFinished(TestCaseFinished event) {
        List<String> tags = event.getTestCase().getTags();
        String module = tags.stream().filter(MEMBERS::containsKey).findFirst().orElse(null);
        if (module == null) return;

        Result r = results.computeIfAbsent(module, key -> new Result());
        r.total++;
        Status status = event.getResult().getStatus();
        if (status == Status.PASSED) {
            r.passed++;
        } else if (status == Status.FAILED) {
            r.failed++;
            // A bug is counted once, however many test cases it fails
            List<String> bugs = tags.stream().filter(t -> t.startsWith("@BUG-")).map(t -> t.substring(1)).toList();
            r.bugs.addAll(bugs);
            String id = event.getTestCase().getName().split(" ")[0];
            r.failedCases.add(id + "  ->  " + (bugs.isEmpty() ? "no bug linked, please check" : String.join(", ", bugs)));
        } else {
            r.other++; // skipped, undefined step and so on
        }
    }

    private synchronized void print() {
        StringBuilder out = new StringBuilder("\n================ SUMMARY BY MEMBER ================\n");
        out.append(String.format("%-9s %-6s %6s %7s %7s %6s %5s%n",
                "Member", "Module", "Tests", "Passed", "Failed", "Other", "Bugs"));
        results.forEach((module, r) -> out.append(String.format("%-9s %-6s %6d %7d %7d %6d %5d%n",
                MEMBERS.get(module), module.substring(1), r.total, r.passed, r.failed, r.other, r.bugs.size())));

        results.forEach((module, r) -> {
            if (r.failedCases.isEmpty()) return;
            out.append(String.format("%nFailed test cases of %s (%s)%n", MEMBERS.get(module), module.substring(1)));
            r.failedCases.stream().sorted().forEach(line -> out.append("  ").append(line).append('\n'));
        });
        out.append("===================================================\n");

        System.out.println(out);
        try {
            Files.createDirectories(Path.of("target"));
            Files.writeString(Path.of("target", "summary.txt"), out);
        } catch (IOException e) {
            System.out.println("Could not write target/summary.txt: " + e.getMessage());
        }
    }
}
