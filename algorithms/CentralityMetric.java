package algorithms;

import models.Graph;

import java.util.LinkedHashMap;
import java.util.Map;

/*
Every centrality metric as an ENUM constant.
This lets you loop over all metrics, or pick one by its name:

    for (CentralityMetric metric : CentralityMetric.values()) {
        System.out.println(metric + ": " + metric.compute(graph, Weighting.WEIGHTED));
    }

    CentralityMetric chosen = CentralityMetric.valueOf("BETWEENNESS");

All of them return Map<T, Double>.
*/

public enum CentralityMetric {

    DEGREE("Degree") {
        @Override
        public <T> Map<T, Double> compute(Graph<T> graph, Weighting weighting) {
            // allDegree gives Integer, here it's turned into Double so every metric looks the same
            Map<T, Double> result = new LinkedHashMap<>();
            for (Map.Entry<T, Integer> entry : Centrality.allDegree(graph).entrySet()) {
                result.put(entry.getKey(), entry.getValue().doubleValue());
            }
            return result;
        }
    },

    CLOSENESS("Closeness") {
        @Override
        public <T> Map<T, Double> compute(Graph<T> graph, Weighting weighting) {
            return Centrality.allCloseness(graph, weighting, Direction.OUT);
        }
    },

    BETWEENNESS("Betweenness") {
        @Override
        public <T> Map<T, Double> compute(Graph<T> graph, Weighting weighting) {
            return Centrality.betweenness(graph, weighting, Direction.OUT);
        }
    };

    private final String displayName;

    CentralityMetric(String displayName) {
        this.displayName = displayName;
    }

    // Each constant above has its own version of this method
    public abstract <T> Map<T, Double> compute(Graph<T> graph, Weighting weighting);

    @Override
    public String toString() {
        return displayName;
    }
}
