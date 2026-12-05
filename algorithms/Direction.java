package algorithms;

import models.Graph;

import java.util.LinkedHashSet;
import java.util.Set;

/*
WHICH WAY do we walk the relationships? (only for DIRECTED graphs)

    OUT  -> follow arrows forwards   (A -> B: from A we reach B)
    IN   -> follow arrows backwards  (A -> B: from B we reach A)
    BOTH -> ignore the arrows, treat the graph as undirected

Each constant overrides the methods with its own.
*/

public enum Direction {

    OUT {
        @Override
        public <T> Set<T> neighbours(Graph<T> graph, T node) {
            return graph.getTargets(node);
        }

        @Override
        public <T> double weight(Graph<T> graph, T from, T to) {
            return graph.getWeight(from, to);
        }
    },

    IN {
        @Override
        public <T> Set<T> neighbours(Graph<T> graph, T node) {
            return graph.getOrigins(node);
        }

        @Override
        public <T> double weight(Graph<T> graph, T from, T to) {
            return graph.getWeight(to, from); // the reationship really goes to -> from
        }
    },

    BOTH {
        @Override
        public <T> Set<T> neighbours(Graph<T> graph, T node) {
            Set<T> all = new LinkedHashSet<>(graph.getTargets(node));
            all.addAll(graph.getOrigins(node));
            return all;
        }

        @Override
        public <T> double weight(Graph<T> graph, T from, T to) {
            boolean forward = graph.existsRelationship(from, to);
            boolean backward = graph.existsRelationship(to, from);
            // If arrows go both ways, take the cheapest one
            if (forward && backward) return Math.min(graph.getWeight(from, to), graph.getWeight(to, from));
            return forward ? graph.getWeight(from, to) : graph.getWeight(to, from);
        }
    };

    // Nodes reachable in ONE step from node
    public abstract <T> Set<T> neighbours(Graph<T> graph, T node);

    // Raw weight of the step from -> to 
    public abstract <T> double weight(Graph<T> graph, T from, T to);
}
