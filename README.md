# SENsible: Student Budget & Expense Tracker

*Every sen makes sense.*

**WIX1002 Fundamentals of Programming · Hackathon · Group 10 · Track 8: Fintech & Personal Finance**

**SENsible** is a Java app that helps university students track their allowance, part-time pay and spending. It warns them before they overspend, helps them save toward goals, and gives AI money coaching based on their real data. It has a **Java Swing GUI** and a **Scanner text menu**, and both share one backend. The name comes from *sen*, the Malaysian cent: every sen counts, and spending it should make sense. Its mascot, **Sen**, is a one-sen coin whose face changes with your budget.

- **SDG 1 (No Poverty):** students see where their allowance goes, so they don't run out of money before the month ends.
- **SDG 4 (Quality Education), Target 4.4:** builds practical money skills.
- **SDG 8 (Decent Work & Economic Growth), Target 8.10:** builds financial literacy and saving habits early.
- **SDG 12 (Responsible Consumption):** category tracking makes wasteful spending visible.

![Dashboard](docs/screenshots/02b_dashboard_full.png)

## Try it online

**Live demo: https://sensible-2h3.pages.dev**

This is the same Java Swing app from this repository, compiled from `src/` and running in the browser with [CheerpJ](https://cheerpj.com). Nothing to install: open the link on a computer and wait 20–40 seconds the first time while the Java runtime loads. Log in with `demo / demo123` (student) or `admin / admin123` (admin).

- Data is still saved to `.txt` files (`data/`, `reports/`, `ai_log.txt`), in a private folder inside your browser.
- The AI coach works as usual: `AIHelper` sends its `HttpURLConnection` request to the website, which adds the API key on the server, so the key is never in the browser.
- To run the project the normal way, see [How to run](#how-to-run) below.

## Features

### Student
| Feature | GUI page | Text menu |
|---|---|---|
| Record income (Allowance, Part-time Job, Scholarship/PTPTN, Others) | Add Transaction | 1 |
| Record an expense by category, with an **AI category suggestion** | Add Transaction | 2 |
| Check balance, plus this month's income, spending and net | Dashboard | 3 |
| Set a monthly budget; warning at 80% and when exceeded | Budget & Goals | 4 |
| Spending by category (donut chart and bars) | Dashboard, Budget & Goals | 5 |
| View, search, filter and delete transactions | Transactions | 6 |
| Monthly report, saved to `reports/` | Reports | 7 |
| **AI Money Coach**: saving tips, budget plan, free questions | AI Coach | 8 |
| Change password | (text menu) | 9 |
| **Savings goals**: create, add money, see progress, delete | Budget & Goals | 10 |
| **Budget history**: every month's budget, spent and status, newest first (click a month to open it) | Budget & Goals | 11 |
| 6-month income vs. expense trend chart, tip of the day | Dashboard | |
| **Sen the mascot** reacts to the budget (happy, okay, worried, over budget, sleepy) | Dashboard | |

### Admin
| Feature | GUI page | Text menu |
|---|---|---|
| Overview stats: students, transactions, spending tracked, AI replies | Overview | |
| View all users with transaction counts and balances | Overview, Users | 1 |
| Reset a student's password | Users | 3 |
| Delete a student and all their data | Users | 4 |
| Add expense categories | Categories | 2 |
| Read the AI log | AI Log | 5 |

Data is saved after every change and again on exit, then loaded back when the program starts.

## AI features

All AI calls go through `AIHelper.ask(String prompt)`. `AIAssistant` builds the prompts from the student's real data and logs every reply.

| Feature | What the AI gets | What the student sees | Offline fallback |
|---|---|---|---|
| **Saving tips** | This month's income, spending per category and budget | 3 personalised tips | Rule-based tips from the biggest category |
| **Budget plan** | Income and spending per category | A suggested limit for each category | 50/30/20 rule calculated from income |
| **Ask a question** | The student's question and a summary of their finances | A short answer in the chat | A general tip |
| **Smart category** | The expense note, e.g. "Grab to Mid Valley" | The suggested category (checked against the real list) | Keyword matching with a 2D array |

If `config.txt` is missing, the key is wrong, or there is no internet, `AIHelper` throws `AIServiceException`. Every feature catches it, shows a clear message, and gives the offline answer instead. The rest of the app keeps working. In the GUI, AI calls run in a `SwingWorker`, so the window never freezes.

## How to run

### NetBeans
1. **File → New Project → Java with Ant → Java Project with Existing Sources.**
2. Set the project folder to this folder and add `src` as the source folder.
3. Main class: `Main`. Set **Project Properties → Run → Working Directory** to this folder, so `data/` and `config.txt` are found.
4. Run. Choose **1** for the GUI or **2** for the text menu.

### Command line (Java 17 or newer)
```bash
javac -d out src/*.java
java -cp out Main
```
`java -cp out Main --gui` and `java -cp out Main --console` skip the question.

### Demo accounts
| Username | Password | Role |
|---|---|---|
| `demo` | `demo123` | Student, with sample data for Nov–Dec 2026 and two savings goals |
| `admin` | `admin123` | Admin |

## AI setup (for the evaluator)
1. Copy `config.example.txt` and rename the copy to `config.txt`.
2. Replace `your_api_key_here` with a real API key. The default is ILMU by YTL AI Labs (`ilmu-v3.1`), a Malaysian AI service. Any OpenAI-compatible chat API works: change `API_URL` and `MODEL`.
3. Run the app, log in as `demo`, and open **AI Coach** (GUI) or **8. AI Money Coach** (text menu). The status at the top of the chat says **AI online** when a key is set.

`config.txt` is in `.gitignore`, so the real key is never in the source code or on GitHub. Without a key, the app runs in offline mode.

## File formats
Fields are separated by `|`. The `|` character is removed from user input so it can never break a line.

| File | Format | Example |
|---|---|---|
| `data/users.txt` | `username\|password\|role` | `demo\|demo123\|STUDENT` |
| `data/transactions.txt` | `type\|id\|username\|date\|amount\|source-or-category\|note` | `EXPENSE\|T0007\|demo\|2026-12-02\|15.50\|Food\|Nasi lemak` |
| `data/budgets.txt` | `username\|month\|limit` | `demo\|2026-12\|450.00` |
| `data/goals.txt` | `username\|name\|target\|saved\|deadline` | `demo\|New laptop\|3000.00\|850.00\|2027-03-31` |
| `data/categories.txt` | one category name per line | `Food` |
| `config.txt` | `KEY=value` lines (`API_KEY`, `API_URL`, `MODEL`) | `MODEL=ilmu-v3.1` |
| `ai_log.txt` | `[yyyy-MM-dd HH:mm] user=<name> feature=<feature>`, then the reply, then a dashed line | `[2026-12-05 11:51] user=demo feature=saving-tips` |
| `reports/report_<user>_<month>.txt` | the monthly report exactly as shown on screen | `reports/report_demo_2026-12.txt` |

Dates use `YYYY-MM-DD` and months use `YYYY-MM`. Lines that can't be parsed are skipped with a warning instead of crashing the program.

## Class design (36 classes)

### Logic (20 classes)
| Class | Purpose |
|---|---|
| `Main` | Entry point; chooses GUI or text menu |
| `BudgetApp` | Owns all objects; login/register menu; save on exit |
| `User` *(abstract)* | Username and password; abstract `getRole()`, `showMenu()`, `openDashboard()` |
| `Student` extends `User` | Student text menu, AI coach and goals sub-menus; opens `StudentFrame` |
| `Admin` extends `User` | Admin text menu; opens `AdminFrame` |
| `UserManager` | `User[] users` + `int userCount`; login, find, add, remove |
| `Transaction` *(abstract)* | id, date, amount, note; abstract `getSignedAmount()`, `getType()`, `getLabel()` |
| `Income` extends `Transaction` | Positive amount, income source |
| `Expense` extends `Transaction` | Negative amount, category |
| `Budget` | Monthly limit; `isExceeded()`, `percentUsed()`, `getRemaining()` |
| `SavingsGoal` | Target, saved amount, deadline; `addSaving()` throws `InvalidAmountException` |
| `BudgetTracker` | `Transaction[]`, `Budget[]`, `SavingsGoal[]`, each with its own `int` counter; loop-based add, search, delete and totals; `getBudgetsFor()` sorts the budget history with a bubble sort |
| `Category` | `String[]` of expense categories + `int` counter |
| `FileManager` | Loads and saves all `.txt` files; writes reports; appends to the AI log |
| `ReportGenerator` | Monthly report, AI data summary, 6-month trend (`double[][]`) |
| `AIHelper` | `ask(String prompt)` with `HttpURLConnection`; JSON built and parsed with String methods only |
| `AIAssistant` | The 4 AI features, logging to `ai_log.txt`, and offline fallbacks |
| `InputHelper` | Validated `Scanner` input and money formatting |
| `AIServiceException` | Custom checked exception for AI failures |
| `InvalidAmountException` | Custom checked exception for invalid money amounts |

### GUI (16 classes)
| Class | Purpose |
|---|---|
| `LoginFrame` | Welcome screen with Sen and animated floating coins (`javax.swing.Timer`), login and register |
| `StudentFrame` | Sidebar with 6 pages: Dashboard, Transactions, Add, Budget & Goals, Reports, AI Coach |
| `AdminFrame` | Sidebar with 4 pages: Overview, Users, Categories, AI Log |
| `SidebarPanel` | Gradient navigation bar with the coin logo, icons, user avatar and log-out |
| `Theme` | Colours, fonts and helper methods for one consistent look |
| `RoundedPanel` | Card with rounded corners, a soft shadow and an optional gradient |
| `ModernButton` | Rounded button with hover effect |
| `NavIcon` | Icons drawn with Java 2D (no image files) |
| `DonutChartPanel` | Spending-by-category donut chart |
| `TrendChartPanel` | 6-month income vs. expense bar chart |
| `CategoryChartPanel` | Category bars scaled to the budget |
| `ProgressRing` | Circular budget meter that turns green, orange or red |
| `Toast` | Pop-up notification, e.g. "Saved T0012" |
| `TransactionTableModel` | JTable model that reads straight from the transaction array |
| `UserTableModel` | JTable model for the admin user list |
| `SenMascot` | Sen, the coin mascot, drawn with Java 2D in 5 moods; also draws the logo coin |

## Requirement checklist

| Requirement | Where it is met |
|---|---|
| At least 10 classes | 36 classes in `src/` |
| Text menu that reads input with `Scanner` | `BudgetApp`, `Student.showMenu()`, `Admin.showMenu()`, `InputHelper` |
| Plain arrays + `int` counter; no `ArrayList`/`LinkedList`/`HashMap` | `User[]`+`userCount`, `Transaction[]`+`transactionCount`, `Budget[]`+`budgetCount`, `SavingsGoal[]`+`goalCount`, `String[]`+`count` |
| Loops for search, add, delete | `BudgetTracker` (add grows the array by copying; delete shifts elements left; budget history uses nested loops for a bubble sort), `UserManager`, `Category` |
| Save to `.txt`, reload on restart, documented formats | `FileManager`; formats table above |
| Reports saved to file | `ReportGenerator` → `reports/report_<user>_<month>.txt` |
| Menus and business rules for every role | Student (10 options) and Admin (5 options), in both the GUI and the text menu |
| Comments on each class and key method | Javadoc header on every class and key method |
| `AIHelper.ask(String prompt)` with `HttpURLConnection` | `AIHelper.ask()` |
| JSON built and parsed with String methods only | `AIHelper.escapeJson()`, `extractContent()` (`indexOf`, `charAt`, `substring`) |
| API key in `config.txt`, not in source or GitHub | `config.txt` in `.gitignore`; `config.example.txt` provided |
| Setup instructions for the evaluator | "AI setup" section above |
| `AIServiceException` thrown, caught, fallback shown | Every AI feature in `Student`, `StudentFrame`, `AIAssistant` |
| AI output used in a useful feature | Saving tips, budget plan, Q&A, automatic expense categories |
| Every AI reply shown logged to `ai_log.txt` | `AIAssistant.askAndLog()` |
| *(Optional)* Abstract parent + 2 subclasses, polymorphism | `User → Student/Admin` (`showMenu`, `openDashboard`); `Transaction → Income/Expense` (`getSignedAmount`) |
| *(Optional)* Custom exceptions | `AIServiceException`, `InvalidAmountException` |
| *(Optional)* Invalid input never crashes | `InputHelper` re-asks; the GUI shows error dialogs; bad file lines are skipped |

## Course topics used (Week 1 to Week 10)

| Week / topic | Example in the code |
|---|---|
| Java fundamentals: variables, operators, `Scanner`, output formatting | `InputHelper.readAmount()`, `String.format` in `ReportGenerator` |
| Selection: `if/else`, `switch`, ternary | `BudgetApp` and `Admin` menus use `switch`; budget warnings in `Student.recordExpense()` |
| Loops: `for`, `while`, `do-while` | Totals in `BudgetTracker`; `do-while` sub-menus in `Student`; `while` loop counting log entries in `AdminFrame` |
| Methods: parameters, return values, **overloading** | `InputHelper.formatRM(double)` and `formatRM(double, boolean)` |
| 1D arrays | All object storage; `Category` names; `AIAssistant.TIPS` |
| **2D arrays** | `AIAssistant.KEYWORDS` (`String[][]`); `ReportGenerator.getMonthlyTrend()` returns `double[][]` |
| Strings | Manual JSON parsing in `AIHelper`; `split("\\|")` in `FileManager`; `StringBuilder` reports |
| File I/O | `Scanner(File)` to read and `FileWriter`/`PrintWriter` to write, in `FileManager` |
| `Random`, `Math` | `AIAssistant.tipOfTheDay()`; rounding money with `Math.round` |
| Classes and objects: constructors, **constructor overloading**, encapsulation, `static`, `this` | `SavingsGoal` (2 constructors), private fields with getters, static `Category` |
| Inheritance and polymorphism (extra) | `User`, `Transaction` hierarchies |
| Exceptions (extra) | Custom checked exceptions, `try/catch` everywhere input or I/O can fail |

## UI design

Violet and pink for the brand, *sen* gold for the logo and highlights, green for money in and red for money out.

![SENsible UI design sheet](docs/screenshots/16_ui_design.png)

## Screenshots

| | |
|---|---|
| ![Login](docs/screenshots/01_login.png) | ![Transactions](docs/screenshots/03_transactions.png) |
| ![Add transaction](docs/screenshots/04_add.png) | ![Budget and goals](docs/screenshots/05_budget.png) |
| ![Reports](docs/screenshots/06_reports.png) | ![AI coach online (ILMU)](docs/screenshots/17_ai_online.png) |
| ![AI coach offline fallback](docs/screenshots/07_ai.png) | ![Admin users](docs/screenshots/09_admin_users.png) |
| ![Admin overview](docs/screenshots/08_admin.png) | ![Admin categories](docs/screenshots/10_admin_categories.png) |

## Suggested team split

| Member | Classes (9 each, 36 in total) | Topics to explain at the viva |
|---|---|---|
| 1 (leader) | `Main`, `BudgetApp`, `User`, `Student`, `Admin`, `UserManager`, `LoginFrame`, `AdminFrame`, `UserTableModel` | Menus, roles, inheritance, polymorphism, login and admin screens |
| 2 | `Transaction`, `Income`, `Expense`, `Budget`, `SavingsGoal`, `BudgetTracker`, `Category`, `TransactionTableModel`, `ProgressRing` | Arrays and counters, add/search/delete loops, budget and goal rules, JTable model |
| 3 | `FileManager`, `ReportGenerator`, `InputHelper`, `InvalidAmountException`, `TrendChartPanel`, `CategoryChartPanel`, `DonutChartPanel`, `Theme`, `Toast` | File I/O, file formats, 2D arrays, input validation, charts drawn with Java 2D |
| 4 | `AIHelper`, `AIAssistant`, `AIServiceException`, `StudentFrame`, `SidebarPanel`, `NavIcon`, `ModernButton`, `RoundedPanel`, `SenMascot` | HTTP, manual JSON, fallbacks, logging, the student dashboard and custom components |
