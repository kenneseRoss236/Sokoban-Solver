package solver;



public class SokoBot {

  public String solveSokobanPuzzle(int width, int height, char[][] mapData, char[][] itemsData) {
    /*
     * YOU NEED TO REWRITE THE IMPLEMENTATION OF THIS METHOD TO MAKE THE BOT SMARTER
     */
    /*
     * Default stupid behavior: Think (sleep) for 3 seconds, and then return a
     * sequence
     * that just moves left and right repeatedly.
     */
      try {
        Thread.sleep(3000);
      } catch (Exception ex) {
        ex.printStackTrace();
      }
      return "lrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlrlr";
    }

  
  //trace path method helper
    
  // iterative version
  public String getPath1(Node goalState) {
      StringBuilder path = new StringBuilder();
      Node current = goalState;
      
      while (current.getParent() != null) {
          path.insert(0, current.getMove()); // Add moves in reverse order
          current = current.getParent();
      }
      
      return path.toString();
  }

  // recursive version
  public String getPath2(Node goalState) {

    if (goalState.getParent() == null){ // starting node
      return ""; 
    }

    return getPath2(goalState.getParent()) + goalState.getMove();
  }
 

}


