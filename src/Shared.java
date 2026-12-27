import java.io.File;
import java.io.FileNotFoundException;
import java.util.HashMap;
import java.util.Scanner;

class Node {
    double lon;
    double lat;
    int uses;

    Node(double lon, double lat, int uses) {
        this.lon = lon;
        this.lat = lat;
        this.uses = uses;
    }
}

class Edge {
    String source;
    String target;
    String name;
    String geometry;

    Edge(String source, String target, String name, String geometry) {
        this.source = source;
        this.target = target;
        this.name = name;
        this.geometry = geometry;
    }
}

class Graph {
    HashMap<String, Node> nodes = new HashMap<>();
    HashMap<String, Edge> edges = new HashMap<>();
}

class ImportGraph {
    public static Graph importGraph(String pathToNodes, String pathToEdges) throws FileNotFoundException {
        Graph graph = new Graph();

        File fileNodes = new File(pathToNodes);
        File fileEdges = new File(pathToEdges);

        Scanner readerNodes = new Scanner(fileNodes);
        String[] namesNodes = readerNodes.nextLine().split(",");

        while(readerNodes.hasNextLine())

        {
            String[] line = readerNodes.nextLine().split(",");
            String id = line[0];
            double lon = Double.parseDouble(line[1]);
            double lat = Double.parseDouble(line[2]);
            int uses = Integer.parseInt(line[3]);
            graph.nodes.put(id, new Node(lon, lat, uses));
            System.out.println(id);
        }

        readerNodes.close();

        Scanner readerEdges = new Scanner(fileEdges);
        String[] namesEdges = readerEdges.nextLine().split(",");

        while(readerEdges.hasNextLine())

        {
            String[] line = readerEdges.nextLine().split(",");
            String id = line[0];
            String source = line[1];
            String target = line[2];
            String name = line[3];
            String geometry = line[4];
            graph.edges.put(id, new Edge(source, target, name, geometry));
            System.out.println(id);
        }

        readerEdges.close();

        return graph;
    }
}

class Dijkstra {

}
