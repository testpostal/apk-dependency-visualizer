
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LoadOrderBuilder {

    public List<String> buildOrder(Map<String, List<String>> graph) {
        Map<String, Integer> dependencyCount = new LinkedHashMap<>();
        Map<String, List<String>> dependents = new LinkedHashMap<>();

        initializeMaps(graph, dependencyCount, dependents);
        buildReverseGraph(graph, dependencyCount, dependents);

        Deque<String> ready = new ArrayDeque<>();

        for (Map.Entry<String, Integer> entry : dependencyCount.entrySet()) {
            if (entry.getValue() == 0) {
                ready.addLast(entry.getKey());
            }
        }

        List<String> result = new ArrayList<>();

        while (!ready.isEmpty()) {
            String current = ready.removeFirst();
            result.add(current);

            for (String dependent : dependents.get(current)) {
                int remaining = dependencyCount.get(dependent) - 1;
                dependencyCount.put(dependent, remaining);

                if (remaining == 0) {
                    ready.addLast(dependent);
                }
            }
        }

        if (result.size() != dependencyCount.size()) {
            throw new IllegalStateException(
                    "Невозможно построить порядок загрузки: обнаружен цикл."
            );
        }

        return result;
    }

    private void initializeMaps(
            Map<String, List<String>> graph,
            Map<String, Integer> dependencyCount,
            Map<String, List<String>> dependents) {

        for (String packageName : graph.keySet()) {
            dependencyCount.put(packageName, 0);
            dependents.put(packageName, new ArrayList<>());
        }
    }

    private void buildReverseGraph(
            Map<String, List<String>> graph,
            Map<String, Integer> dependencyCount,
            Map<String, List<String>> dependents) {

        for (Map.Entry<String, List<String>> entry : graph.entrySet()) {
            String packageName = entry.getKey();

            for (String dependency : entry.getValue()) {
                if (entry.getValue().indexOf(dependency)
                        != entry.getValue().lastIndexOf(dependency)) {
                    continue;
                }

                dependents.computeIfAbsent(
                        dependency, key -> new ArrayList<>()
                );

                dependencyCount.putIfAbsent(dependency, 0);

                dependents.get(dependency).add(packageName);
                dependencyCount.put(
                        packageName,
                        dependencyCount.get(packageName) + 1
                );
            }
        }
    }
}
