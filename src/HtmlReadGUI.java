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
    private JFrame mainFrame; //main window
    private JTextArea textArea; // where the links are displayed
    private JTextField filterField; //the word the "refine" button looks for
    private JTextField show; //The field where the user types the website address
    private int WIDTH=800; //window width in pixels
    private int HEIGHT=700; //window height in pixels
    private JButton enterButton; //pulls the links from the website
    private JButton deleteButton; //clears all fields and text area
    private JButton refineButton; //filters the links already in the text box
    private JScrollPane scrollTextarea; //adds scroll bars to the text area



    public HtmlReadGUI() { //Constructor
        prepareGUI();
    }

    public static void main(String[] args) { //creates the GUI object and adds the components to the window
        HtmlReadGUI swingControlDemo = new HtmlReadGUI();
        swingControlDemo.showEventDemo();
    }

    private void prepareGUI() {//sets up the main window itself(size, layout, and what happends when it closes).
        mainFrame = new JFrame("Link Puller Application");
        mainFrame.setSize(WIDTH, HEIGHT);
        mainFrame.setLayout(new BorderLayout());// Sets the layout
        mainFrame.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent windowEvent) {
                System.exit(0);
            }
        });
        //without that listener the program would keep running after the window is closed.
        mainFrame.setVisible(true);
    }

    //builds and places all the components
    private void showEventDemo() {
        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        //topPanel holds two rows: the input row on top and the button row below

        //row 1: label + textfield where the user types the website address
        JPanel inputPanel = new JPanel();
        JLabel inputLabel = new JLabel("Input Link: ");
        show = new JTextField(50);
        show.addKeyListener(this);
        inputPanel.add(inputLabel);
        inputPanel.add(show);

        //Row 2: the buttons and the filter field
        JPanel buttonPanel = new JPanel();
        enterButton = new JButton("Enter");
        deleteButton = new JButton("Delete Text Area");
        refineButton = new JButton("Refine");
        filterField = new JTextField(15);

        //The action command checks which button was clicked
        enterButton.setActionCommand("Enter");
        deleteButton.setActionCommand("Delete Text Area");
        refineButton.setActionCommand("Refine");

        //connect each button to this class so clicks call actionPerformed().
        enterButton.addActionListener(this);
        deleteButton.addActionListener(this);
        refineButton.addActionListener(this);

        //componnents appear left to right in the order they are added
        buttonPanel.add(enterButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(filterField);
        buttonPanel.add(refineButton);

        topPanel.add(inputPanel);
        topPanel.add(buttonPanel);
        mainFrame.setVisible(true);

        //Output area: shows the links
        textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setBackground(new Color(173,216,230));
        textArea.addKeyListener(this);
        scrollTextarea = new JScrollPane(textArea); //wraps text area so you can scroll

        // Add components to main frame
        mainFrame.add(topPanel, BorderLayout.NORTH); //controls the top
        mainFrame.add(scrollTextarea, BorderLayout.CENTER); //text area fills the rest

        mainFrame.setVisible(true);
    }
private void pullLinks(String website, String filter){
        textArea.setText("");
        try{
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
                        textArea.append(link + "\n");//prints the link to the text area
                        count++;
                    }

                    startFrom = end + 1;//lets several links on one line be found

                }
            }

            reader.close();//closes connection to website
        } catch (MalformedURLException ex) {
            textArea.append("Error: could not print links \n");
        } catch (IOException ex){
            textArea.append("Error: could not print links \n");
        } catch (Exception ex){
            textArea.append("Error: could not print links \n");
        }//all of those are for if the links cannot be read
}

    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();

        if (command.equals("Enter")) {
            //pull every link from the website address typed
            pullLinks(show.getText().trim(), "");
        } else if (command.equals("Delete Text Area")) {
            //reset everything back to empty
            show.setText("");
            filterField.setText("");
            textArea.setText("");
        } else if (command.equals("Refine")) {
            //keep only the links already in the text area that contain the filter word
            String filter = filterField.getText().trim().toLowerCase();
            Scanner scan = new Scanner(textArea.getText()); //scanner reads the text area
            //one link at a time
            StringBuilder result = new StringBuilder(); //collects the strings that match
            while(scan.hasNextLine()){
                String link = scan.nextLine();
                if (link.toLowerCase().contains(filter)){
                    result.append(link).append("\n");
                }
            } scan.close();
            textArea.setText(result.toString());//replaces the old links with the filtered links
        }
    }


    @Override
    public void keyTyped(KeyEvent e) {

    }

    @Override
    public void keyPressed(KeyEvent e) {
        System.out.println(e.getKeyCode());
        if (e.getKeyCode()==10) {
            pullLinks(show.getText().trim(),"");
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {

    }
}