// ====================== Main.java ======================
// A* Removed Version

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.image.BufferStrategy;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;

public class Main extends Canvas implements Runnable, MouseListener {

    private static Node start = null;
    private static Node target = null;
    private static JFrame frame;

    private Node[][] nodeList;
    private static Main runTimeMain;
    private static Algorithm algorithm;

    private final static int WIDTH = 1024;
    private final static int HEIGHT = 768;

    private final static int NODES_WIDTH = 28;
    private final static int NODES_HEIGHT = 19;

    public static void main(String[] args) {

        frame = new JFrame("Maze Solver");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(WIDTH, HEIGHT);
        frame.setResizable(false);
        frame.setLayout(null);

        Main m = new Main();
        algorithm = new Algorithm();

        m.setBounds(0, 25, WIDTH, HEIGHT);

        SetupMenu(frame);

        runTimeMain = m;

        frame.add(m);
        frame.setVisible(true);

        m.start();
    }

    public static void SetupMenu(JFrame frame) {

        JMenuBar bar = new JMenuBar();
        bar.setBounds(0, 0, WIDTH, 25);
        frame.add(bar);

        JMenu fileMenu = new JMenu("File");
        JMenu boardMenu = new JMenu("Board");
        JMenu algorithmsMenu = new JMenu("Algorithms");

        bar.add(fileMenu);
        bar.add(boardMenu);
        bar.add(algorithmsMenu);

        JMenuItem saveMaze = new JMenuItem("Save Maze");
        JMenuItem openMaze = new JMenuItem("Open Maze");
        JMenuItem exit = new JMenuItem("Exit");

        JMenuItem newGrid = new JMenuItem("New Board");
        JMenuItem clearSearch = new JMenuItem("Clear Search Results");

        JMenuItem bfsItem = new JMenuItem("Breadth-First Search");
        JMenuItem dfsItem = new JMenuItem("Depth-First Search");
        JMenuItem searchTime = new JMenuItem("Exploring time per Node");

        openMaze.addActionListener(e -> {
            try {
                runTimeMain.openMaze();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        saveMaze.addActionListener(e -> {
            runTimeMain.clearSearchResults();
            try {
                runTimeMain.saveMaze();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        exit.addActionListener(e -> System.exit(0));

        newGrid.addActionListener(e -> runTimeMain.createNodes(true));

        clearSearch.addActionListener(e -> runTimeMain.clearSearchResults());

        bfsItem.addActionListener(e -> {
            if (runTimeMain.isMazeValid()) {
                algorithm.bfs(runTimeMain.start, runTimeMain.target,
                        NODES_WIDTH, NODES_HEIGHT);
            }
        });

        dfsItem.addActionListener(e -> {
            if (runTimeMain.isMazeValid()) {
                algorithm.dfs(runTimeMain.getStart());
            }
        });

        searchTime.addActionListener(e -> {
            String input = JOptionPane.showInputDialog(
                    null,
                    "Enter search time in milliseconds (default = 100)",
                    "Search Time",
                    JOptionPane.QUESTION_MESSAGE);

            algorithm.setSearchTime(Integer.parseInt(input));
        });

        fileMenu.add(exit);
        fileMenu.add(saveMaze);
        fileMenu.add(openMaze);

        boardMenu.add(newGrid);
        boardMenu.add(clearSearch);

        algorithmsMenu.add(dfsItem);
        algorithmsMenu.add(bfsItem);
        algorithmsMenu.add(searchTime);
    }

    public void run() {

        init();

        while (true) {

            BufferStrategy bs = getBufferStrategy();

            if (bs == null) {
                createBufferStrategy(2);
                continue;
            }

            Graphics2D g = (Graphics2D) bs.getDrawGraphics();

            render(g);

            bs.show();

            try {
                Thread.sleep(1);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void init() {

        requestFocus();
        addMouseListener(this);

        nodeList = new Node[NODES_WIDTH][NODES_HEIGHT];

        createNodes(false);
        setMazeDirections();
    }

    public void setMazeDirections() {

        for (int i = 0; i < nodeList.length; i++) {
            for (int j = 0; j < nodeList[i].length; j++) {

                Node up = null, down = null, left = null, right = null;

                if (j - 1 >= 0)
                    up = nodeList[i][j - 1];

                if (j + 1 < NODES_HEIGHT)
                    down = nodeList[i][j + 1];

                if (i - 1 >= 0)
                    left = nodeList[i - 1][j];

                if (i + 1 < NODES_WIDTH)
                    right = nodeList[i + 1][j];

                nodeList[i][j].setDirections(left, right, up, down);
            }
        }
    }

    public void createNodes(boolean ref) {

        for (int i = 0; i < nodeList.length; i++) {
            for (int j = 0; j < nodeList[i].length; j++) {

                if (!ref)
                    nodeList[i][j] = new Node(i, j)
                            .setX(15 + i * 35)
                            .setY(15 + j * 35);

                nodeList[i][j].clearNode();
            }
        }
    }

    public void saveMaze() throws IOException {

        JFileChooser fileChooser = new JFileChooser();

        int option = fileChooser.showSaveDialog(frame);

        if (option == JFileChooser.APPROVE_OPTION) {

            File file = fileChooser.getSelectedFile();

            BufferedWriter writer =
                    new BufferedWriter(new FileWriter(file + ".maze"));

            for (int i = 0; i < nodeList.length; i++) {
                for (int j = 0; j < nodeList[i].length; j++) {

                    if (nodeList[i][j].isWall())
                        writer.write("1");
                    else if (nodeList[i][j].isStart())
                        writer.write("2");
                    else if (nodeList[i][j].isEnd())
                        writer.write("3");
                    else
                        writer.write("0");
                }

                writer.newLine();
            }

            writer.close();
        }
    }

    public void openMaze() throws IOException {
        JFileChooser fileChooser = new JFileChooser();

        int option = fileChooser.showOpenDialog(frame);

        if (option == JFileChooser.APPROVE_OPTION) {

            File file = fileChooser.getSelectedFile();

            BufferedReader reader =
                    new BufferedReader(new FileReader(file));

            String line;

            for (int i = 0; i < NODES_WIDTH; i++) {

                line = reader.readLine();

                for (int j = 0; j < NODES_HEIGHT; j++) {

                    int type = Character.getNumericValue(line.charAt(j));

                    if (type == 0)
                        nodeList[i][j].setColor(Color.LIGHT_GRAY);

                    else if (type == 1)
                        nodeList[i][j].setColor(Color.BLACK);

                    else if (type == 2) {
                        nodeList[i][j].setColor(Color.GREEN);
                        start = nodeList[i][j];
                    }

                    else if (type == 3) {
                        nodeList[i][j].setColor(Color.RED);
                        target = nodeList[i][j];
                    }
                }
            }

            reader.close();
        }
    }

    public void clearSearchResults() {

        for (int i = 0; i < nodeList.length; i++) {
            for (int j = 0; j < nodeList[i].length; j++) {

                if (nodeList[i][j].isSearched())
                    nodeList[i][j].clearNode();
            }
        }

        if (isMazeValid()) {
            start.setColor(Color.GREEN);
            target.setColor(Color.RED);
        }
    }

    public void render(Graphics2D g) {

        g.setColor(Color.WHITE);
        g.fillRect(0, 0, WIDTH, HEIGHT);

        for (int i = 0; i < nodeList.length; i++)
            for (int j = 0; j < nodeList[i].length; j++)
                nodeList[i][j].render(g);
    }

    public void start() {
        new Thread(this).start();
    }

    public boolean isMazeValid() {
        return start != null && target != null;
    }

    private Node getStart() {

        for (int i = 0; i < nodeList.length; i++)
            for (int j = 0; j < nodeList[i].length; j++)
                if (nodeList[i][j].isStart())
                    return nodeList[i][j];

        return null;
    }

    public Node getNodeAt(int x, int y) {

        x = (x - 15) / 35;
        y = (y - 15) / 35;

        if (x >= 0 && y >= 0 &&
                x < nodeList.length &&
                y < nodeList[x].length) {

            return nodeList[x][y];
        }

        return null;
    }

    public void mousePressed(MouseEvent e) {

        Node clickedNode = getNodeAt(e.getX(), e.getY());

        if (clickedNode == null)
            return;

        if (clickedNode.isWall()) {
            clickedNode.clearNode();
            return;
        }

        clickedNode.Clicked(e.getButton());

        if (clickedNode.isEnd()) {
            if (target != null)
                target.clearNode();

            target = clickedNode;
        }

        else if (clickedNode.isStart()) {

            if (start != null)
                start.clearNode();

            start = clickedNode;
        }
    }

    public void mouseClicked(MouseEvent e) {}
    public void mouseReleased(MouseEvent e) {}
    public void mouseEntered(MouseEvent e) {}
    public void mouseExited(MouseEvent e) {}
}
