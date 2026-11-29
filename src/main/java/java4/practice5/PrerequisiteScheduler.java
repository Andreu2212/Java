package java4.practice5;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public final class PrerequisiteScheduler<T extends Comparable<T>> {
    private final Map<T, Set<T>> prerequisites = new TreeMap<>();
    private final Set<T> missingPrerequisites = new TreeSet<>();

    public void addCourse(T course, Collection<T> required) {
        Objects.requireNonNull(course, "course");
        Objects.requireNonNull(required, "required");
        if (required.contains(course)) {
            throw new IllegalArgumentException("Курс не может зависеть от самого себя: " + course);
        }
        prerequisites.computeIfAbsent(course, ignored -> new TreeSet<>());
        missingPrerequisites.remove(course);
        for (T prerequisite : required) {
            prerequisites.computeIfAbsent(prerequisite, ignored -> {
                missingPrerequisites.add(prerequisite);
                return new TreeSet<>();
            });
            prerequisites.get(course).add(prerequisite);
        }
    }

    public ScheduleResult<T> schedule() {
        Map<T, Integer> indegree = new TreeMap<>();
        Map<T, Set<T>> dependents = new TreeMap<>();
        for (T course : prerequisites.keySet()) {
            indegree.put(course, prerequisites.get(course).size());
            dependents.put(course, new TreeSet<>());
        }
        for (Map.Entry<T, Set<T>> entry : prerequisites.entrySet()) {
            for (T prerequisite : entry.getValue()) {
                dependents.get(prerequisite).add(entry.getKey());
            }
        }

        PriorityQueue<T> ready = new PriorityQueue<>();
        indegree.forEach((course, degree) -> {
            if (degree == 0) {
                ready.add(course);
            }
        });

        List<T> order = new ArrayList<>();
        while (!ready.isEmpty()) {
            T course = ready.poll();
            order.add(course);
            for (T dependent : dependents.get(course)) {
                int next = indegree.merge(dependent, -1, Integer::sum);
                if (next == 0) {
                    ready.add(dependent);
                }
            }
        }

        if (order.size() == indegree.size()) {
            return new ScheduleResult<>(order, List.of(), Set.copyOf(missingPrerequisites));
        }

        return new ScheduleResult<>(List.of(), findCycle(dependents), Set.copyOf(missingPrerequisites));
    }

    private List<T> findCycle(Map<T, Set<T>> dependents) {
        Set<T> gray = new HashSet<>();
        Set<T> black = new HashSet<>();
        Deque<T> path = new ArrayDeque<>();
        for (T course : dependents.keySet()) {
            List<T> cycle = dfs(course, dependents, gray, black, path);
            if (!cycle.isEmpty()) {
                return cycle;
            }
        }
        return List.of();
    }

    private List<T> dfs(T course,
                        Map<T, Set<T>> dependents,
                        Set<T> gray,
                        Set<T> black,
                        Deque<T> path) {
        if (gray.contains(course)) {
            List<T> cycle = new ArrayList<>();
            boolean collect = false;
            for (T node : path) {
                if (node.equals(course)) {
                    collect = true;
                }
                if (collect) {
                    cycle.add(node);
                }
            }
            cycle.add(course);
            return cycle;
        }
        if (black.contains(course)) {
            return List.of();
        }

        gray.add(course);
        path.addLast(course);
        for (T dependent : dependents.getOrDefault(course, Set.of())) {
            List<T> cycle = dfs(dependent, dependents, gray, black, path);
            if (!cycle.isEmpty()) {
                return cycle;
            }
        }
        path.removeLast();
        gray.remove(course);
        black.add(course);
        return List.of();
    }

    public record ScheduleResult<T>(List<T> order, List<T> cycle, Set<T> missingPrerequisites) {
        public boolean hasCycle() {
            return !cycle.isEmpty();
        }
    }
}
