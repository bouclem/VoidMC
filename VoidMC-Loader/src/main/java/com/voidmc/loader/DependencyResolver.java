package com.voidmc.loader;

import com.voidmc.util.VoidLogger;

import java.util.*;

/**
 * Resolves mod load order based on declared dependencies.
 * Detects missing dependencies and circular dependency chains.
 */
public class DependencyResolver {

    private final VoidLogger logger = new VoidLogger("VoidMC/Deps");

    /**
     * Result of dependency resolution.
     */
    public static class Result {
        private final List<String> loadOrder;
        private final List<String> errors;

        Result(List<String> loadOrder, List<String> errors) {
            this.loadOrder = loadOrder;
            this.errors = errors;
        }

        /** Mod names in the order they should be loaded. */
        public List<String> getLoadOrder() { return loadOrder; }

        /** Human-readable error messages (missing deps, cycles). */
        public List<String> getErrors() { return errors; }

        public boolean hasErrors() { return !errors.isEmpty(); }
    }

    /**
     * Resolves load order for the given mods.
     *
     * @param mods map of mod name -> metadata (all discovered mods)
     * @return resolution result with load order and/or errors
     */
    public Result resolve(Map<String, ModMetadata> mods) {
        List<String> errors = new ArrayList<>();

        // 1. Check for missing dependencies
        Set<String> skipped = new HashSet<>();
        for (ModMetadata mod : mods.values()) {
            for (Map.Entry<String, String> dep : mod.getDependencies().entrySet()) {
                String depName = dep.getKey();
                String depVersion = dep.getValue();

                if (!mods.containsKey(depName)) {
                    errors.add("Mod " + mod.getName() + " requires " + depName + " v" + depVersion + " — not found.");
                    skipped.add(mod.getName());
                } else {
                    ModMetadata depMod = mods.get(depName);
                    if (!depVersion.equals(depMod.getVersion())) {
                        errors.add("Mod " + mod.getName() + " requires " + depName + " v" + depVersion
                                + " but found v" + depMod.getVersion() + " — version mismatch.");
                        skipped.add(mod.getName());
                    }
                }
            }
        }

        // 2. Build adjacency list (only for non-skipped mods)
        Map<String, List<String>> graph = new LinkedHashMap<>();
        for (String name : mods.keySet()) {
            if (!skipped.contains(name)) {
                graph.put(name, new ArrayList<>());
            }
        }
        for (String name : graph.keySet()) {
            ModMetadata mod = mods.get(name);
            for (String depName : mod.getDependencies().keySet()) {
                if (graph.containsKey(depName)) {
                    graph.get(name).add(depName);
                }
            }
        }

        // 3. Topological sort with cycle detection (Kahn's algorithm)
        List<String> loadOrder = topologicalSort(graph, errors);

        return new Result(loadOrder, errors);
    }

    /**
     * Kahn's algorithm on the reversed dependency graph.
     * Our graph has edges mod -> [its dependencies], so we reverse it
     * to get dependency -> [dependents], then process nodes with zero
     * in-degree first (mods with no unmet dependencies load first).
     */
    private List<String> topologicalSort(Map<String, List<String>> graph, List<String> errors) {
        // Reverse: dependency -> [mods that depend on it]
        Map<String, List<String>> reversed = new LinkedHashMap<>();
        for (String node : graph.keySet()) {
            reversed.put(node, new ArrayList<>());
        }
        for (Map.Entry<String, List<String>> entry : graph.entrySet()) {
            for (String dep : entry.getValue()) {
                reversed.get(dep).add(entry.getKey());
            }
        }

        // In-degree in reversed graph = number of dependencies each mod has
        Map<String, Integer> inDegree = new LinkedHashMap<>();
        for (String node : reversed.keySet()) {
            inDegree.put(node, 0);
        }
        for (List<String> edges : reversed.values()) {
            for (String target : edges) {
                inDegree.merge(target, 1, Integer::sum);
            }
        }

        Queue<String> queue = new LinkedList<>();
        for (Map.Entry<String, Integer> entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) {
                queue.add(entry.getKey());
            }
        }

        List<String> sorted = new ArrayList<>();
        while (!queue.isEmpty()) {
            String node = queue.poll();
            sorted.add(node);
            for (String dependent : reversed.get(node)) {
                int newDegree = inDegree.get(dependent) - 1;
                inDegree.put(dependent, newDegree);
                if (newDegree == 0) {
                    queue.add(dependent);
                }
            }
        }

        // If not all nodes are in sorted, there's a cycle
        if (sorted.size() < graph.size()) {
            Set<String> inCycle = new LinkedHashSet<>(graph.keySet());
            inCycle.removeAll(sorted);
            errors.add("Circular dependency detected between: " + String.join(", ", inCycle));
        }

        return sorted;
    }
}
