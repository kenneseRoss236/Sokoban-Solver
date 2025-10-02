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
  public String getPath(Node goalState) {
        StringBuilder path = new StringBuilder();
        Node current = goalState;

        while (current.getParent() != null) {
            path.append(current.getMove());
            current = current.getParent();
        }

        return path.reverse().toString();
    }

  // recursive version
  public String getPath2(Node goalState) {
    String path = "";

    if (goalState.getParent() == null){
      return path;
    }
    else{
      path = getPath(goalState.getParent()) + goalState.getMove();
      return path;
    }

  }
 

}


