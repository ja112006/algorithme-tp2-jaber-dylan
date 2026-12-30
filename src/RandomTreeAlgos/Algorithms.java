package RandomTreeAlgos;

import java.util.LinkedHashMap;
import java.util.Map;

/** Registre des générateurs, dans l'ordre du sujet. */
public class Algorithms {
    /** Facteur de flips par défaut (calibré : 5 suffit sur les petits graphes, 20 pour les statistiques locales des grilles, voir README). */
    public static final double DEFAULT_FLIP_FACTOR = 20;

    public static Map<String, TreeGenerator> all(double flipFactor) {
        Map<String, TreeGenerator> m = new LinkedHashMap<>();
        TreeGenerator[] gens = {
                new BaselineBFS(),
                new BaselineDFS(),
                new RandomKruskal(),
                new RandomPrim(),
                new RandomFrontierSearch(),
                new RandomOrderSearch(RandomOrderSearch.Kind.BFS),
                new RandomOrderSearch(RandomOrderSearch.Kind.DFS),
                new RandomOrderSearch(RandomOrderSearch.Kind.LEVEL),
                new RandomEdgeInsertion(),
                new AldousBroder(),
                new EdgeContraction(),
                new Wilson(),
                new EdgeFlips(flipFactor),
                new CycleRemoval(),
                new VertexDeletion(),
        };
        for (TreeGenerator t : gens) m.put(t.name(), t);
        return m;
    }

    public static Map<String, TreeGenerator> all() {
        return all(DEFAULT_FLIP_FACTOR);
    }
}
