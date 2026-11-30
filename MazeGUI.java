package edu.txst.project;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.File;

/**
 * Main Swing window for the maze game. Renders the game board,
 * displays step and coin counters, handles keyboard input, and provides
 * menu options to load or reset levels.
 */
public class MazeGUI extends JFrame {
	private Board originalBoard;
	private Board currentBoard;
	private GameEngine engine;
	private GamePanel gamePanel;
	private InfoPanel infoPanel;
	private JMenuItem resetItem;

	/**
	 * Provides the Swing graphical user interface for the maze game,
	 * including menu controls, keyboard input handling, status display, and grid
	 * rendering.
	 */
	public MazeGUI() {
		setTitle("16-Bit Maze");
		setSize(640, 480); // Adjusted for 10x5 grid with scaling
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);

		initMenu();

		infoPanel = new InfoPanel();
		gamePanel = new GamePanel();
		add(infoPanel, BorderLayout.NORTH);
		add(gamePanel, BorderLayout.CENTER);

		// Handle Keyboard Input
		addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				if (engine == null)
					return;

				switch (e.getKeyCode()) {
					case KeyEvent.VK_Z -> engine.togglePhaseShift();
					case KeyEvent.VK_UP -> engine.movePlayer(-1, 0);
					case KeyEvent.VK_DOWN -> engine.movePlayer(1, 0);
					case KeyEvent.VK_LEFT -> engine.movePlayer(0, -1);
					case KeyEvent.VK_RIGHT -> engine.movePlayer(0, 1);
				}
				infoPanel.setInfoSteps(engine.getSteps());
				infoPanel.setInfoCoins(engine.getCoins());
				infoPanel.setInfoPhase(engine.getPhaseCharges(), engine.isPhaseArmed());
				gamePanel.setPhaseArmed(engine.isPhaseArmed());
				gamePanel.repaint();

				// Check for victory
				if (engine.playerWins()) {
					int finalScore = (infoPanel.getInfoSteps() * -1) + (infoPanel.getInfoCoins() * 5);
					JOptionPane.showMessageDialog(MazeGUI.this,
							"Congratulations! You found the exit.\nYou got "
									+ finalScore + " points",
							"Level Complete", JOptionPane.INFORMATION_MESSAGE);

					// Optional: Disable engine to prevent movement after win
					engine = null;
					resetItem.setEnabled(false);
				}
			}
		});
	}

	/**
	 * Builds the game menu with open and reset options
	 */
	private void initMenu() {
		JMenuBar menuBar = new JMenuBar();
		JMenu gameMenu = new JMenu("Game");

		JMenuItem openItem = new JMenuItem("Open");
		resetItem = new JMenuItem("Reset");
		resetItem.setEnabled(false); // Disabled by default

		openItem.addActionListener(e -> openFile());
		resetItem.addActionListener(e -> resetGame());

		gameMenu.add(openItem);
		gameMenu.add(resetItem);
		menuBar.add(gameMenu);
		setJMenuBar(menuBar);
	}

	/**
	 * Opens a file chooser to load a CSV level and initializes the engine
	 */
	private void openFile() {
		infoPanel.setInfoSteps(0);
		infoPanel.setInfoCoins(0);
		JFileChooser fileChooser = new JFileChooser(System.getProperty("user.dir"));
		int result = fileChooser.showOpenDialog(this);

		if (result == JFileChooser.APPROVE_OPTION) {
			File selectedFile = fileChooser.getSelectedFile();
			CSVBoardLoader loader = new CSVBoardLoader();

			// Load and Store
			originalBoard = loader.load(selectedFile.getAbsolutePath());
			currentBoard = originalBoard.clone();
			engine = new GameEngine(currentBoard);

			infoPanel.setInfoSteps(0);
			infoPanel.setInfoCoins(0);
			infoPanel.setInfoPhase(engine.getPhaseCharges(), engine.isPhaseArmed());

			resetItem.setEnabled(true);
			gamePanel.setBoard(currentBoard);
			gamePanel.setPhaseArmed(false);
			gamePanel.repaint();
		}
	}

	/**
	 * Restores the board to its initial state from originalBoard
	 */
	private void resetGame() {
    if (originalBoard != null) {
        currentBoard = originalBoard.clone();
        engine = new GameEngine(currentBoard);

        infoPanel.setInfoSteps(0);
        infoPanel.setInfoCoins(0);
        infoPanel.setInfoPhase(engine.getPhaseCharges(), engine.isPhaseArmed());

        gamePanel.setBoard(currentBoard);
        gamePanel.setPhaseArmed(false);
        gamePanel.repaint();
    }
}

	/**
	 * Displays the current step count and collected coin count at the top of the
	 * game window.
	 */
	private class InfoPanel extends JPanel {
		private JLabel infoSteps;
		private JLabel infoCoins;
		private JLabel infoPhase;

		/**
		 * Constructs the status bar and initializes the step and coin labels to zero.
		 */
		public InfoPanel() {
			this.setLayout(new FlowLayout());
			this.add(new JLabel("Steps: "));
			// infoRemainingSteps is a label which value can be changed using its method
			// called
			// setText
			infoSteps = new JLabel("0");
			this.add(infoSteps);
			this.add(new JLabel("Coins: "));
			// infoCoins is a label which value can be changed using its method called
			// setText
			infoCoins = new JLabel("0");
			this.add(infoCoins);

			//infoPhase is a label which value can be changed using its method called
			this.add(new JLabel("   Phase [Z]: "));
			infoPhase = new JLabel("2 (Ready)");
			this.add(infoPhase);
		}

		/**
		 * Updates the displayed step count label.
		 *
		 * @param remainingSteps the step value to display
		 */
		public void setInfoSteps(int remainingSteps) {
			this.infoSteps.setText(Integer.toString(remainingSteps));
		}

		/**
		 * Retrieves the step count currently displayed in the status label.
		 *
		 * @return the integer step count shown on screen
		 */
		public int getInfoSteps() {
			return Integer.parseInt(this.infoSteps.getText());
		}

		/**
		 * Updates the displayed coin count label.
		 *
		 * @param infoCoins the coin value to display
		 */
		public void setInfoCoins(int infoCoins) {
			this.infoCoins.setText(Integer.toString(infoCoins));
		}

		/**
		 * Retrieves the coin count currently displayed in the status label.
		 *
		 * @return the integer coin count shown on screen
		 */
		public int getInfoCoins() {
			return Integer.parseInt(this.infoCoins.getText());
		}

		/**
		 * Updates the phase-shift status label with remaining charges and armed state.
		 *
		 * @param charges remaining phase-shift uses
		 * @param armed   {@code true} if phase shift is currently armed
		 */
		public void setInfoPhase(int charges, boolean armed) {
			if (armed) {
				this.infoPhase.setText(charges + " (ARMED)");
			} else if (charges > 0) {
				this.infoPhase.setText(charges + " (Ready)");
			} else {
				this.infoPhase.setText("0 (Empty)");
			}
		}
	}

	/**
	 * Inner class for custom rendering for tile grid
	 */
	private class GamePanel extends JPanel {
		private Board board;
		private boolean phaseArmed;
		private final int TILE_SIZE = 64; // Scale up for visibility

		/**
		 * Assigns the active board to be rendered on the canvas.
		 *
		 * @param board the Board instance to draw
		 */
		public void setBoard(Board board) {
			this.board = board;
		}

		/**
		 * Sets whether the player tile should render with an armed phase-shift indicator.
		 *
		 * @param phaseArmed {@code true} when phase shift is active
		 */
		public void setPhaseArmed(boolean phaseArmed) {
			this.phaseArmed = phaseArmed;
		}

		/**
		 * Renders every tile of the active board onto the panel.
		 *
		 * @param g the Graphics context used for drawing
		 */
		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			if (board == null)
				return;

			for (int r = 0; r < 6; r++) {
				for (int c = 0; c < 10; c++) {
					int cell = board.getCell(r, c);
					drawTile(g, cell, c * TILE_SIZE, r * TILE_SIZE);
				}
			}
		}

		/**
		 * Draws a single colored tile with a white border at the specified pixel
		 * coordinates.
		 *
		 * @param g    the Graphics context used for drawing
		 * @param type the integer tile ID
		 * @param x    the horizontal pixel coordinate of the tile
		 * @param y    the vertical pixel coordinate of the tile
		 */
		private void drawTile(Graphics g, int type, int x, int y) {
			// Placeholder colors until you link the sprite loading logic
			switch (type) {
				case 0 -> g.setColor(Color.LIGHT_GRAY); // Floor
				case 1 -> g.setColor(Color.DARK_GRAY); // Wall
				case 2 -> g.setColor(Color.YELLOW); // Coin
				case 5 -> g.setColor(Color.MAGENTA); // Exit
				case 6 -> g.setColor(Color.BLUE); // Player
				default -> g.setColor(Color.BLACK);
			}
			g.fillRect(x, y, TILE_SIZE, TILE_SIZE);
			// Highlight player tile with a cyan inner frame when phase shift is armed
			if (type == 6 && phaseArmed) {
				g.setColor(Color.CYAN);
				g.drawRect(x + 4, y + 4, TILE_SIZE - 8, TILE_SIZE - 8);
				g.drawRect(x + 5, y + 5, TILE_SIZE - 10, TILE_SIZE - 10);
			}

			g.setColor(Color.WHITE);
			g.drawRect(x, y, TILE_SIZE, TILE_SIZE);
		}
	}

	/**
	 * Launches the Maze application on the Swing Event Dispatch Thread.
	 *
	 * @param args command-line arguments (not used)
	 */
	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new MazeGUI().setVisible(true));
	}
}
