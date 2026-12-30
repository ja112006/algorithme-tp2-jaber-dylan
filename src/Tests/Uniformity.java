package Tests;

import Graph.Edge;
import Graph.Graph;
import RandomTreeAlgos.TreeGenerator;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Random;

/**
 * Outils pour tester l'uniformité d'un générateur sur un petit graphe :
 * (1) nombre exact |T| d'arbres couvrants par le théorème de Kirchhoff,
 * (2) échantillonnage, comptage des arbres distincts obtenus,
 * (3) test du chi-deux d'adéquation à la loi uniforme (df = |T|-1).
 */
public class Uniformity {

    public static final class Result {
        public final long trees;       // |T| exact
        public final long samples;
        public final int distinct;     // arbres distincts observés
        public final double chi2;
        public final double pValue;    // P[chi2_{df} >= chi2] si H0 (uniforme) vraie
        public final double minFreq, maxFreq; // fréquences relatives observées / (1/|T|)

        Result(long trees, long samples, int distinct, double chi2, double p, double minF, double maxF) {
            this.trees = trees; this.samples = samples; this.distinct = distinct;
            this.chi2 = chi2; this.pValue = p; this.minFreq = minF; this.maxFreq = maxF;
        }
    }

    // ------------------------------------------------ nombre d'arbres couvrants

    /** Théorème de Kirchhoff : déterminant d'un mineur du laplacien (Bareiss, exact). */
    public static BigInteger countSpanningTrees(Graph g) {
        int[] vs = g.vertices();
        int n = vs.length;
        if (n <= 1) return BigInteger.ONE;
        int[] index = new int[g.upperBound];
        for (int i = 0; i < n; i++) index[vs[i]] = i;
        long[][] lap = new long[n][n];
        for (Edge e : g.edges()) {
            int u = index[e.source], v = index[e.dest];
            if (u == v) continue;
            lap[u][u]++; lap[v][v]++; lap[u][v]--; lap[v][u]--;
        }
        int k = n - 1;
        BigInteger[][] a = new BigInteger[k][k];
        for (int i = 0; i < k; i++)
            for (int j = 0; j < k; j++) a[i][j] = BigInteger.valueOf(lap[i][j]);
        BigInteger prev = BigInteger.ONE;
        int sign = 1;
        for (int p = 0; p < k - 1; p++) {
            if (a[p][p].signum() == 0) {
                int r = p + 1;
                while (r < k && a[r][p].signum() == 0) r++;
                if (r == k) return BigInteger.ZERO;
                BigInteger[] t = a[p]; a[p] = a[r]; a[r] = t;
                sign = -sign;
            }
            for (int i = p + 1; i < k; i++)
                for (int j = p + 1; j < k; j++)
                    a[i][j] = a[i][j].multiply(a[p][p]).subtract(a[i][p].multiply(a[p][j])).divide(prev);
            prev = a[p][p];
        }
        BigInteger det = a[k - 1][k - 1];
        return sign == 1 ? det : det.negate();
    }

    // ---------------------------------------------------------------- test

    public static Result test(TreeGenerator gen, Graph g, int samplesPerTree, long seed) {
        long trees = countSpanningTrees(g).longValueExact();
        ArrayList<Edge> edges = g.edges();
        if (edges.size() > 62) throw new IllegalArgumentException("graphe trop grand pour le test");
        IdentityHashMap<Edge, Integer> id = new IdentityHashMap<>();
        for (int i = 0; i < edges.size(); i++) id.put(edges.get(i), i);

        long samples = trees * samplesPerTree;
        Random rnd = new Random(seed);
        Map<Long, Integer> counts = new HashMap<>();
        for (long s = 0; s < samples; s++) {
            long key = 0;
            for (Edge e : gen.generate(g, rnd)) key |= 1L << id.get(e);
            counts.merge(key, 1, Integer::sum);
        }
        double expected = (double) samples / trees;
        double chi2 = 0;
        int min = Integer.MAX_VALUE, max = 0;
        for (int c : counts.values()) {
            chi2 += (c - expected) * (c - expected) / expected;
            min = Math.min(min, c);
            max = Math.max(max, c);
        }
        int unseen = (int) (trees - counts.size());
        chi2 += unseen * expected;       // arbres jamais tirés : (0-E)^2/E = E
        if (unseen > 0) min = 0;
        double p = trees > 1 ? chiSquareSurvival(trees - 1, chi2) : 1.0;
        return new Result(trees, samples, counts.size(), chi2, p, min / expected, max / expected);
    }


    // --------------------------------------- homogénéité de deux générateurs

    private static Map<Long, Integer> sampleCounts(TreeGenerator gen, Graph g, long samples, long seed) {
        ArrayList<Edge> edges = g.edges();
        if (edges.size() > 62) throw new IllegalArgumentException("graphe trop grand pour le test");
        IdentityHashMap<Edge, Integer> id = new IdentityHashMap<>();
        for (int i = 0; i < edges.size(); i++) id.put(edges.get(i), i);
        Random rnd = new Random(seed);
        Map<Long, Integer> counts = new HashMap<>();
        for (long s = 0; s < samples; s++) {
            long key = 0;
            for (Edge e : gen.generate(g, rnd)) key |= 1L << id.get(e);
            counts.merge(key, 1, Integer::sum);
        }
        return counts;
    }

    /**
     * Test du chi-deux d'homogénéité entre deux générateurs (même nombre
     * d'échantillons) : H0 = « les deux ont la même loi » (pas forcément uniforme).
     * Retourne la p-valeur.
     */
    public static double homogeneityPValue(TreeGenerator a, TreeGenerator b, Graph g,
                                           int samplesPerTree, long seed) {
        long trees = countSpanningTrees(g).longValueExact();
        long samples = trees * samplesPerTree;
        Map<Long, Integer> ca = sampleCounts(a, g, samples, seed);
        Map<Long, Integer> cb = sampleCounts(b, g, samples, seed + 1);
        HashMap<Long, Boolean> keys = new HashMap<>();
        for (long k : ca.keySet()) keys.put(k, true);
        for (long k : cb.keySet()) keys.put(k, true);
        double chi2 = 0;
        for (long k : keys.keySet()) {
            double x = ca.getOrDefault(k, 0), y = cb.getOrDefault(k, 0);
            chi2 += (x - y) * (x - y) / (x + y);
        }
        return chiSquareSurvival(keys.size() - 1, chi2);
    }

    // ------------------------- loi du chi-deux : P[X >= x], X ~ chi2(df)

    static double chiSquareSurvival(double df, double x) {
        return gammaQ(df / 2.0, x / 2.0);
    }

    /** Fonction gamma incomplète régularisée supérieure Q(a, x) (série / fraction continue). */
    static double gammaQ(double a, double x) {
        if (x <= 0) return 1.0;
        if (x < a + 1) return 1.0 - gammaPSeries(a, x);
        return gammaQContinuedFraction(a, x);
    }

    private static double gammaPSeries(double a, double x) {
        double ap = a, sum = 1.0 / a, del = sum;
        for (int n = 0; n < 100000; n++) {
            ap += 1;
            del *= x / ap;
            sum += del;
            if (Math.abs(del) < Math.abs(sum) * 1e-15) break;
        }
        return sum * Math.exp(-x + a * Math.log(x) - logGamma(a));
    }

    private static double gammaQContinuedFraction(double a, double x) {
        final double tiny = 1e-300;
        double b = x + 1 - a, c = 1 / tiny, d = 1 / b, h = d;
        for (int i = 1; i < 100000; i++) {
            double an = -i * (i - a);
            b += 2;
            d = an * d + b; if (Math.abs(d) < tiny) d = tiny;
            c = b + an / c; if (Math.abs(c) < tiny) c = tiny;
            d = 1 / d;
            double del = d * c;
            h *= del;
            if (Math.abs(del - 1) < 1e-15) break;
        }
        return Math.exp(-x + a * Math.log(x) - logGamma(a)) * h;
    }

    /** log Gamma (approximation de Lanczos, précision ~1e-15). */
    static double logGamma(double x) {
        double[] cof = {76.18009172947146, -86.50532032941677, 24.01409824083091,
                -1.231739572450155, 0.1208650973866179e-2, -0.5395239384953e-5};
        double y = x, tmp = x + 5.5;
        tmp -= (x + 0.5) * Math.log(tmp);
        double ser = 1.000000000190015;
        for (double c : cof) ser += c / ++y;
        return -tmp + Math.log(2.5066282746310005 * ser / x);
    }
}
