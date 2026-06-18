import java.io.*;
import java.util.*;

public class Main {

    private static String findExecutable(String command) {
        String pathEnv = System.getenv("PATH");
        if (pathEnv == null) {
            return null;
        }

        String[] dirs = pathEnv.split(File.pathSeparator);

        for (String dir : dirs) {
            File file = new File(dir, command);

            if (file.exists() && file.canExecute()) {
                return file.getAbsolutePath();
            }
        }

        return null;
    }
  private static List<String> parseCommand(String input) {
    List<String> result = new ArrayList<>();
    StringBuilder current = new StringBuilder();

    boolean inSingleQuotes = false;
    boolean inDoubleQuotes = false;

    for (int i = 0; i < input.length(); i++) {
        char ch = input.charAt(i);

        if (!inSingleQuotes && !inDoubleQuotes && ch == '\\') {
            if (i + 1 < input.length()) {
                current.append(input.charAt(i + 1));
                i++;
            }
        }
        else if (inDoubleQuotes && ch == '\\') {
            if (i + 1 < input.length()) {
                char next = input.charAt(i + 1);

                if (next == '"' || next == '\\') {
                    current.append(next);
                    i++;
                } else {
                    current.append('\\');
                }
            } else {
                current.append('\\');
            }
        }
        else if (ch == '\'' && !inDoubleQuotes) {
            inSingleQuotes = !inSingleQuotes;
        }
        else if (ch == '"' && !inSingleQuotes) {
            inDoubleQuotes = !inDoubleQuotes;
        }
        else if (Character.isWhitespace(ch)
                && !inSingleQuotes
                && !inDoubleQuotes) {

            if (current.length() > 0) {
                result.add(current.toString());
                current.setLength(0);
            }
        }
        else {
            current.append(ch);
        }
    }

    if (current.length() > 0) {
        result.add(current.toString());
    }

    return result;
}
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        String currentDirectory = System.getProperty("user.dir");

        while (true) {
            System.out.print("$ ");
            String input = scanner.nextLine();

            if (input.equals("exit")) {
                break;
            }
    
           else if (input.startsWith("echo ")) {
    List<String> parts = parseCommand(input);
       String outputFile = null;

for (int i = 0; i < parts.size(); i++) {
    if (parts.get(i).equals(">") || parts.get(i).equals("1>")) {
        outputFile = parts.get(i + 1);
        parts = new ArrayList<>(parts.subList(0, i));
        break;
    }
}
    StringBuilder sb = new StringBuilder();

    for (int i = 1; i < parts.size(); i++) {
        if (i > 1) {
            sb.append(" ");
        }
        sb.append(parts.get(i));
    }

    String output = sb.toString();

if (outputFile != null) {
    try (PrintWriter writer = new PrintWriter(outputFile)) {
        writer.println(output);
    }
} else {
    System.out.println(output);
}
}

            else if (input.equals("pwd")) {
                System.out.println(currentDirectory);
            }

           else if (input.startsWith("cd ")) {
    String path = input.substring(3);

    File dir;

    if (path.equals("~")) {
        dir = new File(System.getenv("HOME"));
    } else if (new File(path).isAbsolute()) {
        dir = new File(path);
    } else {
        dir = new File(currentDirectory, path);
    }

    if (dir.exists() && dir.isDirectory()) {
        currentDirectory = dir.getCanonicalPath();
    } else {
        System.out.println("cd: " + path + ": No such file or directory");
    }
}

            else if (input.startsWith("type ")) {
                String command = input.substring(5);

                if (command.equals("echo")
                        || command.equals("exit")
                        || command.equals("type")
                        || command.equals("pwd")
                        || command.equals("cd")) {

                    System.out.println(command + " is a shell builtin");
                } else {
                    String executable = findExecutable(command);

                    if (executable != null) {
                        System.out.println(command + " is " + executable);
                    } else {
                        System.out.println(command + ": not found");
                    }
                }
            }

            else {
                List<String> parts = parseCommand(input);
                 String outputFile = null;

for (int i = 0; i < parts.size(); i++) {
    if (parts.get(i).equals(">") || parts.get(i).equals("1>")) {
        outputFile = parts.get(i + 1);
        parts = new ArrayList<>(parts.subList(0, i));
        break;
    }
}
          String command = parts.get(0);
                String executable = findExecutable(command);

                if (executable == null) {
                    System.out.println(command + ": command not found");
                    continue;
                }

               List<String> cmd = new ArrayList<>(parts);

               ProcessBuilder pb = new ProcessBuilder(cmd);
pb.directory(new File(currentDirectory));

if (outputFile != null) {
    pb.redirectOutput(new File(outputFile));
}

Process process = pb.start();
BufferedReader stdout =
    new BufferedReader(
        new InputStreamReader(process.getInputStream()));

String line;

if (outputFile == null) {
    while ((line = stdout.readLine()) != null) {
        System.out.println(line);
    }
}

BufferedReader stderr =
    new BufferedReader(
        new InputStreamReader(process.getErrorStream()));

while ((line = stderr.readLine()) != null) {
    System.out.println(line);
}

process.waitFor();
            }
        }

        scanner.close();
    }
}