package RandomTreeAlgos;

import Graph.Arc;
import Graph.Graph;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.BitSet;

/** Parcours en profondeur non randomisé (référence), frontière = pile d'arcs. */
public class DepthFirstSearch {

    public static ArrayList<Arc> generateTree(Graph graph, int root) {
        ArrayList<Arc> tree = new ArrayList<>();
        BitSet reached = new BitSet(graph.upperBound);
        ArrayDeque<Arc> frontier = new ArrayDeque<>();
        reached.set(root);
        for (Arc a : graph.outArcs(root)) frontier.push(a);
        while (!frontier.isEmpty()) {
            Arc a = frontier.pop();
            int v = a.getDest();
            if (reached.get(v)) continue;
            reached.set(v);
            tree.add(a);
            for (Arc b : graph.outArcs(v)) if (!reached.get(b.getDest())) frontier.push(b);
        }
        return tree;
    }
}
