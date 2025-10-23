package solver;

import java.util.*;

//Hi ren eto pala yung bagong heuristic na mas mabilis pa kay lightning mcqueen

public class Heuristic {

    // compute for h(n)
    public double computeHeuristic(Node node, List<Coordinate> goals) {
        List<Coordinate> boxes = node.getBoxes();

        // base cost
        double totalCost = computeMinCostMatching(boxes, goals);

        // try adding penalty for boxes not on goals
        int boxesOffGoal = 0;
        Set<Coordinate> goalSet = new HashSet<>(goals);
        for (Coordinate box : boxes) {
            if (!goalSet.contains(box)) {
                boxesOffGoal++;
            }
        }

        // small penalty to encourage getting boxes on goals
        totalCost += boxesOffGoal * 0.5;

        return totalCost;
    }

    // Min-cost matching using greedy approach with sorting
    private double computeMinCostMatching(List<Coordinate> boxes, List<Coordinate> goals) {

        // edge case
        if (boxes.isEmpty() || goals.isEmpty()) return 0.0;
        
        double totalCost = 0.0;

        List<Coordinate> sortedBoxes = new ArrayList<>(boxes);
        List<Coordinate> sortedGoals = new ArrayList<>(goals);

        // sort both lists to ensure consistent ordering
        sortedBoxes.sort(Comparator.comparingInt(Coordinate::getX).thenComparingInt(Coordinate::getY));
        sortedGoals.sort(Comparator.comparingInt(Coordinate::getX).thenComparingInt(Coordinate::getY));
    
        // ensures each goal is only used once
        boolean[] assignedGoals = new boolean[sortedGoals.size()];

        // For each box in the sorted order, find the closest unassigned goal
        for (Coordinate box : sortedBoxes) {
            double minDistance = Double.MAX_VALUE; // Start with maximum possible distance
            int bestGoalIndex = -1; // Track which goal is the best match

            // Find the closest
            // unassigned goal for this box
            for (int j = 0; j < sortedGoals.size(); j++) {

                // only consider unassigned goals
                if (!assignedGoals[j]) { 
                    Coordinate goal = sortedGoals.get(j);
                    double distance = Math.abs(box.getX() - goal.getX()) + Math.abs(box.getY() - goal.getY()); // Manhattan distance bretween box and goal

                    // update best goal if this one is closer
                    if (distance < minDistance) {
                        minDistance = distance;
                        bestGoalIndex = j; // tracks index of minimum distance
                    }
                }
            }

            // assign the box to its best matching goal
            if (bestGoalIndex != -1) {
                totalCost += minDistance; // add assignment cost to total cost
                assignedGoals[bestGoalIndex] = true; // mark this goal as assigned
            }
        }

        return totalCost;
    }
}    


