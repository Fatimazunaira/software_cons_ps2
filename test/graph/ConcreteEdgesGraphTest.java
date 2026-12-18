package graph;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ConcreteEdgesGraphTest extends GraphInstanceTest {

    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteEdgesGraph();
    }

    /*
     * Testing ConcreteEdgesGraph.toString()
     * Partition: empty graph / vertices only / one edge / edge after update / edge removed
     */

    @Test
    public void testToStringEmpty() {
        assertEquals("Vertices: []\nEdges: []", new ConcreteEdgesGraph().toString());
    }

    @Test
    public void testToStringVerticesOnly() {
        Graph<String> g = new ConcreteEdgesGraph();
        g.add("B");
        g.add("A");
        assertEquals("Vertices: [A, B]\nEdges: []", g.toString());
    }

    @Test
    public void testToStringWithEdge() {
        Graph<String> g = new ConcreteEdgesGraph();
        g.set("A", "B", 3);
        assertEquals("Vertices: [A, B]\nEdges: [A -> B (3)]", g.toString());
    }

    @Test
    public void testToStringAfterUpdateAndRemove() {
        Graph<String> g = new ConcreteEdgesGraph();
        g.set("A", "B", 3);
        g.set("A", "B", 8);
        assertEquals("Vertices: [A, B]\nEdges: [A -> B (8)]", g.toString());
        g.set("A", "B", 0);
        assertEquals("Vertices: [A, B]\nEdges: []", g.toString());
    }

    /*
     * Testing Edge
     * Partition: valid (weight 0 / positive) / invalid (null source, null target,
     *            negative weight); getters; toString
     */

    @Test
    public void testEdgeGetters() {
        Edge e = new Edge("A", "B", 4);
        assertEquals("A", e.getSource());
        assertEquals("B", e.getTarget());
        assertEquals(4, e.getWeight());
    }

    @Test
    public void testEdgeZeroWeightAllowed() {
        assertEquals(0, new Edge("A", "B", 0).getWeight());
    }

    @Test
    public void testEdgeToString() {
        assertEquals("A -> B (4)", new Edge("A", "B", 4).toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNullSource() {
        new Edge(null, "B", 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNullTarget() {
        new Edge("A", null, 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNegativeWeight() {
        new Edge("A", "B", -1);
    }
}