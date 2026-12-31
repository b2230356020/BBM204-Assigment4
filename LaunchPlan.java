import java.util.*;

public class LaunchPlan {

    String name;
    List<Operation> ops;

    public LaunchPlan(String n, List<Operation> o) {
        name = n;
        ops = o;
    }

    /**
     * Computes the earliest possible start times for all operations.
     * You should consider dependency constraints between operations.
     */
    public int[] earliest() {
        // TODO: Implement topological sorting + scheduling

        int[] beginTimes = new int[ops.size()];
        int[] inDegree = new int[ops.size()];
        List<List<Integer>> adj = new ArrayList<>();

        for (int i = 0; i < ops.size(); i++) {
            adj.add(new ArrayList<>());
        }

        for (Operation op : ops) {
            for (int prereq : op.prereq) {
                adj.get(prereq).add(op.code);
                inDegree[op.code]++;
            }
        }

        Queue<Integer> queue = new LinkedList<>();

        for (int i = 0; i < ops.size(); i++) {
            if (inDegree[i] == 0) {
                queue.add(i);
                beginTimes[i] = 0;
            }
        }

        while (!queue.isEmpty()) {
            int current = queue.poll();
            int currentFinishTime = beginTimes[current] + ops.get(current).time;

            for (int neighbor : adj.get(current)) {
                beginTimes[neighbor] = Math.max(beginTimes[neighbor], currentFinishTime);
                inDegree[neighbor]--;

                if (inDegree[neighbor] == 0) {
                    queue.add(neighbor);
                }
            }
        }

        return beginTimes;
    }

    /**
     * Computes total time required to complete all operations.
     */
    public int total(int[] schedule) {
        // TODO: Compute maximum finish time

        int maxTime = 0;

        for (int i = 0; i < ops.size(); i++) {
            int finishTime = schedule[i] + ops.get(i).time;
            if (finishTime > maxTime) {
                maxTime = finishTime;
            }
        }
        return maxTime;
    }

    /**
     * Helper function to print separator line
     */
    public static void printLine(int n) {
        for (int i = 0; i < n; i++) System.out.print("-");
        System.out.println();
    }

    /**
     * Prints the launch plan timeline in required format.
     */
    public void print() {

        int[] schedule = earliest();

        int width = 65;

        printLine(width);
        System.out.println("Launch Plan: " + name);
        printLine(width);

        // Header
        System.out.printf("%-8s%-35s%-8s%-8s\n", "Code", "Operation", "Begin", "Finish");

        printLine(width);

        // TODO:
        // Print each operation with:
        // code, label, start time, finish time

        for (Operation op : ops) {
            int begin = schedule[op.code];
            int finish = begin + op.time;
            System.out.printf("%-8d%-35s%-8d%-8d\n", op.code, op.label, begin, finish);
        }

        printLine(width);

        // TODO:
        // Print total duration in format:
        // Launch-ready in X hour(s).

        int totalTime = total(schedule);
        System.out.println("Launch-ready in " + totalTime + " hour(s).");

        printLine(width);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LaunchPlan)) return false;

        LaunchPlan other = (LaunchPlan) o;

        return name.equals(other.name) && ops.equals(other.ops);
    }
}