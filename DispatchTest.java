import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class DispatchTest {
    private static int passed;

    private static void check(boolean ok, String description) {
        if (!ok) throw new AssertionError(description);
        passed++;
    }

    private static void rejects(Class<? extends RuntimeException> type, Runnable action, String description) {
        try {
            action.run();
        } catch (RuntimeException e) {
            check(type.isInstance(e), description);
            return;
        }
        throw new AssertionError(description);
    }

    public static void main(String[] args) {
        Dispatch d = new Dispatch();
        var first = d.add(3, " Routine ");
        var second = d.add(1, "Urgent");
        check(first.task().equals("Routine"), "task is trimmed");
        check(d.next().equals(second), "highest priority first");
        d.undo();
        check(d.list().equals(List.of(second, first)), "undo restores dispatch");
        d.priority(first.id(), 1);
        check(d.next().id() == first.id(), "arrival order within equal priorities");
        d.undo();
        d.undo();
        check(d.list().equals(List.of(second, first)), "undo restores original priority");
        d.cancel(second.id());
        rejects(IllegalArgumentException.class, () -> d.cancel(second.id()), "unknown cancellation rejected");
        d.undo();
        check(d.next().equals(second), "failed command does not alter undo history");
        check(d.next().equals(first), "remaining job dispatched");
        rejects(IllegalStateException.class, d::next, "empty queue");

        Dispatch fresh = new Dispatch();
        rejects(IllegalStateException.class, fresh::undo, "empty undo history");
        rejects(IllegalArgumentException.class, () -> fresh.add(0, "Bad"), "priority 0");
        rejects(IllegalArgumentException.class, () -> fresh.add(4, "Bad"), "priority 4");
        rejects(IllegalArgumentException.class, () -> fresh.add(2, "  "), "blank task");
        rejects(IllegalArgumentException.class, () -> fresh.add(2, null), "null task");
        check(fresh.list().isEmpty(), "invalid adds leave queue empty");
        var added = fresh.add(2, "Valid");
        rejects(IllegalArgumentException.class, () -> fresh.priority(added.id(), 4), "invalid reprioritization");
        rejects(IllegalArgumentException.class, () -> fresh.priority(99, 2), "unknown reprioritization");
        check(fresh.list().equals(List.of(added)), "invalid changes leave queue unchanged");
        fresh.undo();
        check(fresh.list().isEmpty(), "undo add removes job");
        var later = fresh.add(2, "Later");
        check(later.id() > added.id(), "undo does not reuse identifiers");
        fresh.priority(later.id(), later.priority());
        check(fresh.list().equals(List.of(later)), "same-priority request preserves queue");
        fresh.undo();
        check(fresh.list().isEmpty(), "same-priority request does not consume undo history");
        var unicode = fresh.add(1, "\u2003Inspection\u2003");
        check(unicode.task().equals("Inspection"), "Unicode whitespace is stripped");
        fresh.undo();
        check(fresh.list().isEmpty(), "undo restores state after Unicode task");

        InputStream previousInput = System.in;
        PrintStream previousOutput = System.out;
        var output = new ByteArrayOutputStream();
        try {
            String script = "add 2 Tyre rotation\ncancel 1 junk\nnext junk\nundo junk\nquit junk\nadd\nlist\nnext\nquit\n";
            System.setIn(new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
            Dispatch.main(new String[0]);
        } finally {
            System.setIn(previousInput);
            System.setOut(previousOutput);
        }
        String console = output.toString(StandardCharsets.UTF_8);
        check(console.contains("Usage: cancel ID"), "CLI rejects extra arguments");
        check(console.contains("Usage: next") && console.contains("Usage: undo"), "CLI rejects malformed mutations");
        check(console.contains("Usage: quit") && console.contains("Usage: add PRIORITY TASK"), "CLI rejects malformed quit and add");
        check(console.contains("[Job[id=1, priority=2, task=Tyre rotation]]"), "malformed CLI commands preserve job");

        System.out.println("Dispatch checks passed: " + passed);
    }
}
