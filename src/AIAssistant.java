import java.util.Random;

/**
 * AIAssistant - the four AI features of the app. Every request goes through
 * AIHelper.ask(), and every reply shown to the user is saved to ai_log.txt.
 *
 *   1. savingTips()      - 3 personalised saving tips from this month's spending
 *   2. budgetPlan()      - a suggested budget split per category
 *   3. ask()             - answers any money question ("AI Money Coach" chat)
 *   4. suggestCategory() - picks the expense category from the student's note
 *
 * Each feature also has an offline fallback used when AIServiceException is thrown.
 */
public class AIAssistant {

    /** Keywords used by the offline category guesser: first column is the category (2D array). */
    private static final String[][] KEYWORDS = {
        {"Food", "food", "makan", "lunch", "dinner", "breakfast", "nasi", "mamak", "cafe", "coffee", "kopi",
            "teh", "mcd", "kfc", "pizza", "grocer", "restaurant", "foodpanda", "grabfood", "snack", "drink", "roti"},
        {"Transport", "grab", "bus", "lrt", "mrt", "train", "taxi", "petrol", "fuel", "parking", "toll",
            "touch n go", "tng", "ktm", "rapid", "e-hailing"},
        {"Entertainment", "movie", "cinema", "gsc", "tgv", "concert", "game", "netflix", "spotify",
            "karaoke", "bowling", "steam", "ticket"},
        {"Shopping", "shopee", "lazada", "shirt", "clothes", "shoes", "mall", "uniqlo", "tiktok", "zara", "bag"},
        {"Bills", "bill", "phone", "prepaid", "postpaid", "internet", "wifi", "rent", "electric", "water",
            "unifi", "hotlink", "celcom", "digi", "maxis", "subscription"},
        {"Education", "book", "textbook", "print", "stationery", "course", "tuition", "fees", "laptop",
            "udemy", "notes", "lab"}
    };

    /** Money tips shown as "Tip of the day". */
    private static final String[] TIPS = {
        "Pay yourself first: move 10% of your allowance to savings the day it arrives.",
        "Cooking 3 meals a week instead of eating out can save RM100+ a month.",
        "Wait 24 hours before any non-essential purchase over RM50.",
        "Use a student fare card for LRT/MRT - it adds up over a semester.",
        "Check subscriptions: cancel the ones you haven't used this month.",
        "Bring a water bottle - RM2 drinks every day cost RM60 a month.",
        "Buy used textbooks or borrow from the library before buying new.",
        "Set a weekly cash limit for food and stick to it."
    };

    private AIHelper ai;
    private BudgetTracker tracker;
    private ReportGenerator reports;
    private FileManager files;

    public AIAssistant(AIHelper ai, BudgetTracker tracker, FileManager files) {
        this.ai = ai;
        this.tracker = tracker;
        this.reports = new ReportGenerator(tracker);
        this.files = files;
    }

    /** True when an API key is configured, so the AI can be tried. */
    public boolean isOnline() {
        return ai.hasKey();
    }

    // ------------------------------------------------------------ AI features

    /** Feature 1: three saving tips based on this month's data. */
    public String savingTips(String username) throws AIServiceException {
        String prompt = "You are a friendly financial coach for Malaysian university students. "
                + "Based on this student's data below, give exactly 3 short, practical saving tips "
                + "(max 120 words total, use RM, plain text, no markdown).\n\n"
                + reports.buildAISummary(username, InputHelper.currentMonth());
        return askAndLog(username, "saving-tips", prompt);
    }

    /** Feature 2: a suggested monthly budget for each category. */
    public String budgetPlan(String username) throws AIServiceException {
        String prompt = "You are a financial coach for Malaysian university students. Using the data below, "
                + "suggest a realistic monthly budget for each of these categories: " + categoryList()
                + ". Also suggest a monthly savings amount. The total must not be more than the income. "
                + "Reply with one line per category in the form 'Category: RMxx - short reason', "
                + "then one line of advice. Plain text, no markdown, max 150 words.\n\n"
                + reports.buildAISummary(username, InputHelper.currentMonth());
        return askAndLog(username, "budget-plan", prompt);
    }

    /** Feature 3: answers a free question, using the student's data as context. */
    public String ask(String username, String question) throws AIServiceException {
        String prompt = "You are 'Coach', a friendly money coach for a Malaysian university student. "
                + "Answer the student's question in max 100 words, plain text, no markdown, using RM. "
                + "Use their data when it helps.\n\nStudent data:\n"
                + reports.buildAISummary(username, InputHelper.currentMonth())
                + "\nQuestion: " + question;
        return askAndLog(username, "chat", prompt);
    }

    /**
     * Feature 4: chooses the expense category from a short note such as "Grab to Mid Valley".
     * @return one of the categories in Category
     * @throws AIServiceException if the AI is unavailable or replies with an unknown category
     */
    public String suggestCategory(String username, String note) throws AIServiceException {
        String prompt = "Classify this university student's expense into exactly one of these categories: "
                + categoryList() + ". Reply with the category name only.\nExpense: " + note;
        String reply = askAndLog(username, "auto-category", prompt);
        String lower = reply.toLowerCase();
        for (int i = 0; i < Category.getCount(); i++) {
            if (lower.contains(Category.get(i).toLowerCase())) {
                return Category.get(i);
            }
        }
        throw new AIServiceException("AI replied with an unknown category: " + reply);
    }

    /** Sends the prompt and saves the reply to ai_log.txt before returning it. */
    private String askAndLog(String username, String feature, String prompt) throws AIServiceException {
        String reply = ai.ask(prompt);
        files.appendToFile("ai_log.txt", "[" + InputHelper.now() + "] user=" + username + " feature=" + feature
                + "\n" + reply + "\n----------------------------------------\n");
        return reply;
    }

    /** "Food, Transport, ..." built from the category array. */
    private String categoryList() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Category.getCount(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(Category.get(i));
        }
        return sb.toString();
    }

    // ------------------------------------------------------------ offline fallbacks

    /** Offline version of feature 1. */
    public String offlineSavingTips(String username) {
        return reports.buildOfflineTip(username, InputHelper.currentMonth());
    }

    /** Offline version of feature 2: the 50/30/20 rule applied to this month's income. */
    public String offlineBudgetPlan(String username) {
        String month = InputHelper.currentMonth();
        double income = tracker.getTotalIncome(username, month);
        if (income == 0) {
            return "Record this month's income first, then I can split it for you using the 50/30/20 rule.";
        }
        return "Using the 50/30/20 rule on your income of " + InputHelper.formatRM(income) + ":\n"
                + "- Needs (food, transport, bills): " + InputHelper.formatRM(income * 0.5) + "\n"
                + "- Wants (entertainment, shopping): " + InputHelper.formatRM(income * 0.3) + "\n"
                + "- Savings: " + InputHelper.formatRM(income * 0.2) + "\n"
                + "Set " + InputHelper.formatRM(income * 0.8) + " as your monthly budget to save the rest.";
    }

    /** Offline version of feature 3. */
    public static String offlineAnswer() {
        return "I can't reach the AI right now, so here's a general tip: " + tipOfTheDay();
    }

    /** Offline version of feature 4: looks for keywords in the note. Returns "Others" if none match. */
    public static String guessCategory(String note) {
        String lower = note.toLowerCase();
        for (int row = 0; row < KEYWORDS.length; row++) {
            for (int col = 1; col < KEYWORDS[row].length; col++) {
                if (lower.contains(KEYWORDS[row][col]) && Category.exists(KEYWORDS[row][0])) {
                    return KEYWORDS[row][0];
                }
            }
        }
        return "Others";
    }

    /** A random money tip. */
    public static String tipOfTheDay() {
        return TIPS[new Random().nextInt(TIPS.length)];
    }
}
