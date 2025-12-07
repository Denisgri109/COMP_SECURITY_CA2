import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Scanner;

// References: https://www.baeldung.com/java-aes-encryption-decryption

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("---------------------------------------------");
        System.out.println("    AES-256 File Encryption Tool         ");
        System.out.println("    Secure File Protection System        ");
        System.out.println("--------------------------------------------");

        while (true) {
            String[] menuOptions = {
                    "1. Encrypt File",
                    "2. Decrypt File",
                    "3. Quit the application"
            };
            Menu.displayMenu(menuOptions);
            String userOption = sc.nextLine().trim();

            if (userOption.equalsIgnoreCase("1")) {
                System.out.print("FileName: ");
                String fileName = sc.nextLine().trim();

                if (fileName.isEmpty()) {
                    Menu.displayError("Filename cannot be empty.");
                    continue;
                }

                File file = new File(fileName);
                if (file.exists()) {
                    String generatedKey = AesEncryption.encrypt(file);
                    
                    if (generatedKey != null) {
                        System.out.println("\n-------------------------------------------------");
                        Menu.displaySuccess("File encrypted to: ciphertext.txt");
                        System.out.println("Your encryption key (save this to decrypt!):");
                        System.out.println(generatedKey);
                        System.out.println("-------------------------------------------------");
                    } else {
                        Menu.displayError("Encryption failed.");
                    }
                } else {
                    Menu.displayError("File not found. Please try again.");
                }
            }
            else if (userOption.equalsIgnoreCase("2")) {
                System.out.print("FileName: ");
                String fileName = sc.nextLine().trim();

                if (fileName.isEmpty()) {
                    Menu.displayError("Filename cannot be empty.");
                    continue;
                }

                System.out.print("Enter secret key: ");
                String secretKey = sc.nextLine().trim();

                if (secretKey.isEmpty()) {
                    Menu.displayError("Key cannot be empty.");
                    continue;
                }

                if (secretKey.length() != 44) {
                    Menu.displayError("Invalid key format. Key must be 44 characters.");
                    continue;
                }

                File file = new File(fileName);
                if (file.exists()) {
                    writeFile(file, secretKey);
                } else {
                    Menu.displayError("File not found. Please try again.");
                }
            }
            else if (userOption.equalsIgnoreCase("3")) {
                System.out.println("\n------------------------------------------");
                System.out.println("  Thank you for using AES Encryption Tool ");
                System.out.println("             Goodbye!                     ");
                System.out.println("------------------------------------------");
                break;
            }
            else {
                Menu.displayError("Invalid input. Please try again.");
            }
        }
    }

    public static void writeFile(File fileToWrite, String key) {
        String decryptionFileWrite = AesEncryption.decrypt(fileToWrite, key);

        if (decryptionFileWrite == null) {
            Menu.displayError("Decryption failed. Please check your key.");
            return;
        }

        try {
            Files.write(Paths.get("plaintext.txt"), decryptionFileWrite.getBytes(StandardCharsets.UTF_8));
            Menu.displaySuccess("Decrypted data saved to plaintext.txt");
        } catch (Exception e) {
            Menu.displayError("Error writing to plaintext.txt: " + e.getMessage());
        }
    }
}