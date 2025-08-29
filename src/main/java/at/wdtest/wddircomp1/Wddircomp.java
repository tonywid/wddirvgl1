package at.wdtest.wddircomp1;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;

import at.wdlib.wdstd.*;

public class Wddircomp {
    final static int posCompResultCode = 0; // -1 = equal, other value = line which differs
    final static int posCompResultLine1 = 1; // content of line in file 1
    final static int posCompResultLine2 = 2; // content of line in file 2
    final static int posCompResultDiff = 3; // type of difference

    final static int posFileinfoPath = 0;
    final static int posFileinfoName = 1;
    final static int posFileinfoLength = 2;
    final static int posFileinfoFileFolder = 3;
    final static int posFileinfoFound = 4;
    final static int posFileinfoEqual = 5;
    final static int posFileinfoDiffLine = 6; // line number
    final static int posFileinfoDiffReason = 7;

    String[] fileinfosEmpty = new String[8];
    String[] fileinfosHeader1 = new String[8];
    String[] fileinfosHeader2 = new String[8];

    public static void main(String[] args) {
        System.out.println("info;" + "Hello, World!");
        Wddircomp app = new Wddircomp();
        app.run();

    }

    public void run () {

        String testdir1 = "C:\\Data\\Deleted\\vgldir1";
        String testdir2 = "C:\\Data\\Deleted\\vgldir2";
        String vgldir1;
        String vgldir2;
        String inputcheck;
        do {
            vgldir1 = WdConsole.readConsole("folder-1");
            if ("test".equals(vgldir1)) {
                vgldir1 = testdir1;
            }
            vgldir2 = WdConsole.readConsole("folder-2");
            if ("test".equals(vgldir2)) {
                vgldir2 = testdir2;
            }
            System.out.println("Provide the number of your requested action");
            System.out.println("1 - input is correct, proceed with the processing");
            System.out.println("2 - reinput parameters");
            System.out.println("3 - quit");
            inputcheck = WdConsole.readConsole("select option");
            if ("3".equals(inputcheck)) {
                return; // quasi exit
            }
        } while (!"1".equals(inputcheck));
        //
        fileinfosInit();
        System.out.println(buildCsv (fileinfosHeader1, fileinfosHeader2));
        //
        dirvgl(vgldir1, vgldir2);
    }
    public void dirvgl (String folder1, String folder2) {
        File folderA = new File(folder1);
        File[] listOfFilesInA = folderA.listFiles();
        ArrayList <String []> listFilesA = makeFilelist (listOfFilesInA);
        //
        File folderB = new File(folder2);
        File[] listOfFilesInB = folderB.listFiles();
        ArrayList <String []> listFilesB = makeFilelist (listOfFilesInB);
        //
        for (String[] fileA : listFilesA) {
            if ("file".equals(fileA[posFileinfoFileFolder]))
            {
                for (String[] fileB : listFilesB) {
                    if("file".equals(fileB[posFileinfoFileFolder]))
                    {
                        if (fileA[1].equals(fileB[1])) {
                            System.out.println("info;" + "found " + fileA[1] + "/" + fileB[1]);
                            fileA[posFileinfoFound] = "found";
                            fileB[posFileinfoFound] = "found";
                            if (fileA[2].equals(fileB[2])) {
                                System.out.println("info;" + "equal " + fileA[1] + "/" + fileB[1]);
                                fileA[posFileinfoEqual] = "equal size";
                                fileB[posFileinfoEqual] = "equal size";
                                fileA[posFileinfoDiffLine] = "";
                                fileA[posFileinfoDiffReason] = "";
                                fileB[posFileinfoDiffLine] = "";
                                fileB[posFileinfoDiffReason] = "";
                            } else {
                                try {
                                    fileA[posFileinfoEqual] = "different";
                                    fileB[posFileinfoEqual] = "different";
                                    // System.out.println("different " + fileA[1] + "/" + fileB[1]);
                                    String [] compResult = filesCompareByLine (fileA [0], fileB[0]);
                                    Arrays.stream(compResult).forEach((String s) -> System.out.println("info;" + s));
                                    fileA[posFileinfoDiffLine] = compResult[posCompResultCode];
                                    fileA[posFileinfoDiffReason] = compResult[posCompResultDiff];
                                    fileB[posFileinfoDiffLine] = compResult[posCompResultCode];
                                    fileB[posFileinfoDiffReason] = compResult[posCompResultDiff];
                                } catch (IOException e) {
                                    throw new RuntimeException(e);
                                }
                            }
                            System.out.println(buildCsv (fileA,fileB));
                            break;
                        }
                    }
                }
            }
        }
        System.out.println("info;" + "end");
        //
        for (String[] fileinfos : listFilesA) {
            if (!"found".equals(fileinfos[posFileinfoFound])) {
                System.out.println(buildCsv (fileinfos,fileinfosEmpty));
                // Arrays.stream(fileinfos).forEach(System.out::println);
            }
        }
        for (String[] fileinfos : listFilesB) {
            if (!"found".equals(fileinfos[posFileinfoFound])) {
                System.out.println(buildCsv (fileinfosEmpty, fileinfos));
                // Arrays.stream(fileinfos).forEach(System.out::println);
            }
        }
    }

    private ArrayList <String []> makeFilelist (File [] iFileArray) {
        ArrayList <String []> fileList = new ArrayList<>();
        for (File file : iFileArray) {
            String [] fileinfo = new String [8];
            fileinfo[posFileinfoPath] = file.toString();
            fileinfo[posFileinfoName] = file.getName();
            fileinfo[posFileinfoLength] = Long.toString(file.length());
            if (file.isFile()) {
               fileinfo[posFileinfoFileFolder] = "file";
            } else {
               fileinfo[posFileinfoFileFolder] = "folder";
            }
            fileinfo[posFileinfoFound] = "";
            fileinfo[posFileinfoEqual] = "";
            fileinfo[posFileinfoDiffLine] = "";
            fileinfo[posFileinfoDiffReason] = "";
            fileList.add(fileinfo);
        }
        return fileList;
    }

    /**
     *
     * @param filepath1
     * @param filepath2
     * @return
     * @throws IOException
     */
    public String[] filesCompareByLine(String filepath1, String filepath2) throws IOException {
        String [] compResult = new String [4];

        final String resultEqual = "-1";
        Path path1 = Paths.get(filepath1);
        Path path2 = Paths.get(filepath2);
        try (BufferedReader bf1 = Files.newBufferedReader(path1);
             BufferedReader bf2 = Files.newBufferedReader(path2)) {

            int lineNumber = 1;
            String line1 = "", line2 = "";
            while ((line1 = bf1.readLine()) != null) {
                line2 = bf2.readLine();
                if (!line1.equals(line2)) { // includes line2 == null
                    compResult[posCompResultCode] = Integer.toString(lineNumber);
                    compResult[posCompResultLine1] = line1;
                    if (line2 == null) {
                        compResult[posCompResultLine2] = "*null*";
                        compResult[posCompResultDiff] = "EOF in file 2";
                    } else {
                        compResult[posCompResultLine2] = line2;
                        if (line1.stripTrailing().equals(line2.stripTrailing())) {
                            compResult[posCompResultDiff] = "trailing spaces";
                        } else {
                            compResult[posCompResultDiff] = "different content";
                        }
                    }
                    bf1.close();
                    bf2.close();
                    return compResult;
                }
                lineNumber++;
            }
            if (bf2.readLine() == null) {
                compResult[posCompResultCode] = "-1";
                compResult[posCompResultDiff] = "equal";
                bf1.close();
                bf2.close();
                return compResult;
            } else {
                compResult[posCompResultCode] = Integer.toString(lineNumber);
                compResult[posCompResultLine1] = "*null*";
                compResult[posCompResultLine2] = line2;
                compResult[posCompResultDiff] = "EOF in file 1";
                bf1.close();
                bf2.close();
                return compResult;
            }
        }
    }
    private String buildCsv (String [] fileinfoA, String[] fileinfoB) {
        String [] csvData = new String[1 + fileinfoA.length + fileinfoB.length];
        int pos = 0;
        csvData[pos++] = "data";
        buildCsvAddFile(fileinfoA, csvData, pos);
        pos = pos + fileinfoA.length;
        buildCsvAddFile(fileinfoB, csvData, pos);
        String csvLine = String.join(";", csvData);
        return csvLine;
    }

    private void buildCsvAddFile(String[] fileinfoA, String[] csvData, int pos) {
        csvData[pos++] = fileinfoA[posFileinfoPath];
        csvData[pos++] = fileinfoA[posFileinfoName];
        csvData[pos++] = fileinfoA[posFileinfoLength];
        csvData[pos++] = fileinfoA[posFileinfoFileFolder];
        csvData[pos++] = fileinfoA[posFileinfoFound];
        csvData[pos++] = fileinfoA[posFileinfoEqual];
        csvData[pos++] = fileinfoA[posFileinfoDiffLine];
        csvData[pos++] = fileinfoA[posFileinfoDiffReason];
    }
    private String buildCsvField (String data, String csvSeparator, String wrapCharacter) {
        // example:
        // csvData[pos++] = buildCsvField(fileinfoA[posFileinfoDiffLine], ";", "\"");
        String csvString = null;
        if (data == null) {
            return "";
        }
        if (wrapCharacter == null) {
            return data;
        }
        if (csvSeparator != null && data.indexOf(csvSeparator) > -1
                || data.indexOf(wrapCharacter) > -1
                || data.length() > 11 && data.matches("\\d+"))
                   // for excel compatibility to prevent scientific number notation
        {
            csvString = wrapCharacter + data.replace(wrapCharacter, wrapCharacter + wrapCharacter) + wrapCharacter;
        } else {
            csvString = data;
        }
        return csvString;
    }

    private void fileinfosInit () {

        for (int i = 0; i < fileinfosEmpty.length; i++) {
            fileinfosEmpty[i] = "";
        }
        fileinfosEmpty[posFileinfoPath] = "none";
        fileinfosEmpty[posFileinfoFileFolder] = "none";
        //
        String[] fileinfosHeaders = new String[8];
        fileinfosHeaders[posFileinfoPath] = "path";
        fileinfosHeaders[posFileinfoName] = "name";
        fileinfosHeaders[posFileinfoLength] = "length";
        fileinfosHeaders[posFileinfoFileFolder] = "filetype";
        fileinfosHeaders[posFileinfoFound] = "found";
        fileinfosHeaders[posFileinfoEqual] = "equal";
        fileinfosHeaders[posFileinfoDiffLine] = "linenum";
        fileinfosHeaders[posFileinfoDiffReason] = "diffreason";


        for (int i = 0; i < fileinfosHeader1.length; i++) {
            fileinfosHeader1[i] = fileinfosHeaders[i] + "-1";
            fileinfosHeader2[i] = fileinfosHeaders[i] + "-2";
        }
    }
}

