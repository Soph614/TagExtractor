import javax.swing.*;
import javax.swing.border.EtchedBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

import static java.nio.file.StandardOpenOption.CREATE;

public class TagExtractor extends JFrame {
    JPanel mainPnl;

    JFileChooser fileChooser;

    JPanel displayFileNamePnl;
    JLabel displayFileNameLbl;

    JPanel displayExtractedTagsPnl;
    JTextArea displayExtractedTagsTA;
    JScrollPane displayExtractedTagsScrollbar;

    JPanel buttonPnl;
    JButton saveBtn;

    File selectedFile;
    Path filePath;
    String fileContent;
    String pathName;
    ArrayList<String> words = new ArrayList<>();
    Map<String, Integer> wordFrequency = new TreeMap<>();
    Set<String> wordsInChosenFile = new TreeSet<>();
    Set<String> wordsInStopWordsFile = new TreeSet<>();

    public TagExtractor() {

        mainPnl = new JPanel();
        mainPnl.setLayout(new BorderLayout());
        mainPnl.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        createDisplayFileNamePanel();
        mainPnl.add(displayFileNamePnl, BorderLayout.NORTH);

        createDisplayExtractedTagsPnl();
        mainPnl.add(displayExtractedTagsPnl, BorderLayout.CENTER);

        createButtonPanel();
        mainPnl.add(buttonPnl, BorderLayout.SOUTH);

        add(mainPnl);
        {
            // CENTER FRAME IN SCREEN...CODE ADAPTED FROM CAY HORSTMANN
            Toolkit kit = Toolkit.getDefaultToolkit();
            Dimension screenSize = kit.getScreenSize();
            int screenHeight = screenSize.height;
            int screenWidth = screenSize.width;

            setSize(screenWidth * 1/4, screenHeight * 1/2);
            double twoPointFive = 2.5;
            setLocation((int) (screenWidth / twoPointFive), screenHeight / 4);


            setTitle("Tag Extractor");
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setVisible(true);
        }
        runJFileChooser();
        displayWordFrequency();
    }

    public void createButtonPanel() {
        buttonPnl = new JPanel();
        saveBtn = new JButton("Save Tags To File");
        saveBtn.addActionListener((ActionEvent ae) -> {
            try {
                writeExtractedTagsToFile();
            } catch (IOException e) {
                System.out.println("Couldn't save file to directory.");
                throw new RuntimeException(e);
            }
        });
        buttonPnl.add(saveBtn);
    }

    public void createDisplayFileNamePanel() {
        displayFileNamePnl = new JPanel();
        displayFileNamePnl.setLayout(new GridLayout(1, 2));
        displayFileNamePnl.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        displayFileNameLbl = new JLabel();
        displayFileNameLbl.setHorizontalAlignment(SwingConstants.CENTER);
        displayFileNameLbl.setFont(new Font("Carlito", Font.BOLD, 15));
        displayFileNamePnl.add(displayFileNameLbl);
    }

    public void createDisplayExtractedTagsPnl() {
        displayExtractedTagsPnl = new JPanel();
        displayExtractedTagsPnl.setLayout(new BorderLayout());
        displayExtractedTagsPnl.setBorder(new TitledBorder(new EtchedBorder(),"EXTRACTED TAGS"));
        displayExtractedTagsTA = new JTextArea();
        displayExtractedTagsTA.setEditable(false);
        displayExtractedTagsTA.setFont(new Font("Monospaced", Font.PLAIN, 20));
        displayExtractedTagsTA.setBorder(BorderFactory.createEmptyBorder(0, 4, 4, 4));
        displayExtractedTagsScrollbar = new JScrollPane(displayExtractedTagsTA);
        displayExtractedTagsPnl.add(displayExtractedTagsScrollbar);
    }

    public static void main(String[] args) {
        JFrame frame = new TagExtractor();
    }

    public void displayWordFrequency() {
        for(String w : words)
        {
            if(wordFrequency.get(w) == null)  // If w is not in the map
            {
                wordFrequency.put(w, 1);
            }
            else  // have to update the frequency
            {
                wordFrequency.put(w, wordFrequency.get(w) + 1);  // add one to current freq count
            }
        }

        for (Map.Entry<String, Integer> entry : wordFrequency.entrySet()) {
            displayExtractedTagsTA.append(entry.getKey() + " = " + entry.getValue() + "\n");
        }
    }

    public void runJFileChooser() {
        fileChooser = new JFileChooser();
        String sections = "";
        try {
            File workingDirectory = new File(System.getProperty("user.dir"));
            fileChooser.setCurrentDirectory(workingDirectory);
            if (fileChooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                selectedFile = fileChooser.getSelectedFile();
                displayFileNameLbl.setText("Scanning " + selectedFile.getName());
                filePath = selectedFile.toPath();
                InputStream inStream = new BufferedInputStream(Files.newInputStream(filePath, CREATE));
                BufferedReader reader = new BufferedReader(new InputStreamReader(inStream));
                fileContent = Files.readString(Paths.get(String.valueOf(filePath)));
                updateFileContent();
            }
        }
        catch (FileNotFoundException e) {
            System.out.println("File not found.");
            e.printStackTrace();
        }

        catch (IOException e) {
            System.out.println("Exception at runJFileChooser()");
            throw new RuntimeException(e);
        }
    }

    public void updateFileContent() {
        // put stop words into an array
        File stopWordsFile = new File("src/EnglishStopWords.txt"); // make a File, "stopWordsFile" out of the stop words file
        String stopWordsFileContent;                                         // Initiate String, "stopWordsFileContent"
        try {
            stopWordsFileContent = Files.readString(stopWordsFile.toPath()); // Set contents of stopWordsFile to "stopWordsFileContent"
        } catch (IOException e) {
            System.out.println("Exception at updateFileContent()");
            throw new RuntimeException(e);
        }
        String[] stopWordsArray = stopWordsFileContent.split("\n");    // split words in stopWordsFile based on the new line that should be at the end of each word

        Set<String> stopWords = new TreeSet<>(Arrays.asList(stopWordsArray));

        fileContent = fileContent.toLowerCase();
        fileContent = fileContent.replaceAll("[^a-z ]", " ");
        System.out.println(fileContent);
        String[] words = fileContent.split("\\s+");

        for(String word: words) {
            if(!word.isBlank() && !stopWords.contains(word)) {
                this.words.add(word);
                wordsInChosenFile.add(word);
            }
        }
    }

    public void writeExtractedTagsToFile() throws IOException {
        pathName = "tagsExtractedFrom_'" + selectedFile.getName() + "'_.txt";
        File extractedTagsFile = new File(pathName);
        int updatableIntForNamingFile = 1;

        while (extractedTagsFile.exists()) {
            updatableIntForNamingFile++;
            pathName = "tagsExtractedFrom_'" + selectedFile.getName() + "'_" + updatableIntForNamingFile + ".txt";
            extractedTagsFile = new File(pathName);
        }

        try (PrintWriter printWriter = new PrintWriter(extractedTagsFile)) {
            for (Map.Entry<String, Integer> entry : wordFrequency.entrySet()) {
                printWriter.write(entry.getKey() + " = " + entry.getValue() + "\n");
            }
        }

        saveBtn.setEnabled(false);
        JOptionPane.showMessageDialog(null, "Saved to file named:\n" + pathName +  "!");
    }
}