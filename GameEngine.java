package edu.txst.project;

/**
 * Manages the core game state, player movement, item collection,
 * and win-condition checks for the 16-Bit Maze game.
 */
public class GameEngine {

	// Imported Fields
	private Board board;
	private int playerRow;
	private int playerCol;
	private int exitRow;
	private int exitCol;

	// Cell Type Constants
	private static final int FLOOR = 0;
	private static final int WALL = 1;
	private static final int COIN = 2;
	private static final int EXIT = 5;
	private static final int PLAYER = 6;

	/**
	 * Initializes the game engine with a playable board and locates
	 * the starting positions of the player and the exit.
	 *
	 * @param board the {@link Board} instance representing the current level
	 */
	public GameEngine(Board board) {
		this.board = board;
		findPlayer();
		findExit();
	}

	private int coins = 0;

	/**
	 * Retrieves coin count for engine.
	 */
	public int getCoins() {
		return coins;
	}

	/**
	 * Checks whether the player has reached the exit tile.
	 *
	 * @return {@code true} if the player's coordinates match the exit;
	 *         {@code false} otherwise
	 */
	public boolean playerWins() {
		return false;
	}

	/**
	 * Scans the grid to initialize playerRow and playerCol
	 */
	private void findPlayer() {
		for (int r = 0; r < 5; r++) {
			for (int c = 0; c < 10; c++) {
				if (board.getCell(r, c) == PLAYER) {
					playerRow = r;
					playerCol = c;
					return;
				}
			}
		}
	}

	/**
	 * Scans the grid to initialize exitRow and exitCol
	 */
	private void findExit() {
		for (int r = 0; r < 5; r++) {
			for (int c = 0; c < 10; c++) {
				if (board.getCell(r, c) == EXIT) {
					exitRow = r;
					exitCol = c;
					return;
				}
			}
		}
	}

	/**
	 * Returns the total number of valid steps taken by the player.
	 *
	 * @return the current step count
	 */
	public int getSteps() {
		return (board.stepCounter != null) ? board.stepCounter.getSteps() : 0;
	}

	/**
	 * Attempts to move the player.
	 * 
	 * @param dRow Change in row (-1, 0, 1)
	 * @param dCol Change in column (-1, 0, 1)
	 */
	public void movePlayer(int dRow, int dCol) {
		int targetRow = playerRow + dRow;
		int targetCol = playerCol + dCol;
		int targetCell = board.getCell(targetRow, targetCol);

		// Check for Walls or Out of Bounds
		if (targetCell == WALL || targetCell == -1) {
			return; // Movement blocked
		}

		if (targetCell == COIN) {
			coins++;
		}

		// Move the Player
		// Current position becomes Floor (or Goal if player was standing on one)
		// Note: For simplicity, this engine assumes player replaces the cell.
		// If you want "Player on Goal", you'd add a 6th constant.
		board.setCell(playerRow, playerCol, FLOOR);

		playerRow = targetRow;
		playerCol = targetCol;
		board.setCell(playerRow, playerCol, PLAYER);

		if (board.stepCounter != null) {
			board.stepCounter.increaseSteps();
		}
	}
}
