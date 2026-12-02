import java.awt.*;
import java.awt.event.*;
import java.sql.SQLOutput;
import javax.swing.*;

public class textAreaPractice implements ActionListener, KeyListener{
    private JFrame mainFrame;
    private JTextArea textArea;
    private JTextField show;
    private int WIDTH=800;
    private int HEIGHT=700;
    private JButton enterButton;
    private JButton deleteButton;
    private JButton clearButton;
    private JScrollPane scrollTextarea;



    public HtmlReadGUI() {
        prepareGUI();
    }

    public static void main(String[] args) {
        HtmlReadGUI swingControlDemo = new HtmlReadGUI();
        swingControlDemo.showEventDemo();
    }

    private void prepareGUI() {
        mainFrame = new JFrame("Link Puller Application");
        mainFrame.setSize(WIDTH, HEIGHT);
        mainFrame.setLayout(new BorderLayout());
        mainFrame.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent windowEvent) {
                System.exit(0);
            }
        });
        mainFrame.setVisible(true);
    }

    private void showEventDemo() {
        JPanel topPanel = new JPanel(new GridLayout(2, 1));

        JPanel inputPanel = new JPanel();
        JLabel inputLabel = new JLabel("Input Link: ");
        show = new JTextField(50);
        show.addKeyListener(this);
        inputPanel.add(inputLabel);
        inputPanel.add(show);

        JPanel buttonPanel = new JPanel();
        enterButton = new JButton("Enter");
        deleteButton = new JButton("Delete Text Area");
        refineButton = new JButton("Refine");

        enterButton.setActionCommand("Enter");
        deleteButton.setActionCommand("Delete Text Area");
        refineButton.setActionCommand("Refine");

        enterButton.addActionListener(this);
        deleteButton.addActionListener(this);
        refineButton.addActionListener(this);

        buttonPanel.add(enterButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(filter);
        buttonPanel.add(refineButton);

        topPanel.add(inputPanel);
        topPanel.add(buttonPanel);
        mainFrame.setVisible(true);

        textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.addKeyListener(this);
        scrollTextarea = new JScrollPane(textArea);

        // Add components to main frame
        mainFrame.add(topPanel, BorderLayout.NORTH);
        mainFrame.add(scrollTextarea, BorderLayout.CENTER);

        mainFrame.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();

        if (command.equals("Enter")) {
            String text = show.getText();
            textArea.append(text + "\n");
        } else if (command.equals("Delete Text Area")) {
            show.setText("");
            textArea.setText("");
        } else if (command.equals("ClearInput")) {
            show.setText("");
        }
    }


    @Override
    public void keyTyped(KeyEvent e) {

    }

    @Override
    public void keyPressed(KeyEvent e) {
        System.out.println(e.getKeyCode());
        if (e.getKeyCode()==10){
            System.out.println(";eg");
            String text = show.getText();
            textArea.append(text + "\n");
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {

    }
}