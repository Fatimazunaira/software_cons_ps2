package graph;

import java.util.*;

public class ConcreteEdgesGraph implements Graph<String> {

    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();

    // Abstraction function:
    //   AF(vertices, edges) = the weighted directed graph whose vertex set is `vertices`
    //                         and which has an edge e.source -> e.target with weight
    //                         e.weight for every Edge e in `edges`.
    // Representation invariant:
    //   - vertices and edges are non-null, contain no null elements
    //   - every edge's source and target are in vertices
    //   - every edge has weight > 0 (zero-weight edges are never stored)
    //   - no two edges share the same (source, target) pair
    // Safety from rep exposure:
    //   - fields are private and final
    //   - Edge is immutable; Strings are immutable
    //   - vertices(), sources(), targets() return defensive copies
    //   - no method returns or accepts a reference to `vertices` or `edges`

    public ConcreteEdgesGraph() {
        checkRep();
    }

    private void checkRep() {
        assert vertices != null;
        assert edges != null;
        Set<String> pairs = new HashSet<>();
        for (String v : vertices) {
            assert v != null;
        }
        for (Edge e : edges) {
            assert e != null;
            assert vertices.contains(e.getSource());
            assert vertices.contains(e.getTarget());
            assert e.getWeight() > 0;
            boolean fresh = pairs.add(e.getSource() + "\u0000" + e.getTarget());
            assert fresh;
        }
    }

    @Override
    public boolean add(String vertex) {
        boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }

    @Override
    public int set(String source, String target, int weight) {
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be non-negative");
        }
        int previous = 0;
        Iterator<Edge> it = edges.iterator();
        while (it.hasNext()) {
            Edge e = it.next();
            if (e.getSource().equals(source) && e.getTarget().equals(target)) {
                previous = e.getWeight();
                it.remove();
                break;
            }
        }
        if (weight > 0) {
            vertices.add(source);
            vertices.add(target);
            edges.add(new Edge(source, target, weight));
        }
        checkRep();
        return previous;
    }

    @Override
    public boolean remove(String vertex) {
        boolean removed = vertices.remove(vertex);
        edges.removeIf(e -> e.getSource().equals(vertex) || e.getTarget().equals(vertex));
        checkRep();
        return removed;
    }

    @Override
    public Set<String> vertices() {
        return Collections.unmodifiableSet(new HashSet<>(vertices));
    }

    @Override
    public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getTarget().equals(target)) {
                result.put(e.getSource(), e.getWeight());
            }
        }
        return result;
    }

    @Override
    public Map<String, Integer> targets(String source) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getSource().equals(source)) {
                result.put(e.getTarget(), e.getWeight());
            }
        }
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Vertices: ").append(new TreeSet<>(vertices)).append("\n");
        sb.append("Edges: ").append(edges);
        return sb.toString();
    }
}

/** An immutable weighted directed edge. */
class Edge {

    private final String source;
    private final String target;
    private final int weight;

    // Abstraction function:
    //   AF(source, target, weight) = a directed edge from source to target with that weight
    // Representation invariant:
    //   source and target are non-null; weight >= 0
    // Safety from rep exposure:
    //   all fields are private and final; String and int are immutable

    public Edge(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("source and target must be non-null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be non-negative");
        }
        this.source = source;
        this.target = target;
        this.weight = weight;
        checkRep();
    }

    private void checkRep() {
        assert source != null;
        assert target != null;
        assert weight >= 0;
    }

    public String getSource() { return source; }
    public String getTarget() { return target; }
    public int getWeight() { return weight; }

    @Override
    public String toString() {
        return source + " -> " + target + " (" + weight + ")";
    }
}