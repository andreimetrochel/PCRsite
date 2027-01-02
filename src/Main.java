import java.util.*;
import java.io.*;

public class Main {
    public static void main(String[] args) throws IOException, ClassNotFoundException {

        Graph SPb = new Graph();
        String pathToNodes = "C:\\Users\\avb\\PCR Site project\\Main\\Non-delete_map\\Graphs\\nodes_SPb_footways.csv";
        String pathToEdges = "C:\\Users\\avb\\PCR Site project\\Main\\Non-delete_map\\Graphs\\edges_SPb_footways.csv";
        SPb.importGraph(pathToNodes, pathToEdges);
        System.out.println("Ready!");

        Scanner in = new Scanner(System.in);

        //Input of coordinates
        Node startNode = Node.input(in.nextLine());
        Node finishNode = Node.input(in.nextLine());

        //Finding of the nearest road
        String nearest_start_ID = SPb.toNearestEdge(startNode.getLat(), startNode.getLon(), "start");
        String nearest_finish_ID = SPb.toNearestEdge(finishNode.getLat(), finishNode.getLon(), "finish");

        System.out.println(nearest_start_ID);
        System.out.println(nearest_finish_ID);

        System.out.println(Geo.Haversine(startNode.getLat(), startNode.getLon(), finishNode.getLat(), finishNode.getLon()));

        System.out.println(SPb.Dijkstra("start", "finish"));
    }
}