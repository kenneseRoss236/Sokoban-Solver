package solver;

import java.util.*;

public class Heuristic {

    // compute for h(n)
    public double computeHeuristic(Node node, List<Coordinate> goals){

        List<Coordinate> boxes = node.getBoxes();
        int numBoxes = node.getBoxes().size();
        int numGoals = goals.size();
        double[][] costMatrix = new double[numBoxes][numGoals];
        double totalCost = 0.0;

        for (int i = 0; i < numBoxes; i++){
            Coordinate box = boxes.get(i);
            
            for (int j = 0; j < numGoals; j++){
                Coordinate goal = goals.get(j);

                // gets manhattan distance and sets as value 
                costMatrix[i][j] = Math.abs(box.getX() - goal.getX()) + Math.abs(box.getY() - goal.getY());
            }
        }

        int[] assignment = hungarian(costMatrix);

        for(int i = 0; i < numBoxes; i++){
            totalCost += costMatrix[i][assignment[i]];
        }

        return totalCost; 
    }

    //GBFS implementation to test computation speed

    public double computeGBFS(Node node, List<Coordinate> goals) {
        List<Coordinate> boxes = node.getBoxes();
        int numBoxes = node.getBoxes().size();
        int numGoals = goals.size();
        double[][] costMatrix = new double[numBoxes][numGoals];
        double totalCost = 0.0;

        for (int i = 0; i < numBoxes; i++){
            Coordinate box = boxes.get(i);
            
            for (int j = 0; j < numGoals; j++){
                Coordinate goal = goals.get(j);

                // gets manhattan distance and sets as value 
                costMatrix[i][j] = Math.abs(box.getX() - goal.getX());
            }
        }

        int[] assignment = hungarian(costMatrix);

        for(int i = 0; i < numBoxes; i++){
            totalCost += costMatrix[i][assignment[i]];
        }

        return totalCost; 
    }

    
    // small hungarian assignment 
    public static int[] hungarian(double[][] costMatrix) {
        
        int n = costMatrix.length;
        boolean[] rowCover = new boolean[n];
        boolean[] colCover = new boolean[n]; 
        int[][] lineMask = new int[n][n]; // flags indices of zeroes with alternate paths 
        
        // Make a copy for modifications
        double[][] matrix = new double[n][n];
        for (int i = 0; i < n; i++) {
            System.arraycopy(costMatrix[i], 0, matrix[i], 0, n);
        }

        // Row reduction
        for (int i = 0; i < n; i++) {
            double rowMin = getRowMinimum(matrix, i);
            for (int j = 0; j < n; j++) {
                matrix[i][j] -= rowMin;
            }
        }

        // Column reduction
        for (int j = 0; j < n; j++) {
            double colMin = getColMinimum(matrix, j);
            for (int i = 0; i < n; i++) {
                matrix[i][j] -= colMin;
            }
        }

        /*
         *  COVERED ROWS ASSIGNMENT
         *  
         *  (1) cover/draw lines on all rows/cols that have 0s, if n = lines, there is a solution
         *  (2) otherwise, adjust the matrix by performing minimum row/col reduction 
         *  (3) if 0 is covered once, thats the only option for that corresponding index, if 0 is covered twice it is fit for more than one index
         *  
         */


        // mark zeroes in reduced matrix (greedy assignment)
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                // if index contains 0 and corresponding row and col not yet line-flagged,
                if (matrix[i][j] == 0 && !rowCover[i] && !colCover[j]) {
                    lineMask[i][j] = 1; // star this zero
                    rowCover[i] = true; // line-flag row
                    colCover[j] = true; // line-flag col
                }
            }
        }

        // resets row/col line-flags 
        clearCovers(rowCover, colCover);

        /*
         * While loops runs until perferct assignment has been found 
         * 
         * processes: 
         *      
         * 
         */

        int coveredCols = coverStarredColumns(lineMask, colCover);
        while (coveredCols != n){

            // find zeroes unmarked due to greedy assignment 
            Coordinate pos = findUncoveredZero(matrix, rowCover, colCover);
            
            // If no uncovered zero exists, adjust the matrix and try again, otherwise no solution...
            while (pos.getX() == -1 && pos.getY() == -1) {
                adjustMatrix(matrix, rowCover, colCover);
                pos = findUncoveredZero(matrix, rowCover, colCover);
            }

            // found zeroes apart from initially assigned zeroes
            int i = pos.getX(); // row
            int j = pos.getY(); // column
            
            lineMask[i][j] = 2; // make uncovered 0 prime 

            int starCol = findStarInRow(lineMask, i);

            if (starCol != -1) {
                // If a starred zero exists, cover this row and uncover the starred column
                rowCover[i] = true;
                colCover[starCol] = false;
            } else {
                // If no starred zero in the row, augment path starting from this primed zero
                augmentPath(lineMask, i, j);
                clearCovers(rowCover, colCover);
                clearPrimes(lineMask);
            }


            coveredCols = coverStarredColumns(lineMask, colCover);
        }
        
        int[] assignment = new int[n];
        Arrays.fill(assignment, -1);

        // Each starred zero represents a valid assignment (box → goal)
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (lineMask[i][j] == 1) {
                    assignment[i] = j;
                    break;
                }
            }
        }

         // returns box assigned to which goal assignment[box_index] = goal_index
        return assignment;
    }

    // helper method: gets row minimum
    private static double getRowMinimum(double[][] matrix, int row) {
        double min = matrix[row][0]; // start with the first element
        for (int j = 1; j < matrix[row].length; j++) {
            if (matrix[row][j] < min) {
                min = matrix[row][j];
            }
        }
        return min;
    }

    // helper method: gets col minimum
    private static double getColMinimum(double[][] matrix, int col) {
        double min = matrix[0][col];
        for (int i = 1; i < matrix.length; i++) {
            if (matrix[i][col] < min) {
                min = matrix[i][col];
            }
        }
        return min;
    }

    // helper method: clears all row/cols marked with line
    private static void clearCovers(boolean[] rowCover, boolean[] colCover){
        for (int i = 0; i < rowCover.length; i++)
            rowCover[i] = false;
        for (int j = 0; j < colCover.length; j++)
            colCover[j] = false;
    }

    // helper method: for every 1-starred zero in lineMask[][], mark as colCovered or (goal)assigned
    private static int coverStarredColumns(int[][] lineMask, boolean[] colCover) {
        int count = 0;

        for (int i = 0; i < lineMask.length; i++)
            for (int j = 0; j < lineMask[i].length; j++)
                if (lineMask[i][j] == 1)
                    colCover[j] = true;
        for (boolean covered : colCover)
            if (covered) count++;
        return count;
    }

    // helper method: finds zeroes skipped due to greedy assignment 
    private static Coordinate findUncoveredZero(double[][] cost, boolean[] rowCover, boolean[] colCover) {
        int n = cost.length;
        for (int i = 0; i < n; i++) {
            if (rowCover[i]) continue;
            for (int j = 0; j < n; j++) {
                if (!colCover[j] && cost[i][j] == 0) {
                    return new Coordinate(i, j); // return row=i, col=j
                }
            }
        }
        return new Coordinate(-1, -1); // if none found
    } 

    private static void adjustMatrix(double[][] matrix, boolean[] rowCover, boolean[] colCover) {
        // initialize min
        double min = Integer.MAX_VALUE;

        // Find the smallest uncovered element in the matrix
        for (int i = 0; i < matrix.length; i++)
            if (!rowCover[i])
                for (int j = 0; j < matrix[i].length; j++)
                    if (!colCover[j])
                        min = Math.min(min, matrix[i][j]);

        for (int i = 0; i < matrix.length; i++)
            for (int j = 0; j < matrix[i].length; j++) {
                if (rowCover[i] && colCover[j]) // if the element is in a covered row AND a covered column
                    matrix[i][j] += min; // add the min value to it
                else if (!rowCover[i] && !colCover[j]) // if the element is in an uncovered row AND uncovered column
                    matrix[i][j] -= min; // subtract the min value from it
            }
    }

    private static int findStarInRow(int[][] mask, int row) {
        for (int j = 0; j < mask[row].length; j++)
            if (mask[row][j] == 1)
                return j;
        return -1;
    }

    private static int findStarInCol(int[][] mask, int col) {
        for (int i = 0; i < mask.length; i++)
            if (mask[i][col] == 1)
                return i;
        return -1;
    }

    private static int findPrimeInRow(int[][] mask, int row) {
        for (int j = 0; j < mask[row].length; j++)
            if (mask[row][j] == 2)
                return j;
        return -1;
    }

    private static void augmentPath(int[][] mask, int row, int col) {
        // This array will store the sequence of alternating starred (1) and primed (2) zeros
        int[][] path = new int[mask.length * mask.length][2]; 
        int count = 0;

        // Start the path with the initial primed zero found (row, col)
        path[count][0] = row;  
        path[count][1] = col;

        // Build the augmenting path
        while (true) {
            // Find if there is a starred zero in the same column as the current position
            int starRow = findStarInCol(mask, path[count][1]);
            
            if (starRow == -1) break;  // If no star in this column, stop building the path

            // Move to the row of the starred zero
            count++;
            path[count][0] = starRow;  
            path[count][1] = path[count - 1][1];  // column stays the same

            // Find the primed zero in the same row as the starred zero
            int primeCol = findPrimeInRow(mask, path[count][0]);  

            // Move to the column of the primed zero
            count++;
            path[count][0] = path[count - 1][0];  // row stays the same
            path[count][1] = primeCol;
        }

        // Flip the stars and primes along the path
        for (int k = 0; k <= count; k++) {
            int r = path[k][0];
            int c = path[k][1];

            if (mask[r][c] == 1)       // If starred, unstar it
                mask[r][c] = 0;
            else if (mask[r][c] == 2)  // If primed, make it starred
                mask[r][c] = 1;
        }
    }    

    private static void clearPrimes(int[][] mask) {
        for (int i = 0; i < mask.length; i++)
            for (int j = 0; j < mask[i].length; j++)
                if (mask[i][j] == 2)
                    mask[i][j] = 0;
    }

    


}    


