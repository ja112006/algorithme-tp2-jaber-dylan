package Tests;

import Graph.*;

import java.util.ArrayList;

/** Tests de RootedTree sur des arbres dont les invariants sont connus. */
public class TestRootedTree {
    private static ArrayList<Edge> path(int n) {
        ArrayList<Edge> l = new ArrayList<>();
        for (int i = 0; i + 1 < n; i++) l.add(new Edge(i, i + 1, 0));
        return l;
    }

    private static ArrayList<Edge> star(int n) {
        ArrayList<Edge> l = new ArrayList<>();
        for (int i = 1; i < n; i++) l.add(new Edge(0, i, 0));
        return l;
    }

    public static void run() {
        Check.section("RootedTree");
        // chemin P5 : diamètre 4, rayon 2, Wiener = 20, centre = sommet 2
        RootedTree p = new RootedTree(path(5), 0);
        Check.equal(4, p.getDiameter(), "P5 diamètre");
        Check.equal(2, p.getRadius(), "P5 rayon");
        Check.equal(20, p.getWienerIndex(), "P5 Wiener");
        Check.equal(2, p.getRoot(), "P5 enraciné au centre");
        Check.equal(6.0 / 5.0, p.getAverageEccentricity(), 1e-12, "P5 excentricité moyenne");
        int[] d = p.getDegreeDistribution(4);
        Check.equal(2, d[1], "P5 : 2 feuilles");
        Check.equal(3, d[2], "P5 : 3 sommets de degré 2");

        // chemin P6 (deux centres) : diamètre 5, Wiener = 35
        RootedTree p6 = new RootedTree(path(6), 0);
        Check.equal(5, p6.getDiameter(), "P6 diamètre");
        Check.equal(35, p6.getWienerIndex(), "P6 Wiener");

        // étoile à 5 sommets : diamètre 2, rayon 1, Wiener = 4*1 + 6*2 = 16
        RootedTree s = new RootedTree(star(5), 3);
        Check.equal(2, s.getDiameter(), "étoile diamètre");
        Check.equal(1, s.getRadius(), "étoile rayon");
        Check.equal(16, s.getWienerIndex(), "étoile Wiener");
        Check.equal(0, s.getRoot(), "étoile enracinée au centre");
        Check.equal(4, s.getDegreeDistribution(10)[1], "étoile : 4 feuilles");
        Check.equal(0, s.getDistanceFromCenterToCentroid(), "centre = centroïde");
        Check.equal(1, s.getDepth(2), "profondeur d'une feuille");
        Check.equal(5, s.getSubtreeSize(0), "taille du sous-arbre de la racine");

        // le résultat ne dépend pas de la racine donnée en entrée
        for (int r = 0; r < 5; r++) {
            RootedTree t = new RootedTree(path(5), r);
            Check.equal(20, t.getWienerIndex(), "Wiener indépendant de la racine initiale " + r);
            Check.equal(4, t.getDiameter(), "diamètre indépendant de la racine initiale " + r);
        }
        // arbre à 2 sommets, et à 1 sommet
        RootedTree two = new RootedTree(path(2), 0);
        Check.equal(1, two.getDiameter(), "K2 diamètre");
        Check.equal(1, two.getWienerIndex(), "K2 Wiener");
        RootedTree one = new RootedTree(new ArrayList<>(), 0);
        Check.equal(0, one.getDiameter(), "arbre trivial : diamètre");
        Check.equal(0, one.getWienerIndex(), "arbre trivial : Wiener");
    }
}
