package graph;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Map;

import org.junit.Test;

public class ConcreteVerticesGraphTest extends GraphInstanceTest {

    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteVerticesGraph();
    }

    /*
     * Testing ConcreteVerticesGraph.toString()
     * Partition: empty graph / vertex without edges / vertices with an edge
     */

    @Test
    public void testToStringEmpty() {
        assertEquals("", new ConcreteVerticesGraph().toString());
    }

    @Test
    public void testToStringIsolatedVertex() {
        Graph<String> g = new ConcreteVerticesGraph();
        g.add("A");
        assertEquals("A -> {}", g.toString());
    }

    @Test
    public void testToStringWithEdge() {
        Graph<String> g = new ConcreteVerticesGraph();
        g.add("A");
        g.add("B");
        g.set("A", "B", 3);
        assertEquals("A -> {B=3}\nB -> {}", g.toString());
    }

    /*
     * Testing Vertex
     * Partition: new vertex / setTarget new or existing / removeTarget present or absent /
     *            same for sources; getters return copies; toString
     */

    @Test
    public void testVertexNew() {
        Vertex v = new Vertex("A");
        assertEquals("A", v.getLabel());
        assertTrue(v.getSources().isEmpty());
        assertTrue(v.getTargets().isEmpty());
    }

    @Test
    public void testVertexSetAndRemoveTarget() {
        Vertex v = new Vertex("A");
        assertEquals(0, v.setTarget("B", 2));
        assertEquals(2, v.setTarget("B", 5));
        assertEquals(Map.of("B", 5), v.getTargets());
        assertEquals(5, v.removeTarget("B"));
        assertEquals(0, v.removeTarget("B"));
        assertTrue(v.getTargets().isEmpty());
    }

    @Test
    public void testVertexSetAndRemoveSource() {
        Vertex v = new Vertex("A");
        assertEquals(0, v.setSource("B", 2));
        assertEquals(2, v.setSource("B", 6));
        assertEquals(Map.of("B", 6), v.getSources());
        assertEquals(6, v.removeSource("B"));
        assertEquals(0, v.removeSource("B"));
        assertTrue(v.getSources().isEmpty());
    }

    @Test
    public void testVertexGettersReturnCopies() {
        Vertex v = new Vertex("A");
        v.setTarget("B", 1);
        v.getTargets().clear();
        assertEquals(Map.of("B", 1), v.getTargets());
    }

    @Test
    public void testVertexToString() {
        Vertex v = new Vertex("A");
        v.setTarget("C", 2);
        v.setTarget("B", 1);
        assertEquals("A -> {B=1, C=2}", v.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testVertexNullLabel() {
        new Vertex(null);
    }
}