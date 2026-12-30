package Experiments;

import Graph.Graph;
import GraphClasses.*;

import java.util.Random;

/** Construit un graphe à partir d'une description « famille:param:param ». */
public class GraphFactory {

    public static final class Instance {
        public final Graph graph;
        public final Grid grid;      // non null seulement pour les grilles
        public final String label;

        Instance(Graph graph, Grid grid, String label) {
            this.graph = graph;
            this.grid = grid;
            this.label = label;
        }
    }

    public static final String USAGE =
            "grid:L:H | complete:N | erdos:N:DEGRE_MOYEN | lollipop:N";

    public static Instance parse(String spec, Random rnd) {
        String[] p = spec.split(":");
        try {
            switch (p[0]) {
                case "grid": {
                    Grid g = new Grid(Integer.parseInt(p[1]), Integer.parseInt(p[2]));
                    return new Instance(g.graph, g, "grille " + p[1] + "x" + p[2]);
                }
                case "complete":
                    return new Instance(new Complete(Integer.parseInt(p[1])).graph, null,
                            "graphe complet K" + p[1]);
                case "erdos":
                    return new Instance(new ErdosRenyi(Integer.parseInt(p[1]),
                            Float.parseFloat(p[2]), rnd).graph, null,
                            "Erdős–Rényi n=" + p[1] + ", degré moyen ~" + p[2]);
                case "lollipop":
                    return new Instance(new Lollipop(Integer.parseInt(p[1]), rnd).graph, null,
                            "sucette n=" + p[1]);
                default:
                    break;
            }
        } catch (RuntimeException e) {
            // tombe dans l'erreur ci-dessous
        }
        throw new IllegalArgumentException("graphe invalide « " + spec + " ». Attendu : " + USAGE);
    }
}
