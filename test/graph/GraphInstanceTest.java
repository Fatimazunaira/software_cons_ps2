/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

/**
 * Tests for instance methods of Graph.
 * 
 * PS2 instructions: you MUST NOT add constructors, fields, or non-@Test
 * methods to this class, or change the spec of {@link #emptyInstance()}.
 * Your tests MUST only obtain Graph instances by calling emptyInstance().
 * Your tests MUST NOT refer to specific concrete implementations.
 */
public abstract class GraphInstanceTest {
    
    // Testing strategy
    //
    // add(v):
    //   v is new / v already present
    // set(s, t, w):
    //   w: 0 / positive
    //   edge s->t: absent / present (update or delete)
    //   s, t: both exist / one or both missing (nonzero w must add them)
    //   s == t (self loop)
    // remove(v):
    //   v: absent / present with no edges / present with incoming and outgoing edges
    // vertices():
    //   empty graph / non-empty graph; result is unmodifiable
    // sources(t), targets(s):
    //   vertex absent / present with no edges / present with one edge / many edges
    //   results are independent copies (changing them does not change the graph)
    
    /**
     * Overridden by implementation-specific test classes.
     * 
     * @return a new empty graph of the particular implementation being tested
     */
    public abstract Graph<String> emptyInstance();
    
    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }
    
    @Test
    public void testInitialVerticesEmpty() {
        assertEquals("expected new graph to have no vertices",
                Collections.emptySet(), emptyInstance().vertices());
    }
    
    // ---------- add ----------

    @Test
    public void testAddNewVertex() {
        Graph<String> g = emptyInstance();
        assertTrue(g.add("A"));
        assertEquals(Set.of("A"), g.vertices());
    }

    @Test
    public void testAddMultipleVertices() {
        Graph<String> g = emptyInstance();
        assertTrue(g.add("A"));
        assertTrue(g.add("B"));
        assertTrue(g.add("C"));
        assertEquals(Set.of("A", "B", "C"), g.vertices());
    }

    @Test
    public void testAddDuplicateVertex() {
        Graph<String> g = emptyInstance();
        assertTrue(g.add("A"));
        assertFalse(g.add("A"));
        assertEquals(Set.of("A"), g.vertices());
    }

    // ---------- remove ----------

    @Test
    public void testRemoveAbsentVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertFalse(g.remove("B"));
        assertEquals(Set.of("A"), g.vertices());
    }

    @Test
    public void testRemoveVertexNoEdges() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        assertTrue(g.remove("A"));
        assertEquals(Set.of("B"), g.vertices());
    }

    @Test
    public void testRemoveVertexRemovesIncidentEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        g.set("B", "C", 2);
        g.set("C", "B", 3);
        assertTrue(g.remove("B"));
        assertEquals(Set.of("A", "C"), g.vertices());
        assertTrue(g.targets("A").isEmpty());
        assertTrue(g.sources("C").isEmpty());
        assertTrue(g.targets("C").isEmpty());
        assertTrue(g.sources("B").isEmpty());
        assertTrue(g.targets("B").isEmpty());
    }

    @Test
    public void testRemoveVertexThenReAddHasNoOldEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 4);
        g.remove("B");
        g.add("B");
        assertTrue(g.sources("B").isEmpty());
        assertTrue(g.targets("A").isEmpty());
    }

    // ---------- set: add / update / delete edges ----------

    @Test
    public void testSetNewEdgeAddsVertices() {
        Graph<String> g = emptyInstance();
        assertEquals(0, g.set("A", "B", 5));
        assertEquals(Set.of("A", "B"), g.vertices());
        assertEquals(Map.of("B", 5), g.targets("A"));
        assertEquals(Map.of("A", 5), g.sources("B"));
    }

    @Test
    public void testSetEdgeBetweenExistingVertices() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        assertEquals(0, g.set("A", "B", 2));
        assertEquals(Map.of("B", 2), g.targets("A"));
    }

    @Test
    public void testSetEdgeIsDirected() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        assertTrue(g.targets("B").isEmpty());
        assertTrue(g.sources("A").isEmpty());
    }

    @Test
    public void testSetUpdateEdgeReturnsPreviousWeight() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        assertEquals(5, g.set("A", "B", 9));
        assertEquals(Map.of("B", 9), g.targets("A"));
        assertEquals(Map.of("A", 9), g.sources("B"));
    }

    @Test
    public void testSetZeroDeletesEdgeKeepsVertices() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        assertEquals(5, g.set("A", "B", 0));
        assertTrue(g.targets("A").isEmpty());
        assertTrue(g.sources("B").isEmpty());
        assertEquals(Set.of("A", "B"), g.vertices());
    }

    @Test
    public void testSetZeroOnAbsentEdgeDoesNotAddVertices() {
        Graph<String> g = emptyInstance();
        assertEquals(0, g.set("A", "B", 0));
        assertTrue(g.vertices().isEmpty());
    }

    @Test
    public void testSetZeroOnAbsentEdgeBetweenExistingVertices() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        assertEquals(0, g.set("A", "B", 0));
        assertTrue(g.targets("A").isEmpty());
    }

    @Test
    public void testSetOnlyAffectsOneDirection() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        g.set("B", "A", 2);
        g.set("A", "B", 0);
        assertTrue(g.targets("A").isEmpty());
        assertEquals(Map.of("A", 2), g.targets("B"));
    }

    @Test
    public void testSelfLoop() {
        Graph<String> g = emptyInstance();
        assertEquals(0, g.set("A", "A", 7));
        assertEquals(Set.of("A"), g.vertices());
        assertEquals(Map.of("A", 7), g.targets("A"));
        assertEquals(Map.of("A", 7), g.sources("A"));
        assertEquals(7, g.set("A", "A", 0));
        assertTrue(g.targets("A").isEmpty());
    }

    // ---------- vertices ----------

    @Test
    public void testVerticesIsUnmodifiable() {
        Graph<String> g = emptyInstance();
        g.add("A");
        try {
            g.vertices().add("B");
            throw new AssertionError("expected vertices() to be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
        assertEquals(Set.of("A"), g.vertices());
    }

    // ---------- sources / targets ----------

    @Test
    public void testSourcesTargetsOfAbsentVertex() {
        Graph<String> g = emptyInstance();
        assertTrue(g.sources("X").isEmpty());
        assertTrue(g.targets("X").isEmpty());
    }

    @Test
    public void testSourcesTargetsOfIsolatedVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertTrue(g.sources("A").isEmpty());
        assertTrue(g.targets("A").isEmpty());
    }

    @Test
    public void testSourcesMultiple() {
        Graph<String> g = emptyInstance();
        g.set("A", "D", 1);
        g.set("B", "D", 2);
        g.set("C", "D", 3);
        Map<String, Integer> expected = new HashMap<>();
        expected.put("A", 1);
        expected.put("B", 2);
        expected.put("C", 3);
        assertEquals(expected, g.sources("D"));
        assertTrue(g.targets("D").isEmpty());
    }

    @Test
    public void testTargetsMultiple() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        g.set("A", "C", 2);
        g.set("A", "D", 3);
        Map<String, Integer> expected = new HashMap<>();
        expected.put("B", 1);
        expected.put("C", 2);
        expected.put("D", 3);
        assertEquals(expected, g.targets("A"));
        assertTrue(g.sources("A").isEmpty());
    }

    @Test
    public void testSourcesTargetsReturnIndependentCopies() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        Map<String, Integer> t = g.targets("A");
        t.put("Z", 99);
        Map<String, Integer> s = g.sources("B");
        s.clear();
        assertEquals(Map.of("B", 1), g.targets("A"));
        assertEquals(Map.of("A", 1), g.sources("B"));
        assertEquals(Set.of("A", "B"), g.vertices());
    }

    @Test
    public void testVerticesReturnsSnapshot() {
        Graph<String> g = emptyInstance();
        g.add("A");
        Set<String> before = new HashSet<>(g.vertices());
        g.add("B");
        assertEquals(Set.of("A"), before);
    }
    
}