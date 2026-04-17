package org.example.Graph;
import static java.util.Objects.hash;

public record Edge(int source, int destination, int weight) {

    @Override
    public int hashCode() {
        return hash(source + destination + weight);
    }
}
