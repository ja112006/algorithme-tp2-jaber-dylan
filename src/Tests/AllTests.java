package Tests;

/** Lance tous les tests ; code de sortie non nul en cas d'échec (utilisé par « make test »). */
public class AllTests {
    public static void main(String[] args) {
        long t0 = System.currentTimeMillis();
        TestGraph.run();
        TestRootedTree.run();
        TestAlgorithms.run();
        TestUniformity.run();
        System.out.printf("%n%d vérifications réussies, %d échec(s) (%.1f s)%n",
                Check.passes(), Check.failures(), (System.currentTimeMillis() - t0) / 1000.0);
        if (Check.failures() > 0) System.exit(1);
    }
}
