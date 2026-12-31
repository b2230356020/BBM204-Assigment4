import java.util.*;

public class SpaceportTransitPlanner {

    Map<Station, Station> prev = new HashMap<>();
    Map<String, Double> cost = new HashMap<>();

    double dist(Station a, Station b) {
        double dx = a.p.x - b.p.x;
        double dy = a.p.y - b.p.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    void addUndirected(Station a, Station b, double speed) {
        // TODO: Add bidirectional walking edge

        double time = dist(a, b) / speed;
        a.edges.add(new Edge(b, time));
        b.edges.add(new Edge(a, time));
    }

    void addDirected(Station a, Station b, double speed) {
        // TODO: Add directed shuttle edge

        double time = dist(a, b) / speed;
        a.edges.add(new Edge(b, time));
    }

    public List<RouteInstruction> solve(SpaceportTransitNetwork net) {
        List<RouteInstruction> route = new ArrayList<>();

        // TODO:
        // 1. Build graph
        // 2. Add walking edges
        // 3. Add directed shuttle edges
        // 4. Run Dijkstra
        // 5. Reconstruct path

        List<Station> allStations = new ArrayList<>();
        allStations.add(net.start);
        allStations.add(net.end);

        for (ShuttleCorridor sc : net.corridors) {
            allStations.addAll(sc.stations);
        }

        for (int i = 0; i < allStations.size(); i++) {
            for (int j = i + 1; j < allStations.size(); j++) {
                addUndirected(allStations.get(i), allStations.get(j), net.walkSpeed);
            }
        }

        for (ShuttleCorridor sc : net.corridors) {
            for (int i = 0; i < sc.stations.size() - 1; i++) {
                addDirected(sc.stations.get(i), sc.stations.get(i + 1), net.shuttleSpeed);
            }
        }

        for (Station s : allStations) {
            cost.put(s.name, Double.MAX_VALUE);
        }

        cost.put(net.start.name, 0.0);

        PriorityQueue<Edge> pq = new PriorityQueue<>();
        pq.add(new Edge(net.start, 0.0));

        Map<String, Boolean> usedShuttle = new HashMap<>();

        while (!pq.isEmpty()) {
            Edge current = pq.poll();
            Station u = current.to;
            double uCost = current.w;

            if (uCost > cost.get(u.name)) continue;

            if (u == net.end) break;

            for (Edge edge : u.edges) {
                Station v = edge.to;
                double weight = edge.w;
                double newCost = uCost + weight;

                if (newCost < cost.get(v.name)) {
                    cost.put(v.name, newCost);
                    prev.put(v, u);

                    double expectedShuttleTime = dist(u, v) / net.shuttleSpeed;
                    boolean isShuttle = Math.abs(weight - expectedShuttleTime) < 1e-6;
                    usedShuttle.put(v.name, isShuttle);

                    pq.add(new Edge(v, newCost));
                }
            }
        }

        Station curr = net.end;
        Stack<RouteInstruction> path = new Stack<>();

        while (curr != null && curr != net.start) {
            Station p = prev.get(curr);

            if (p == null) break;

            double time = cost.get(curr.name) - cost.get(p.name);
            boolean isShuttle = usedShuttle.getOrDefault(curr.name, false);
            path.push(new RouteInstruction(p.name, curr.name, time, isShuttle));

            curr = p;
        }

        while (!path.isEmpty()) {
            route.add(path.pop());
        }

        return route;
    }

    public void print(List<RouteInstruction> r) {
        // TODO: Print route exactly in required format

        double totalTime = 0;

        for (RouteInstruction inst : r) {
            totalTime += inst.t;
        }

        System.out.printf(Locale.US, "Fastest route takes %d minute(s).\n", Math.round(totalTime));
        System.out.println("Route Instructions");

        for(int i = 0; i < 18; i++) System.out.print("-");
        System.out.println();

        int step = 1;

        for (RouteInstruction inst : r) {
            String type = inst.shuttle ? "Take the shuttle" : "Walk";
            System.out.printf(Locale.US, "%d. %s from \"%s\" to \"%s\" for %.2f minutes.\n",
                    step++, type, inst.a, inst.b, inst.t);
        }
    }
}