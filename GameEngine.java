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
	private int coins = 0;
	private int phaseCharges = MAX_PHASE_CHARGES;
	private boolean phaseArmed = false;

	// Cell Type Constants
	private static final int FLOOR = 0;
	private static final int WALL = 1;
	private static final int COIN = 2;
	private static final int EXIT = 5;
	private static final int PLAYER = 6;
	private static final int MAX_PHASE_CHARGES = 2;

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

	/**
	 * Retrieves coin count for engine.
	 */
	public int getCoins() {
		return coins;
	}

	/**
	 * Returns the number of phase-shift charges remaining in the current level.
	 *
	 * @return remaining phase charges (0 to 2)
	 */
	public int getPhaseCharges() {
		return phaseCharges;
	}

	/**
	 * Indicates whether the player currently has phase shift armed for their next
	 * move.
	 *
	 * @return {@code true} if phase shift is armed; {@code false} otherwise
	 */
	public boolean isPhaseArmed() {
		return phaseArmed;
	}

	/**
	 * Toggles the phase-shift state on or off if at least one charge remains.
	 */
	public void togglePhaseShift() {
		if (phaseCharges > 0) {
			phaseArmed = !phaseArmed;
		} else {
			phaseArmed = false;
		}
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
	/**
	 * Attempts to move the player by the given row and column offsets.
	 * If phase shift is armed and the adjacent tile is a wall, phases through
	 * wall tiles onto the next available free tile within bounds.
	 *
	 * @param dRow change in row (-1, 0, 1)
	 * @param dCol change in column (-1, 0, 1)
	 */
	public void movePlayer(int dRow, int dCol) {
		int targetRow = playerRow + dRow;
		int targetCol = playerCol + dCol;
		int targetCell = board.getCell(targetRow, targetCol);

		// Always block movement outside the board perimeter
		if (targetCell == -1) {
			return;
		}

		// Handle Phase Shift when armed
		if (phaseArmed && targetCell == WALL) {
			int landRow = targetRow + dRow;
			int landCol = targetCol + dCol;

			// Scan past contiguous walls in the movement direction
			while (board.getCell(landRow, landCol) == WALL) {
				landRow += dRow;
				landCol += dCol;
			}

			int landCell = board.getCell(landRow, landCol);
			if (landCell == -1) {
				return; // Cannot phase outside the outer boundary wall
			}

			if (landCell == COIN) {
				coins++;
			}

			board.setCell(playerRow, playerCol, FLOOR);
			playerRow = landRow;
			playerCol = landCol;
			board.setCell(playerRow, playerCol, PLAYER);

			phaseCharges--;
			phaseArmed = false;

			if (board.stepCounter != null) {
				board.stepCounter.increaseSteps();
			}
			return;
		}

		// Standard Wall Check
		if (targetCell == WALL) {
			return; // Movement blocked
		}

		// Disarm without spending a charge if the player moves onto an open tile
		if (phaseArmed) {
			phaseArmed = false;
		}

		if (targetCell == COIN) {
			coins++;
		}

		// Move the Player
		board.setCell(playerRow, playerCol, FLOOR);
		playerRow = targetRow;
		playerCol = targetCol;
		board.setCell(playerRow, playerCol, PLAYER);

		if (board.stepCounter != null) {
			board.stepCounter.increaseSteps();
		}
	}
}
