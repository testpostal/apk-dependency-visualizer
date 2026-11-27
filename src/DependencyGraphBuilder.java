import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class DependencyGraphBuilder {
    private final Map<String, List<String>> adjacencyList = new LinkedHashMap<>();
    private final List<String> detectedCycles = new ArrayList<>();

    public void build(String rootPackage, DependencyProvider provider) throws IOException {
        adjacencyList.clear();
        detectedCycles.clear();

        Set<String> visited = new HashSet<>();
        visited.add(rootPackage);

        bfsRecursive(List.of(rootPackage), provider, visited);

        detectCycles();
    }

    public Map<String, List<String>> getAdjacencyList() {
        return adjacencyList;
    }

    public List<String> getDetectedCycles() {
        return detectedCycles;
    }

    private void bfsRecursive(
            List<String> currentLevel,
            DependencyProvider provider,
            Set<String> visited) throws IOException {

        if (currentLevel.isEmpty()) {
            return;
        }

        List<String> nextLevel = new ArrayList<>();

        for (String currentPkg : currentLevel) {
            processPackage(currentPkg, provider, visited, nextLevel);
        }

        bfsRecursive(nextLevel, provider, visited);
    }

    private void processPackage(
            String currentPkg,
            DependencyProvider provider,
            Set<String> visited,
            List<String> nextLevel) throws IOException {

        List<String> dependencies = provider.getDependencies(currentPkg);
        adjacencyList.put(currentPkg, dependencies);

        for (String dep : dependencies) {
            handleEdge(dep, visited, nextLevel);
        }
    }

    private void handleEdge(
            String target,
            Set<String> visited,
            List<String> nextLevel) {

        if (visited.contains(target)) {
            return;
        }

        visited.add(target);
        nextLevel.add(target);
    }

    private void detectCycles() {
        Set<String> visited = new HashSet<>();
        Set<String> inPath = new HashSet<>();

        for (String packageName : adjacencyList.keySet()) {
            detectCycle(packageName, visited, inPath);
        }
    }

    private boolean detectCycle(
            String current,
            Set<String> visited,
            Set<String> inPath) {

        if (inPath.contains(current)) {
            return true;
        }

        if (visited.contains(current)) {
            return false;
        }

        visited.add(current);
        inPath.add(current);

        boolean cycleFound = false;

        for (String dependency : adjacencyList.getOrDefault(current, List.of())) {
            if (inPath.contains(dependency)) {
                String cycleEdge = current + " -> " + dependency;

                if (!detectedCycles.contains(cycleEdge)) {
                    detectedCycles.add(cycleEdge);
                }

                cycleFound = true;
                continue;
            }

            if (detectCycle(dependency, visited, inPath)) {
                cycleFound = true;
            }
        }

        inPath.remove(current);
        return cycleFound;
    }
}