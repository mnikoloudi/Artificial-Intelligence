package mcts;

import java.util.ArrayList;

public class Node {
	
	protected String[][] board;
	protected Node parent;
	protected ArrayList<Node> children;
	protected ArrayList<String> possibleMoves; 
	protected String move;
	protected boolean isBlack;
	protected int wins;
	protected int visits;
	
	public Node(String[][] board, Node parent, ArrayList<String> possibleMoves, String move, boolean isBlack) {
		this.board = board;
		this.parent = parent;
		this.children = new ArrayList<Node>();
		this.possibleMoves = possibleMoves;
		this.move = move;
		this.isBlack = isBlack;
		this.wins = 0;
		this.visits = 0;
	}	
	
}
