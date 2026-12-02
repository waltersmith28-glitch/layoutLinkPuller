import java.awt.*;
import java.awt.event.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.util.Scanner;
import javax.swing.*;

public class HtmlReadGUI implements ActionListener, KeyListener{
    private JFrame mainFrame;
    private JTextArea textArea;
    private JTextField show;
    private int WIDTH=800;
    private int HEIGHT=700;
    private JButton enterButton;
    private JButton deleteButton;
    private JButton refineButton;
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
        //buttonPanel.add(filter);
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
            try {
                Scanner scanner = new Scanner(System.in);//creates a Scanner that reads from System.in, which is the keyboard/console

                System.out.println();
                System.out.println("What link would you like to pull links from?");//asks the user to type and press Enter.
                String website = scanner.nextLine().trim();//nextLine() waits for the user to type and press enter, then returns what they typed.
                //trim() removes any spaces at the start or end. The address must include https:// or http://.

                System.out.println("What should the links contain?(press Enter to see all links)"); //asks the user for text that every printed link must contain.
                String filter = scanner.nextLine().trim().toLowerCase();// reads the filter text.
                // toLowerCase() makes it all lowercase so the comparison later on ignores capital letters. If the user just presses Enter, the filter is empty, and every link is printed.
                scanner.close();//closes the scanner

                URL url = new URL(website); //tells the program which website to pull links from.
                URLConnection urlc = url.openConnection();
                urlc.setRequestProperty("User-Agent", "Mozilla 5.0 (Windows; U; " + "Windows NT 5.1; en-US; rv:1.8.0.11) ");
//Adds a "User-Agent" header that makes the request look like it came from a web browser
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(urlc.getInputStream())
                );
                int count = 0;//keeps track of how many links have been printed.
                String line;
                while ((line = reader.readLine()) != null) {// Reads the next line of HTML into "line". readLine() returns null when the page is
                    // finished, which ends this loop. Everything inside runs once for every line of the page.
                    int startFrom = 0;
                    while (true){
                        int hrefIndex = line.indexOf("href=", startFrom);

                        if(hrefIndex == line.indexOf("href=", startFrom));
                        if(hrefIndex < 0 || hrefIndex + 5 >= line.length()){
                            break;
                        }

                        char quote = line.charAt(hrefIndex + 5);//skips lines that do not contain a quote after "href="
                        //because those are not links
                        if (quote != '"' && quote != '\'') {
                            startFrom = hrefIndex + 5;//avoids the loop finding the same link forever
                            continue;
                        }

                        int start = hrefIndex + 6; //"href="" has 6 characters, so this line makes sure they are not printed
                        int end = line.indexOf(quote, start);//finds the closing quote
                        if (end < 0) {
                            break;
                        }
                        String link = line.substring(start, end);//cuts out text between the two quote marks. that text is the link

                        link = link.replace("&amp;", "&");//prints links with query strings correctly

                        if (link.startsWith("//")) {//prints links that start with "//"
                            link = "https:" + link;
                        } else if (link.startsWith("/")) {//prints links that start with "/"
                            link = "https://" + url.getHost() + link;
                        }

                        if (link.startsWith("http") && link.toLowerCase().contains(filter)) {//only prints real web links
                            System.out.println(link);//prints the link to the console
                            count++;
                        }

                        startFrom = end + 1;//lets several links on one line be found

                    }
                }
                reader.close();//closes connection to website
            } catch (Exception ex){
                System.out.println(ex);
            }
        } else if (command.equals("Delete Text Area")) {
            show.setText("");
            textArea.setText("");
        } else if (command.equals("Refine")) {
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