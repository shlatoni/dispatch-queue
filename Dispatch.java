import java.util.*;

public class Dispatch {
    record Job(int id, int priority, String task) {}
    private final TreeSet<Job> queue = new TreeSet<>(
        Comparator.comparingInt(Job::priority).thenComparingInt(Job::id));
    private final Map<Integer, Job> jobs = new HashMap<>();
    private final Deque<Runnable> history = new ArrayDeque<>();
    private int sequence;

    private void replace(Job oldJob, Job newJob) {
        if (oldJob != null) {
            queue.remove(oldJob);
            jobs.remove(oldJob.id());
        }
        if (newJob != null) {
            jobs.put(newJob.id(), newJob);
            queue.add(newJob);
        }
    }

    private void change(Job before, Job after) {
        replace(before, after);
        history.push(() -> replace(after, before));
    }

    private Job lookup(int id) {
        Job job = jobs.get(id);
        if (job == null) throw new IllegalArgumentException("Unknown ID");
        return job;
    }

    private static void validate(int priority) {
        if (priority < 1 || priority > 3) throw new IllegalArgumentException("Use priority 1, 2 or 3");
    }

    Job add(int priority, String task) {
        validate(priority);
        if (task == null || task.isBlank()) throw new IllegalArgumentException("Missing task");
        Job job = new Job(++sequence, priority, task.strip());
        change(null, job);
        return job;
    }

    void priority(int id, int value) {
        validate(value);
        Job old = lookup(id);
        if (old.priority() == value) return;
        change(old, new Job(id, value, old.task()));
    }

    void cancel(int id) { change(lookup(id), null); }

    Job next() {
        if (queue.isEmpty()) throw new IllegalStateException("No pending jobs");
        Job job = queue.first();
        cancel(job.id());
        return job;
    }

    void undo() {
        if (history.isEmpty()) throw new IllegalStateException("Nothing to undo");
        history.pop().run();
    }

    List<Job> list() { return List.copyOf(queue); }

    private static void requireArguments(String[] parts, int count, String usage) {
        if (parts.length != count) throw new IllegalArgumentException("Usage: " + usage);
    }

    public static void main(String[] args) {
        Dispatch desk = new Dispatch();
        Scanner input = new Scanner(System.in);
        String help = "add PRIORITY TASK | priority ID LEVEL | cancel ID | list | next | undo | help | quit";
        System.out.println(help);
        while (input.hasNextLine()) {
            String line = input.nextLine().trim();
            if (line.isEmpty()) continue;
            String[] parts = line.split("\\s+", 3);
            try {
                switch (parts[0]) {
                    case "add" -> {
                        requireArguments(parts, 3, "add PRIORITY TASK");
                        System.out.println(desk.add(Integer.parseInt(parts[1]), parts[2]));
                    }
                    case "priority" -> {
                        requireArguments(parts, 3, "priority ID LEVEL");
                        desk.priority(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
                    }
                    case "cancel" -> {
                        requireArguments(parts, 2, "cancel ID");
                        desk.cancel(Integer.parseInt(parts[1]));
                    }
                    case "next" -> {
                        requireArguments(parts, 1, "next");
                        System.out.println(desk.next());
                    }
                    case "undo" -> {
                        requireArguments(parts, 1, "undo");
                        desk.undo();
                    }
                    case "list" -> {
                        requireArguments(parts, 1, "list");
                        System.out.println(desk.list());
                    }
                    case "help" -> {
                        requireArguments(parts, 1, "help");
                        System.out.println(help);
                    }
                    case "quit" -> {
                        requireArguments(parts, 1, "quit");
                        return;
                    }
                    default -> System.out.println(help);
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Check command: " + e.getMessage());
            }
        }
    }
}
