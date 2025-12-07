
public class Menu {
    
    // Displays the menu with formatting
    public static void displayMenu(String[] menuOptions) {
        System.out.println("\n------------------------------------------");
        System.out.println("  Please choose from the following:      ");
        System.out.println("------------------------------------------");
        for (String option : menuOptions) {
            System.out.printf("  %-38s%n", option);
        }
        System.out.println("------------------------------------------");
        System.out.print("Enter your choice: ");
    }
    
    // ADD: Utility method for displaying success messages
    public static void displaySuccess(String message) {
        System.out.println("\nSUCCESS: " + message);
    }
    
    // ADD: Utility method for displaying error messages
    public static void displayError(String message) {
        System.out.println("\nERROR: " + message);
    }
}

