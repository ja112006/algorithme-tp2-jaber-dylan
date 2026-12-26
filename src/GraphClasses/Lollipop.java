package GraphClasses;
import Graph.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;


public class Lollipop {

    public Graph graph;
    
    public Lollipop(int order) {
       this(order, new Random());
    }

    /** Version reproductible : le générateur est fourni (graine). */
    public Lollipop(int order, Random rnd) {
       graph = new Graph(order);
       ArrayList<Integer> permutation = new ArrayList<>(order);
       for (int i = 0; i < order; i++)
          permutation.add(i);
       Collections.shuffle(permutation, rnd);
       int t = order / 3;
       for (int i = 0; i < t; i++)
          graph.addEdge(new Edge(permutation.get(i),permutation.get(i+1),0));
       for (int i = t; i < order; i++)
          for (int j = i+1; j < order; j++)
             graph.addEdge(new Edge(permutation.get(i),
                               permutation.get(j),
                               0
                               )
             );
    }
}
