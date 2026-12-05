/**
 * BudgetApp - owns all the main objects (tracker, users, files, AI helper),
 * loads data at start-up, shows the login menu, and saves data on exit.
 */
public class BudgetApp {

    private BudgetTracker tracker;
    private UserManager userManager;
    private FileManager fileManager;
    private AIHelper aiHelper;
    private AIAssistant assistant;

    /** Loads saved data and creates a default admin on the very first run. */
    public BudgetApp() {
        tracker = new BudgetTracker();
        userManager = new UserManager();
        fileManager = new FileManager("data");
        fileManager.loadAll(userManager, tracker);

        if (userManager.getUserCount() == 0) {
            userManager.addUser(new Admin("admin", "admin123"));
            save();
        }
        aiHelper = new AIHelper("config.txt");
        assistant = new AIAssistant(aiHelper, tracker, fileManager);
    }

    public AIAssistant getAssistant() { return assistant; }

    public BudgetTracker getTracker() { return tracker; }
    public UserManager getUserManager() { return userManager; }
    public FileManager getFileManager() { return fileManager; }
    public AIHelper getAIHelper() { return aiHelper; }

    /** Saves all data to the text files. */
    public void save() {
        fileManager.saveAll(userManager, tracker);
    }

    /**
     * Validates and creates a new student account (used by both the text menu and the GUI).
     * Returns an error message, or null if the account was created.
     */
    public String registerStudent(String username, String password) {
        if (!UserManager.isValidUsername(username)) {
            return "Username must be 3-15 letters, digits or underscores.";
        }
        if (userManager.findUser(username) != null) {
            return "That username is already taken.";
        }
        if (password.length() < 4 || password.contains("|")) {
            return "Password must be at least 4 characters and cannot contain '|'.";
        }
        userManager.addUser(new Student(username, password));
        save();
        return null;
    }

    /**
     * Builds a prompt from the student's spending this month, asks the AI,
     * saves the reply to ai_log.txt and returns it.
     * @throws AIServiceException if the AI cannot be reached
     */
    public String requestAIAdvice(String username) throws AIServiceException {
        return assistant.savingTips(username);   // AIAssistant also logs the reply
    }

    /** Main menu loop: login, register, or exit. */
    public void run() {
        System.out.println("==================================================");
        System.out.println("          STUDENT BUDGET TRACKER");
        System.out.println("   Track your money, hit your goals, save more.");
        System.out.println("==================================================");
        if (!aiHelper.hasKey()) {
            System.out.println("(AI advice is offline: no API key in config.txt)");
        }

        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("1. Login");
            System.out.println("2. Register new student account");
            System.out.println("0. Save & exit");
            int choice = InputHelper.readInt("Choose: ", 0, 2);
            switch (choice) {
                case 1:
                    login();
                    break;
                case 2:
                    register();
                    break;
                case 0:
                    save();
                    System.out.println("All data saved. Goodbye!");
                    running = false;
                    break;
            }
        }
    }

    /** Asks for username and password, then opens the right menu for the role. */
    private void login() {
        String username = InputHelper.readLine("Username: ");
        String password = InputHelper.readLine("Password: ");
        User user = userManager.login(username, password);
        if (user == null) {
            System.out.println("Invalid username or password.");
            return;
        }
        System.out.println("Welcome, " + user.getUsername() + " (" + user.getRole() + ")");
        user.showMenu(this);   // polymorphism: Student and Admin show different menus
        save();
    }

    /** Creates a new student account. */
    private void register() {
        String username = InputHelper.readLine("New username (3-15 letters/digits/_): ");
        String password = InputHelper.readLine("New password (at least 4 characters): ");
        String error = registerStudent(username, password);
        if (error != null) {
            System.out.println(error);
        } else {
            System.out.println("Account created. You can now log in.");
        }
    }
}
