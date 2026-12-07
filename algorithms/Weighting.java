package algorithms;

import exceptions.RelationshipException;
import models.Graph;

import java.util.function.DoubleUnaryOperator;

/*
HOW should a relationship weight be read when an algorithm needs a DISTANCE?

    UNWEIGHTED -> every relationship costs 1 (only the number of hops matters)
    WEIGHTED   -> the weight IS the distance   (km, minutes, cost...)
    INVERSE    -> the weight is a STRENGTH, so distance = 1 / weight (friendship 10 = very close -> distance 0.1)
*/

public enum Weighting {

    // Values that correspond to the type of weight
    UNWEIGHTED(w -> 1.0),
    WEIGHTED(w -> w),
    INVERSE(w -> 1.0 / w);

    // Variable that stores the formula of this option. It's final, so it never changes
    // Since we used functional programming, we have to use a DoubleUnaryOperator    
    private final DoubleUnaryOperator toDistance;

    Weighting(DoubleUnaryOperator toDistance) {
        this.toDistance = toDistance;
    }

    // Raw weight -> distance
    public double toDistance(double weight) {
        return toDistance.applyAsDouble(weight);
    }

    /*
    Distance of moving from -> to, following the given Direction.
    Throws if the result can't be used by Dijkstra (negative, NaN or infinite).
    */
    public <T> double distance(Graph<T> graph, T from, T to, Direction direction) {
        if (this == UNWEIGHTED) return 1.0; // no need to read the weight

        double weight = direction.weight(graph, from, to);
        double distance = toDistance(weight);
        if (distance < 0 || Double.isNaN(distance) || Double.isInfinite(distance)) {
            throw RelationshipException.invalidDistance(from, to, weight);
        }
        return distance;
    }
}
