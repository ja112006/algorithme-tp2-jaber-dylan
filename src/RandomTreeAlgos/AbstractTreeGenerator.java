package RandomTreeAlgos;

import Graph.Arc;
import Graph.Edge;
import Graph.Graph;

import java.util.ArrayList;
import java.util.Random;

/** Squelette commun : vérifications d'entrée et utilitaires. */
public abstract class AbstractTreeGenerator implements TreeGenerator {
    private final String name;
    private final String description;
    private final boolean uniform;

    protected AbstractTreeGenerator(String name, String description, boolean uniform) {
        this.name = name;
        this.description = description;
        this.uniform = uniform;
    }

    @Override public String name() { return name; }
    @Override public String description() { return description; }
    @Override public boolean isUniform() { return uniform; }
    @Override public String toString() { return name; }

    @Override
    public final ArrayList<Edge> generate(Graph g, Random rnd) {
        if (g == null || g.order < 1)
            throw new IllegalArgumentException("graphe vide");
        if (g.order == 1) return new ArrayList<>();
        if (!g.isConnected())
            throw new IllegalArgumentException("le graphe doit être connexe");
        return run(g, rnd);
    }

    /** Hypothèses : g connexe, g.order >= 2. */
    protected abstract ArrayList<Edge> run(Graph g, Random rnd);

    // ---------------------------------------------------------- utilitaires

    /** Sommet vivant tiré uniformément. */
    protected static int randomVertex(Graph g, Random rnd) {
        if (g.order == g.upperBound) return rnd.nextInt(g.upperBound);
        return g.vertices()[rnd.nextInt(g.order)];
    }

    /** Arc sortant de v tiré uniformément. */
    protected static Arc randomOutArc(Graph g, int v, Random rnd) {
        ArrayList<Arc> out = g.outArcs(v);
        return out.get(rnd.nextInt(out.size()));
    }

    /** Un sommet de degré maximum. */
    protected static int maxDegreeVertex(Graph g) {
        int best = -1, bestDeg = -1;
        for (int v = g.nextVertex(0); v >= 0; v = g.nextVertex(v + 1)) {
            if (g.degree(v) > bestDeg) {
                bestDeg = g.degree(v);
                best = v;
            }
        }
        return best;
    }
}
