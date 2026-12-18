package graph;

import java.util.*;

public class ConcreteVerticesGraph implements Graph<String> {

    private final List<Vertex> vertices = new ArrayList<>();

    // Abstraction function:
    //   AF(vertices) = the weighted directed graph whose vertices are the labels of the
    //                  Vertex objects in `vertices`, with an edge a -> b of weight w
    //                  iff the Vertex labeled a has targets.get(b) == w.
    // Representation invariant:
    //   - vertices is non-null with no null elements; labels are unique
    //   - for each vertex v and each (t, w) in v.targets: a vertex labeled t exists,
    //     w > 0, and that vertex has sources.get(v.label) == w
    //   - for each vertex v and each (s, w) in v.sources: a vertex labeled s exists,
    //     w > 0, and that vertex has targets.get(v.label) == w
    // Safety from rep exposure:
    //   - `vertices` is private and final and never returned
    //   - Vertex is package-private and never handed out; vertices() returns an
    //     unmodifiable copy of Strings; sources()/targets() return fresh maps

    public ConcreteVerticesGraph() {
        checkRep();
    }

    private void checkRep() {
        assert vertices != null;
        Map<String, Vertex> byLabel = new HashMap<>();
        for (Vertex v : vertices) {
            assert v != null;
            Vertex old = byLabel.put(v.getLabel(), v);
            assert old == null;
        }
        for (Vertex v : vertices) {
            for (Map.Entry<String, Integer> t : v.getTargets().entrySet()) {
                Vertex other = byLabel.get(t.getKey());
                assert other != null;
                assert t.getValue() > 0;
                assert t.getValue().equals(other.getSources().get(v.getLabel()));
            }
            for (Map.Entry<String, Integer> s : v.getSources().entrySet()) {
                Vertex other = byLabel.get(s.getKey());
                assert other != null;
                assert s.getValue() > 0;
                assert s.getValue().equals(other.getTargets().get(v.getLabel()));
            }
        }
    }

    private Vertex find(String label) {
        for (Vertex v : vertices) {
            if (v.getLabel().equals(label)) {
                return v;
            }
        }
        return null;
    }

    private Vertex findOrCreate(String label) {
        Vertex v = find(label);
        if (v == null) {
            v = new Vertex(label);
            vertices.add(v);
        }
        return v;
    }

    @Override
    public boolean add(String vertex) {
        if (find(vertex) != null) {
            return false;
        }
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }

    @Override
    public int set(String source, String target, int weight) {
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be non-negative");
        }
        int previous;
        if (weight == 0) {
            Vertex src = find(source);
            Vertex tgt = find(target);
            if (src == null || tgt == null) {
                return 0;
            }
            previous = src.removeTarget(target);
            tgt.removeSource(source);
        } else {
            Vertex src = findOrCreate(source);
            Vertex tgt = findOrCreate(target);
            previous = src.setTarget(target, weight);
            tgt.setSource(source, weight);
        }
        checkRep();
        return previous;
    }

    @Override
    public boolean remove(String vertex) {
        Vertex v = find(vertex);
        if (v == null) {
            return false;
        }
        vertices.remove(v);
        for (Vertex other : vertices) {
            other.removeTarget(vertex);
            other.removeSource(vertex);
        }
        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) {
            labels.add(v.getLabel());
        }
        return Collections.unmodifiableSet(labels);
    }

    @Override
    public Map<String, Integer> sources(String target) {
        Vertex v = find(target);
        return v == null ? new HashMap<>() : v.getSources();
    }

    @Override
    public Map<String, Integer> targets(String source) {
        Vertex v = find(source);
        return v == null ? new HashMap<>() : v.getTargets();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < vertices.size(); i++) {
            if (i > 0) {
                sb.append("\n");
            }
            sb.append(vertices.get(i));
        }
        return sb.toString();
    }
}

/** A mutable vertex recording its incoming (sources) and outgoing (targets) edges. */
class Vertex {

    private final String label;
    private final Map<String, Integer> sources = new HashMap<>();
    private final Map<String, Integer> targets = new HashMap<>();

    // Abstraction function:
    //   AF(label, sources, targets) = a graph vertex named `label` with incoming edges
    //   from each key of `sources` and outgoing edges to each key of `targets`,
    //   with the mapped values as weights
    // Representation invariant:
    //   label is non-null; all weights in sources and targets are > 0; no null keys
    // Safety from rep exposure:
    //   all fields private and final; label is an immutable String;
    //   getSources()/getTargets() return defensive copies

    public Vertex(String label) {
        if (label == null) {
            throw new IllegalArgumentException("label must be non-null");
        }
        this.label = label;
        checkRep();
    }

    private void checkRep() {
        assert label != null;
        for (Map.Entry<String, Integer> e : sources.entrySet()) {
            assert e.getKey() != null;
            assert e.getValue() > 0;
        }
        for (Map.Entry<String, Integer> e : targets.entrySet()) {
            assert e.getKey() != null;
            assert e.getValue() > 0;
        }
    }

    public String getLabel() { return label; }
    public Map<String, Integer> getSources() { return new HashMap<>(sources); }
    public Map<String, Integer> getTargets() { return new HashMap<>(targets); }

    public int setTarget(String target, int weight) {
        Integer prev = targets.put(target, weight);
        checkRep();
        return prev == null ? 0 : prev;
    }

    public int removeTarget(String target) {
        Integer prev = targets.remove(target);
        checkRep();
        return prev == null ? 0 : prev;
    }

    public int setSource(String source, int weight) {
        Integer prev = sources.put(source, weight);
        checkRep();
        return prev == null ? 0 : prev;
    }

    public int removeSource(String source) {
        Integer prev = sources.remove(source);
        checkRep();
        return prev == null ? 0 : prev;
    }

    @Override
    public String toString() {
        return label + " -> " + new TreeMap<>(targets);
    }
}