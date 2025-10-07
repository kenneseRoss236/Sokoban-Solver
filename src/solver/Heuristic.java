package solver;

import java.util.*;

public class Heuristic {

    // compute for h(n)
    public int computeHeuristic(Node node, List<Coordinate> goals){

        List<Coordinate> boxes = node.getBoxes();
        int numBoxes = node.getBoxes().size();
        int numGoals = goals.size();
        int[][] costMatrix = new int[numBoxes][numGoals];

        for (int i = 0; i < numBoxes; i++){
            Coordinate box = boxes.get(i);
            
            for (int j = 0; j < numGoals; j++){
                Coordinate goal = goals.get(j);

                // gets manhattan distance and sets as value 
                costMatrix[i][j] = Math.abs(box.getX() - goal.getX()) + Math.abs(box.getY() - goal.getY());
            }
        }

        int[] assignment = hungarian(costMatrix);

        int totalCost = 0;

        for(int i = 0; i < numBoxes -1; i++){
            totalCost = totalCost + costMatrix[i][assignment[i]];
        }

        return totalCost; 
    }

    // small hungarian assignment 
    public static int[] hungarian(int[][] costMatrix) {
        
        int n = costMatrix.length;
        
        // Make a copy for modifications
        int[][] matrix = new int[n][n];
        for (int i = 0; i < n; i++) {
            System.arraycopy(costMatrix[i], 0, matrix[i], 0, n);
        }

        // Row reduction
        for (int i = 0; i < n; i++) {
            int rowMin = getRowMinimum(matrix, i);
            for (int j = 0; j < n; j++) {
                matrix[i][j] -= rowMin;
            }
        }

        // Column reduction
        for (int j = 0; j < n; j++) {
            int colMin = getColMinimum(matrix, j);
            for (int i = 0; i < n; i++) {
                matrix[i][j] -= colMin;
            }
        }

        /*---------------- TEMP ASSIGNMENT ALG -----------------
         * 
         * Currently: min costs per box per goal are greedy/brute forcedly assigned
         * inaccurate pa sha, some boxes get left out or blocked 
         * 
         * To do: implement hungarian min cost method
         * 
        */
                
        // Assignment using reduced matrix
        boolean[] rowUsed = new boolean[n];
        boolean[] colUsed = new boolean[n];
        int[] assignment = new int[n];
        Arrays.fill(assignment, -1);

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (matrix[i][j] == 0 && !rowUsed[i] && !colUsed[j]) {
                    assignment[i] = j;
                    rowUsed[i] = true;
                    colUsed[j] = true;
                    break;
                }
            }
        }

        // returns box assigned to which goal assignment[box_index] = goal_index
        return assignment;
    }

    // helper method
    public static int getRowMinimum(int[][] matrix, int row) {
        int min = matrix[row][0]; // start with the first element
        for (int j = 1; j < matrix[row].length; j++) {
            if (matrix[row][j] < min) {
                min = matrix[row][j];
            }
        }
        return min;
    }

    // helper method
    public static int getColMinimum(int[][] matrix, int col) {
        int min = matrix[0][col];
        for (int i = 1; i < matrix.length; i++) {
            if (matrix[i][col] < min) {
                min = matrix[i][col];
            }
        }
        return min;
    }

}

