package minimax;

import java.util.ArrayList;

public class World
{
	private String[][] board = null;
	private int rows = 7;
	private int columns = 5;
	private int myColor = 0;
	private ArrayList<String> availableMoves = null;
	private ArrayList<String> emptyPlaces = new ArrayList<String>();
	private int rookBlocks = 3;		// rook can move towards <rookBlocks> blocks in any vertical or horizontal direction
	private int nLeaf = 0;
	private int nBranches = 0;
	private int noPrize = 9;
	protected int scoreWhite = 0;
	protected int scoreBlack = 0;
	
	private String bestMove = null;
	
	public float weightPiece ;
	public float weightPosition ;
	public float weightPresent ;
	public float weightActual; //revisit
	public float weightAvailability;
	public float weightFork;
	public float weightThreaten;

	
	public World()
	{
		board = new String[rows][columns];
		
		/* represent the board
		
		BP|BR|BK|BR|BP
		BP|BP|BP|BP|BP
		--|--|--|--|--
		P |P |P |P |P 
		--|--|--|--|--
		WP|WP|WP|WP|WP
		WP|WR|WK|WR|WP
		*/
		
		// initialization of the board
		for(int i=0; i<rows; i++)
			for(int j=0; j<columns; j++)
				board[i][j] = " ";
		
		// setting the black player's chess parts
		
		// black pawns
		for(int j=0; j<columns; j++)
			board[1][j] = "BP";
		
		board[0][0] = "BP";
		board[0][columns-1] = "BP";
		
		// black rooks
		board[0][1] = "BR";
		board[0][columns-2] = "BR";
		
		// black king
		board[0][columns/2] = "BK";
		
		// setting the white player's chess parts
		
		// white pawns
		for(int j=0; j<columns; j++)
			board[rows-2][j] = "WP";
		
		board[rows-1][0] = "WP";
		board[rows-1][columns-1] = "WP";
		
		// white rooks
		board[rows-1][1] = "WR";
		board[rows-1][columns-2] = "WR";
		
		// white king
		board[rows-1][columns/2] = "WK";
		
		// setting the prizes
		for(int j=0; j<columns; j++)
			board[rows/2][j] = "P";
		
		availableMoves = new ArrayList<String>();
	}
	
	public void setMyColor(int myColor)
	{
		this.myColor = myColor;
	}
	
	public String selectAction()
	{
		long start = System.currentTimeMillis();
		availableMoves = new ArrayList<String>();
		boolean isBlack;
		// keeping track of the branch factor
		nBranches += availableMoves.size();
		if(myColor == 0)		// I am the white player
		{
			this.whiteMoves(board);
			isBlack = false;
		}
		else					// I am the black player
		{
			this.blackMoves(board);
			isBlack = true;
		}
		bestMove = null;
		boolean toPrune = true;
		minimaxAlphaBeta(0, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY, board, isBlack, 5, scoreWhite, scoreBlack, toPrune);
		//minimax(0, board, isBlack, 4);
		long end = System.currentTimeMillis();
		if(end - start > 3800) {
			System.out.println("Exceeded Time limit");
		}
		return bestMove;
	}
	
	private void whiteMoves(String[][] board)
	{
		String firstLetter = "";
		String secondLetter = "";
		String move = "";
		String emptyPlace = "";
				
		for(int i=0; i<rows; i++)
		{
			for(int j=0; j<columns; j++)
			{
				firstLetter = Character.toString(board[i][j].charAt(0));
				
				// if it there is not a white chess part in this position then keep on searching
				if(firstLetter.equals("B") || firstLetter.equals("P"))
					continue;
				else if(firstLetter.equals(" "))
				{
					emptyPlace = Integer.toString(i) + Integer.toString(j);
					emptyPlaces.add(emptyPlace);
					continue;
				}
				// check the kind of the white chess part
				secondLetter = Character.toString(board[i][j].charAt(1));
				
				if(secondLetter.equals("P"))	// it is a pawn
				{
					
					// check if it can move one vertical position ahead
					firstLetter = Character.toString(board[i-1][j].charAt(0));
					
					if(firstLetter.equals(" ") || firstLetter.equals("P"))
					{
						move = Integer.toString(i) + Integer.toString(j) + 
							   Integer.toString(i-1) + Integer.toString(j);
						
						availableMoves.add(move);
					}
					
					// check if it can move crosswise to the left
					if(j!=0 && i!=0)
					{
						firstLetter = Character.toString(board[i-1][j-1].charAt(0));						
						if(!(firstLetter.equals("W") || firstLetter.equals(" ") || firstLetter.equals("P"))) {
							move = Integer.toString(i) + Integer.toString(j) + 
									   Integer.toString(i-1) + Integer.toString(j-1);
								
							availableMoves.add(move);
						}											
					}
					
					// check if it can move crosswise to the right
					if(j!=columns-1 && i!=0)
					{
						firstLetter = Character.toString(board[i-1][j+1].charAt(0));
						if(!(firstLetter.equals("W") || firstLetter.equals(" ") || firstLetter.equals("P"))) {
							
							move = Integer.toString(i) + Integer.toString(j) + 
									   Integer.toString(i-1) + Integer.toString(j+1);							
							availableMoves.add(move);
						}
					}
				}
				else if(secondLetter.equals("R"))	// it is a rook
				{
					// check if it can move upwards
					for(int k=0; k<rookBlocks; k++)
					{
						if((i-(k+1)) < 0)
							break;
						
						firstLetter = Character.toString(board[i-(k+1)][j].charAt(0));
						
						if(firstLetter.equals("W"))
							break;
						
						move = Integer.toString(i) + Integer.toString(j) + 
							   Integer.toString(i-(k+1)) + Integer.toString(j);
						
						availableMoves.add(move);
						
						// prevent detouring a chesspart to attack the other
						if(firstLetter.equals("B") || firstLetter.equals("P"))
							break;
					}
					
					// check if it can move downwards
					for(int k=0; k<rookBlocks; k++)
					{
						if((i+(k+1)) == rows)
							break;
						
						firstLetter = Character.toString(board[i+(k+1)][j].charAt(0));
						
						if(firstLetter.equals("W"))
							break;
						
						move = Integer.toString(i) + Integer.toString(j) + 
							   Integer.toString(i+(k+1)) + Integer.toString(j);
						
						availableMoves.add(move);
						
						// prevent detouring a chesspart to attack the other
						if(firstLetter.equals("B") || firstLetter.equals("P"))
							break;
					}
					
					// check if it can move on the left
					for(int k=0; k<rookBlocks; k++)
					{
						if((j-(k+1)) < 0)
							break;
						
						firstLetter = Character.toString(board[i][j-(k+1)].charAt(0));
						
						if(firstLetter.equals("W"))
							break;
						
						move = Integer.toString(i) + Integer.toString(j) + 
							   Integer.toString(i) + Integer.toString(j-(k+1));
						
						availableMoves.add(move);
						
						// prevent detouring a chesspart to attack the other
						if(firstLetter.equals("B") || firstLetter.equals("P"))
							break;
					}
					
					// check of it can move on the right
					for(int k=0; k<rookBlocks; k++)
					{
						if((j+(k+1)) == columns)
							break;
						
						firstLetter = Character.toString(board[i][j+(k+1)].charAt(0));
						
						if(firstLetter.equals("W"))
							break;
						
						move = Integer.toString(i) + Integer.toString(j) + 
							   Integer.toString(i) + Integer.toString(j+(k+1));
						
						availableMoves.add(move);
						
						// prevent detouring a chesspart to attack the other
						if(firstLetter.equals("B") || firstLetter.equals("P"))
							break;
					}
				}
				else // it is the king
				{
					// check if it can move upwards
					if((i-1) >= 0)
					{
						firstLetter = Character.toString(board[i-1][j].charAt(0));
						
						if(!firstLetter.equals("W"))
						{
							move = Integer.toString(i) + Integer.toString(j) + 
								   Integer.toString(i-1) + Integer.toString(j);
								
							availableMoves.add(move);	
						}
					}
					
					// check if it can move downwards
					if((i+1) < rows)
					{
						firstLetter = Character.toString(board[i+1][j].charAt(0));
						
						if(!firstLetter.equals("W"))
						{
							move = Integer.toString(i) + Integer.toString(j) + 
								   Integer.toString(i+1) + Integer.toString(j);
								
							availableMoves.add(move);	
						}
					}
					
					// check if it can move on the left
					if((j-1) >= 0)
					{
						firstLetter = Character.toString(board[i][j-1].charAt(0));
						
						if(!firstLetter.equals("W"))
						{
							move = Integer.toString(i) + Integer.toString(j) + 
								   Integer.toString(i) + Integer.toString(j-1);
								
							availableMoves.add(move);	
						}
					}
					
					// check if it can move on the right
					if((j+1) < columns)
					{
						firstLetter = Character.toString(board[i][j+1].charAt(0));
						
						if(!firstLetter.equals("W"))
						{
							move = Integer.toString(i) + Integer.toString(j) + 
								   Integer.toString(i) + Integer.toString(j+1);
								
							availableMoves.add(move);	
						}
					}
				}			
			}	
		}
	}
	
	private void blackMoves(String[][] board)
	{
		String firstLetter = "";
		String secondLetter = "";
		String move = "";
		String emptyPlace = "";
		
		for(int i=0; i<rows; i++)
		{
			for(int j=0; j<columns; j++)
			{
				firstLetter = Character.toString(board[i][j].charAt(0));
				
				// if it there is not a white chess part in this position then keep on searching
				if(firstLetter.equals("W") || firstLetter.equals("P"))
					continue;
				else if(firstLetter.equals(" "))
				{
					emptyPlace = Integer.toString(i) + Integer.toString(j);
					emptyPlaces.add(emptyPlace);
					continue;
				}
				
				// check the kind of the white chess part
				secondLetter = Character.toString(board[i][j].charAt(1));
				
				if(secondLetter.equals("P"))	// it is a pawn
				{
					
					// check if it can move one vertical position ahead
					firstLetter = Character.toString(board[i+1][j].charAt(0));
					
					if(firstLetter.equals(" ") || firstLetter.equals("P"))
					{
						move = Integer.toString(i) + Integer.toString(j) + 
							   Integer.toString(i+1) + Integer.toString(j);
						
						availableMoves.add(move);
					}
					
					// check if it can move crosswise to the left
					if(j!=0 && i!=rows-1)
					{
						firstLetter = Character.toString(board[i+1][j-1].charAt(0));
						
						if(!(firstLetter.equals("B") || firstLetter.equals(" ") || firstLetter.equals("P"))) {
							move = Integer.toString(i) + Integer.toString(j) + 
									   Integer.toString(i+1) + Integer.toString(j-1);
								
							availableMoves.add(move);
						}																	
					}
					
					// check if it can move crosswise to the right
					if(j!=columns-1 && i!=rows-1)
					{
						firstLetter = Character.toString(board[i+1][j+1].charAt(0));
						
						if(!(firstLetter.equals("B") || firstLetter.equals(" ") || firstLetter.equals("P"))) {
							move = Integer.toString(i) + Integer.toString(j) + 
									   Integer.toString(i+1) + Integer.toString(j+1);
								
							availableMoves.add(move);
						}
							
						
						
					}
				}
				else if(secondLetter.equals("R"))	// it is a rook
				{
					// check if it can move upwards
					for(int k=0; k<rookBlocks; k++)
					{
						if((i-(k+1)) < 0)
							break;
						
						firstLetter = Character.toString(board[i-(k+1)][j].charAt(0));
						
						if(firstLetter.equals("B"))
							break;
						
						move = Integer.toString(i) + Integer.toString(j) + 
							   Integer.toString(i-(k+1)) + Integer.toString(j);
						
						availableMoves.add(move);
						
						// prevent detouring a chesspart to attack the other
						if(firstLetter.equals("W") || firstLetter.equals("P"))
							break;
					}
					
					// check if it can move downwards
					for(int k=0; k<rookBlocks; k++)
					{
						if((i+(k+1)) == rows)
							break;
						
						firstLetter = Character.toString(board[i+(k+1)][j].charAt(0));
						
						if(firstLetter.equals("B"))
							break;
						
						move = Integer.toString(i) + Integer.toString(j) + 
							   Integer.toString(i+(k+1)) + Integer.toString(j);
						
						availableMoves.add(move);
						
						// prevent detouring a chesspart to attack the other
						if(firstLetter.equals("W") || firstLetter.equals("P"))
							break;
					}
					
					// check if it can move on the left
					for(int k=0; k<rookBlocks; k++)
					{
						if((j-(k+1)) < 0)
							break;
						
						firstLetter = Character.toString(board[i][j-(k+1)].charAt(0));
						
						if(firstLetter.equals("B"))
							break;
						
						move = Integer.toString(i) + Integer.toString(j) + 
							   Integer.toString(i) + Integer.toString(j-(k+1));
						
						availableMoves.add(move);
						
						// prevent detouring a chesspart to attack the other
						if(firstLetter.equals("W") || firstLetter.equals("P"))
							break;
					}
					
					// check of it can move on the right
					for(int k=0; k<rookBlocks; k++)
					{
						if((j+(k+1)) == columns)
							break;
						
						firstLetter = Character.toString(board[i][j+(k+1)].charAt(0));
						
						if(firstLetter.equals("B"))
							break;
						
						move = Integer.toString(i) + Integer.toString(j) + 
							   Integer.toString(i) + Integer.toString(j+(k+1));
						
						availableMoves.add(move);
						
						// prevent detouring a chesspart to attack the other
						if(firstLetter.equals("W") || firstLetter.equals("P"))
							break;
					}
				}
				else // it is the king
				{
					// check if it can move upwards
					if((i-1) >= 0)
					{
						firstLetter = Character.toString(board[i-1][j].charAt(0));
						
						if(!firstLetter.equals("B"))
						{
							move = Integer.toString(i) + Integer.toString(j) + 
								   Integer.toString(i-1) + Integer.toString(j);
								
							availableMoves.add(move);	
						}
					}
					
					// check if it can move downwards
					if((i+1) < rows)
					{
						firstLetter = Character.toString(board[i+1][j].charAt(0));
						
						if(!firstLetter.equals("B"))
						{
							move = Integer.toString(i) + Integer.toString(j) + 
								   Integer.toString(i+1) + Integer.toString(j);
								
							availableMoves.add(move);	
						}
					}
					
					// check if it can move on the left
					if((j-1) >= 0)
					{
						firstLetter = Character.toString(board[i][j-1].charAt(0));
						
						if(!firstLetter.equals("B"))
						{
							move = Integer.toString(i) + Integer.toString(j) + 
								   Integer.toString(i) + Integer.toString(j-1);
								
							availableMoves.add(move);	
						}
					}
					
					// check if it can move on the right
					if((j+1) < columns)
					{
						firstLetter = Character.toString(board[i][j+1].charAt(0));
						
						if(!firstLetter.equals("B"))
						{
							move = Integer.toString(i) + Integer.toString(j) + 
								   Integer.toString(i) + Integer.toString(j+1);
								
							availableMoves.add(move);	
						}
					}
				}			
			}	
		}
	}
	
	private void forwardSymmetricPrunning(String[][] board) 
	{
		for(int i=0; i<7; i++) {
			for (int j=0; j<Math.floor(5/2); j++) {
				if(!(board[i][j] == board[i][4-j]))
					return;
			}
		}
		for(int i=0; i<availableMoves.size(); i++) {
			if(Character.getNumericValue(availableMoves.get(i).charAt(3)) == 3 || Character.getNumericValue(availableMoves.get(i).charAt(3)) == 4){
				availableMoves.remove(i);
			}
		}	
	}
	
	// Move sorting based on valuation of each move, best moves should be examined first in ordr to help alpha-beta prunning be more efficient
	// Moves are sorted with captures first, then moves near the center, then the other moves
	private void sortMoves() {
		String pieceToLandOn = null;
		String pieceTo = null;
		// Data struct to sort
		class TempNode{
			String move;
			double valuation;
			
			public TempNode(String move2, double d) {
				this.move = move2;
				this.valuation = d;
			}
		}
		
		ArrayList<TempNode> sortedMoves = new ArrayList<TempNode>();
		for (String move : availableMoves) {
			pieceToLandOn = board[Integer.parseInt(String.valueOf(move.charAt(2)))][Integer.parseInt(String.valueOf(move.charAt(3)))];
			pieceTo = move.substring(2, 4);
			double piecePoints = 0;
			double locPoints = 4;
			if (!pieceToLandOn.equals(" ")) {
				// About to capture a present
				if(pieceToLandOn.charAt(0)=='P') {
					piecePoints=3;
				}
				// About to capture a pawn
				else if(pieceToLandOn.charAt(1)=='P') {
					piecePoints=4;
				}
				// About to capture a rook
				else if(pieceToLandOn.charAt(1)=='R') {
					piecePoints=6;
				}
				// About to capture a king
				else if(pieceToLandOn.charAt(1)=='K') {
					piecePoints=10;
				}
			}
			// Evaluate location of move target
			locPoints -= Math.sqrt( (Math.pow(3-Character.getNumericValue(pieceTo.charAt(0)),2)) + (Math.pow(2-Character.getNumericValue(pieceTo.charAt(1)),2)));
			TempNode newMove = new TempNode(move, locPoints+piecePoints);
			int i = 0;
			while(i < sortedMoves.size()) {
				TempNode moveNode = sortedMoves.get(i);
				if (moveNode.valuation < newMove.valuation) {
					break;
				}
				i++;
			}
			sortedMoves.add(i, newMove);
		}
		availableMoves.clear();
		for (int i=0; i<sortedMoves.size(); i++) {
			TempNode move = sortedMoves.get(i);
			availableMoves.add(move.move);
		}
	}
	
	// Minimax algorithm to return best move with a-b pruning
	private float minimaxAlphaBeta(int depth, float alpha, float beta, String[][] board, boolean isBlack, int maxDepth, int scoreWhite, int scoreBlack, boolean prune)
	{
		nBranches++;
		// Clear available moves
    	availableMoves.clear();
	    if(isBlack) 
    		blackMoves(board);
    	else
    		whiteMoves(board);
	    forwardSymmetricPrunning(board);
	    sortMoves();
	    // Terminating condition. i.e leaf node is reached
	    if (depth == maxDepth || checkWinner(board, scoreWhite, scoreBlack)!=3) {
	    	nLeaf++;
	        return heuristic(board, isBlack, scoreWhite, scoreBlack,depth, availableMoves);
	    }
	    ArrayList<String> availMovesTmp = new ArrayList<String>();
	    for (int i=0; i<availableMoves.size(); i++) {
	    	availMovesTmp.add(availableMoves.get(i));
	    }
	    // If current move is maximizer, find the maximum attainable
	    // value
	    float maxEval = Float.NEGATIVE_INFINITY;
	    if (!isBlack)
	    {
	    	for (int i=0; i<availMovesTmp.size(); i++) 
	    	{
	    		String tmpMove = availMovesTmp.get(i);
				String[][] newBoard = cloneBoard(board);
				newBoard = 	makeTmpMove(Integer.parseInt(String.valueOf(tmpMove.charAt(0))),
						Integer.parseInt(String.valueOf(tmpMove.charAt(1))),
						Integer.parseInt(String.valueOf(tmpMove.charAt(2))),
						Integer.parseInt(String.valueOf(tmpMove.charAt(3))),
						newBoard);
				int scoreWhiteTmp = scoreWhite;
//	    		if(board[Integer.parseInt(String.valueOf(tmpMove.charAt(2)))][Integer.parseInt(String.valueOf(tmpMove.charAt(3)))].equals("P"))
//	    		{
//	    			scoreWhiteTmp ++;
//	    		}
				float tmpEval = minimaxAlphaBeta(depth + 1, alpha, beta, newBoard, !isBlack, maxDepth, scoreWhiteTmp, scoreBlack, prune);
				if(maxEval < tmpEval)
				{
					maxEval = tmpEval;
					if (depth == 0) {
						bestMove = tmpMove;
					}
				}
				// Prune unwanted branches
				if(prune && tmpEval >= beta) { break;}
				alpha = Math.max(tmpEval, alpha);
	    	}
	    	return maxEval;
	    }
	 
	    // Else (If current move is Minimizer), find the minimum
	    // attainable value
	    else
	    {
	    	float minEval = Float.POSITIVE_INFINITY;
	    	for (int i=0; i<availMovesTmp.size(); i++) 
	    	{
	    		String tmpMove = availMovesTmp.get(i);
				String[][] newBoard = cloneBoard(board);
				//float tmpEval = minimax(depth + 1, makeTmpMove(move.charAt(0), move.charAt(1), move.charAt(2), move.charAt(3), newBoard), !isMax, !isWhite, maxDepth);
				newBoard = 	makeTmpMove(Integer.parseInt(String.valueOf(tmpMove.charAt(0))),
							Integer.parseInt(String.valueOf(tmpMove.charAt(1))),
							Integer.parseInt(String.valueOf(tmpMove.charAt(2))),
							Integer.parseInt(String.valueOf(tmpMove.charAt(3))),
							newBoard);
				int scoreBlackTmp = scoreBlack;
//				if(board[Integer.parseInt(String.valueOf(tmpMove.charAt(2)))][Integer.parseInt(String.valueOf(tmpMove.charAt(3)))].equals("P"))
//	    		{
//	    			scoreBlackTmp ++;
//	    		}
				float tmpEval = minimaxAlphaBeta(depth + 1, alpha, beta, newBoard, !isBlack, maxDepth, scoreWhite, scoreBlackTmp, prune);
				if(minEval > tmpEval)
				{
					minEval = tmpEval;
					if (depth == 0) {bestMove = tmpMove;}
				}
				// Prune unwanted branches
				if(prune && tmpEval <= alpha) { break;}
				beta = Math.min(tmpEval, beta);
	    	}
	    	return minEval;
	    }
	}
	
	private float heuristic(String[][] board, boolean blackPlays, int scoreWhiteTmp, int scoreBlackTmp, int depth, ArrayList<String> availableMoves) {
		boolean whiteKingDead = true;
		boolean blackKingDead = true;
		boolean blackKingThreaten = false;
		boolean whiteKingThreaten = false;
		float pieceScore = 0;
		float positionScore = 0;
		float presentScore = 0;
		float actualScore = scoreWhiteTmp-scoreBlackTmp;
		float depthScore = 0;
		float availabilityScore = 0;
		if(!blackPlays)
			availabilityScore = availableMoves.size();
		else
			availabilityScore = -availableMoves.size();
		float forkScore = 0;
		float threatenScore = 0;
		float weightPiece = (float) 0.7;
		float weightPosition = (float) 0.2;
		float weightPresent = (float) 0.3;
		float weightActual = (float) 0.7; //revisit
		float weightAvailability = (float) 0.3;
		float weightFork = (float) 0.3;
		float weightThreaten = (float) 0.9;
		for (int i=0; i<7; i++) {
			for (int y=0; y<5; y++) {
				// Calculate position and piece score
				if(board[i][y].equals("BP"))
				{
					// Go to opponent side is better if you do not lose a piece
					positionScore += Math.max(Math.abs(y-2), Math.abs(i-3));
					pieceScore -= 1;
				}
				else if(board[i][y].equals("WP"))
				{
					// Go to opponent side is better if you do not lose a piece
					positionScore -= Math.max(Math.abs(y-2), Math.abs(i-3));
					pieceScore += 1;
				}
				else if(board[i][y].equals("BR")) {
					pieceScore -= 5;
				}
				else if(board[i][y].equals("WR")) {
					pieceScore += 5;
				}
				else if(board[i][y].equals("BK")) {
					blackKingDead = false;
					pieceScore -= 10;
				}
				else if(board[i][y].equals("WK")) {
					whiteKingDead = false;
					pieceScore += 10;
				}
				// Calculate Present score and Fork Score
				ArrayList<String> possiblePawnsToForkPresent = new ArrayList<String>();
				ArrayList<String> possiblePawnsToForkPieces = new ArrayList<String>();
				ArrayList<String> possiblePawnsToForkKings = new ArrayList<String>();
				for (String availableMove : availableMoves) {
					String pieceToMove = board[Integer.parseInt(String.valueOf(availableMove.charAt(0)))][Integer.parseInt(String.valueOf(availableMove.charAt(1)))];
					String move = availableMove.substring(0, 2);
					String pieceToLandOn = board[Integer.parseInt(String.valueOf(availableMove.charAt(2)))][Integer.parseInt(String.valueOf(availableMove.charAt(3)))];
					if(pieceToLandOn.equals("P"))
					{
						if(blackPlays)
							presentScore -= 1;
						else
							presentScore += 1;
					}
					// Threating Kings is good 
					else if(pieceToLandOn.equals("WK")) {
						whiteKingThreaten = true;
					}
					else if(pieceToLandOn.equals("BK")) {
						blackKingThreaten = true;
					}
					// Can Fork a Present
					if ((pieceToMove.equals("WP") || pieceToMove.equals("BP")) && pieceToLandOn.equals("P")) {
						possiblePawnsToForkPresent.add(move);
					}
					else if ((pieceToMove.equals("WP") || pieceToMove.equals("BP")) && (pieceToLandOn.equals("WR") || pieceToLandOn.equals("BR") || pieceToLandOn.equals("WP") || pieceToLandOn.equals("BP"))) {
						possiblePawnsToForkPieces.add(move);
					}
					else if ((pieceToMove.equals("WP") || pieceToMove.equals("BP")) && (pieceToLandOn.equals("WK") || pieceToLandOn.equals("BK"))) {
						possiblePawnsToForkKings.add(move);
					}
				}
				// Calculate forks
				for(String pawn : possiblePawnsToForkPresent) {
					if (possiblePawnsToForkKings.contains(pawn)) {
						if(blackPlays)
							forkScore -= 1;
						else
							forkScore += 1;
					}
					else if(possiblePawnsToForkPieces.contains(pawn)) {
						if(blackPlays)
							forkScore -= 1;
						else
							forkScore += 1;
					}
				}
				for(String pawn : possiblePawnsToForkPieces) {
					if (possiblePawnsToForkKings.contains(pawn)) {
						if(blackPlays)
							forkScore -= 3;
						else
							forkScore += 3;
					}
				}
			}
		}
		// Heuristic came here from the other playes that won
		if(blackPlays) {
			// Punish moves that lead to long victories by making the score more white winning like
			depthScore = -depth;
		}
		else {
			//Punish moves that lead to long victories by making the score more black winning like
			depthScore = depth;
		}
		//Check threatening of kings
		if(blackKingThreaten || whiteKingThreaten) {
			if(blackPlays)
				threatenScore = -10;
			else
				threatenScore = 10;
		}
		
		// Check death of kings
		if (blackKingDead && (scoreWhiteTmp + 8 > scoreBlackTmp))
			return 1000 - depthScore*200;
		else if (blackKingDead && (scoreWhiteTmp + 8 <= scoreBlackTmp))
			return -1000;
		else if ((blackKingDead && (scoreWhiteTmp + 8 == scoreBlackTmp)) || (whiteKingDead && (scoreBlackTmp + 8 == scoreWhiteTmp)))
			return 0;
		else if (whiteKingDead && (scoreBlackTmp + 8 > scoreWhiteTmp))
			return -1000 - depthScore*200;
		else if (whiteKingDead && (scoreBlackTmp + 8 <= scoreWhiteTmp))
			return 1000 ;
		else
			return (weightPiece*pieceScore + weightPosition*positionScore + weightPresent*presentScore + weightActual*actualScore + weightAvailability*availabilityScore + weightFork*forkScore + weightThreaten*threatenScore);
			//return (weightPiece*pieceScore + weightPosition*positionScore + weightPresent*presentScore + weightActual*actualScore + weightAvailability*availabilityScore + weightFork*forkScore + weightThreaten*threatenScore + depthScore);
	}
	
	private String[][] cloneBoard(String[][] boardSrc){
		String[][] newBoard = new String[7][5];
		for (int i=0; i<7; i++) {
			for (int y=0; y<5; y++) {
				newBoard[i][y] = boardSrc[i][y];
			}
		}
		return newBoard;
	}
	
	public double getAvgBFactor()
	{
		return nBranches / (double) (nBranches-nLeaf);
	}
	
	public void makeMove(int x1, int y1, int x2, int y2, int prizeX, int prizeY)
	{
		String chesspart = Character.toString(board[x1][y1].charAt(1));
		
		boolean pawnLastRow = false;
		
		// check if it is a move that has made a move to the last line
		if(chesspart.equals("P"))
			if( (x1==rows-2 && x2==rows-1) || (x1==1 && x2==0) )
			{
				board[x2][y2] = " ";	// in a case an opponent's chess part has just been captured
				board[x1][y1] = " ";
				pawnLastRow = true;
			}
		
		// otherwise
		if(!pawnLastRow)
		{
			board[x2][y2] = board[x1][y1];
			board[x1][y1] = " ";
		}
		
		// check if a prize has been added in the game
		if(prizeX != noPrize)
			board[prizeX][prizeY] = "P";
	}
	
	private String[][] makeTmpMove(int x1, int y1, int x2, int y2, String[][] board)
	{
		String chesspart = Character.toString(board[x1][y1].charAt(1));
		
		boolean pawnLastRow = false;
		
		// check if it is a move that has made a move to the last line
		if(chesspart.equals("P"))
			if( (x1==rows-2 && x2==rows-1) || (x1==1 && x2==0) )
			{
				board[x2][y2] = " ";	// in a case an opponent's chess part has just been captured
				board[x1][y1] = " ";
				pawnLastRow = true;
			}
		
		// otherwise
		if(!pawnLastRow)
		{
			board[x2][y2] = board[x1][y1];
			board[x1][y1] = " ";
		}
		// Generate Random Present
		int chance = (int)Math.floor(Math.random()*(100-0+1));
		if (chance <20)
		{
			chance = (int) Math.floor(Math.random()*(emptyPlaces.size()-0));
			String luckyPlace = emptyPlaces.get(chance);
			board[Integer.parseInt(String.valueOf(luckyPlace.charAt(0)))][Integer.parseInt(String.valueOf(luckyPlace.charAt(1)))] = "P";
			
		}
		return board;
	}
	
	public int checkWinner(String[][] board, int scoreWhite2, int scoreBlack2) {
		boolean blackKingDead = true;
		boolean whiteKingDead = true;
		boolean possibleDraw = true;
		for (int i=0; i<7; i++) {
			for (int y=0; y<5; y++) {
				// Check if pieces other than kings exist in the board
				if(board[i][y].equals("BP")) {
					possibleDraw = false;
				}
				else if(board[i][y].equals("WP")) {
					possibleDraw = false;
				}
				else if(board[i][y].equals("BR")) {
					possibleDraw = false;
				}
				else if(board[i][y].equals("WR")) {
					possibleDraw = false;
				}
				else if(board[i][y].equals("BK")) {
					blackKingDead = false;
				}
				else if(board[i][y].equals("WK")) {
					whiteKingDead = false;
				}
			}
		}
		if(blackKingDead || whiteKingDead) {
			if (scoreBlack2 + 8 > scoreWhite2) {return 1;}
			else if (scoreBlack2 + 8 < scoreWhite2) {return 0;}
			else if (scoreBlack2 == scoreWhite2) {return -1;}
		}
		// Both kings live check for draw
		else if(possibleDraw == true) {
			return -1;
		}
		// Game goes on
		return 3;
	}
	
	@SuppressWarnings("unused")
	private void printBoard() {
		for (int i=0; i<7; i++) {
			for (int y=0; y<5; y++) {
				System.out.print(board[i][y]+"\t");
			}
			System.out.println();
		}
	}
}
