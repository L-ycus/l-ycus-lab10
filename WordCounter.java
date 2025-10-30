import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Scanner;
import java.util.*;
import java.nio.file.*;
import java.io.File;

public class WordCounter {
    StringBuffer buff;    

    public static int processText(StringBuffer buff, String stopWord) throws InvalidStopwordException, TooSmallText{
        int count = 0;
        int totalCount = 0;
        boolean foundStop = false;
        
        //if stopword null count all words
        /*if(stopWord == null) {
            foundStop = true;
        }*/
        
        Pattern regex = Pattern.compile("[a-zA-z0-9']+");
        Matcher regexMatcher = regex.matcher(buff);
        while (regexMatcher.find()) {
            //System.out.println("I just found the word: " + regexMatcher.group());
            if(regexMatcher.group().equals(stopWord)) {
                //System.out.println("FOUND STOPWORD");
                foundStop = true;
                count++;
            }
            if(!foundStop) { //words before foundStop
                //System.out.println("haven't found stop" + count);
                count++;
            } 
            totalCount++;
        } 
        
        if(totalCount < 5) {
            throw new TooSmallText("Only found " + totalCount + " words.");
        }

        if(stopWord == null) {
            //System.out.println("stop word is null");
            return totalCount;
        }

        //if stopword not found raise InvalidStop
        
        if(foundStop == false) {
            //System.out.println("Didn't find stopword");
            throw new InvalidStopwordException("Couldn't find stopword: " + stopWord);
        }
        //if count less than five raise TooSmalException
        
        
        
        return count;
    }

    public static StringBuffer processFile(String path) throws IOException{
        Scanner reader = new Scanner(System.in);
        File myFile = new File(path);
        Path myPath = Paths.get(path);

        //if file cant be opened, prompt to re-enter filename
        while(!myFile.exists()) {
            //System.out.println("Try again");
            path = reader.nextLine();
            myFile = new File(path);
            myPath = Paths.get(path);
        }
        //if file is empty raise EmptyFileException that contains the path
        /*if(myFile.length() == 0) {
            reader.close();
            throw new EmptyFileException(myFile + " was empty");
        }*/

        StringBuffer content = new StringBuffer();
        List<String> readContent;
        try {
            readContent = Files.readAllLines(myPath);
            //System.out.println("READ: " + readContent.get(0));
            //converts file contents to String Buffer
            for(int i = 0; i < readContent.size(); i++) {
                content.append(readContent.get(i));
            }

            if(readContent.size() == 0) {
                reader.close();
                //System.out.println("SIZE: " + readContent.size());
            
                throw new EmptyFileException(myFile + " was empty");
            }
        }
        catch(IOException e) {
            //System.out.println("DEBUG 8?? " + e.getMessage());
            throw e;
        }

        reader.close();
        return content;
    }

    public static void main(String[] args) throws IOException {
        //System.out.println("IN MAINN!");
        Scanner reader = new Scanner(System.in);
        int option = reader.nextInt();
        //System.out.println("OPTION CHOSEN : " + option);
        reader.close();
        
        if(option == 1) {
            String filePath = args[0];
            try {
                try {
                    StringBuffer filed = processFile(filePath);
                    String stopWord = null;
                    int wordCount = 0;

                    if(args.length > 1) {
                        stopWord = args[1];
                    }
                    wordCount = processText(filed, stopWord);
                    System.out.println("Found " + wordCount + " words.");
                }
                catch(EmptyFileException e) {
                    throw new TooSmallText("Only found 0 words.");
                }
            }
            catch(Exception e) {
                System.out.println(e);
            }

        }
        else if(option == 2) {
            String content = args[0];
            StringBuffer buff = new StringBuffer(content);
            try {
                processText(buff, null);
            }
            catch(Exception e) {
                System.out.println(e);
            }
        }
        //choose to process file w option 1 or text with option 2
        //use scanner
        //ask for stopword
    }
}