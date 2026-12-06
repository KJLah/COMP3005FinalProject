package app;

import models.FitnessGoal;
import models.HealthMetric;
import models.Member;
import models.MemberDashboard;

import java.util.List;
import java.util.Scanner;

import static app.ConsoleInput.*;

/** Person 1 - console menu for the MEMBER role. */
public class MemberMenu {

    private static final MemberService service = new MemberService();
    private final Scanner scanner;

    private MemberMenu(Scanner scanner) { this.scanner = scanner; }

    /** Same style as AdminMenu.show(scanner). */
    public static void show(Scanner scanner) {
        ConsoleInput.use(scanner);
        new MemberMenu(scanner).run();
    }

    private void run() {
        while (true) {
            System.out.println("\n===== MEMBER =====");
            System.out.println("1. Register as a new member");
            System.out.println("2. Log in (by email)");
            System.out.println("0. Back");
            switch (line("Choose: ")) {
                case "1": register(); break;
                case "2": login(); break;
                case "0": return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    // ---------------------------------------------------------------- register / login

    private void register() {
        System.out.println("\n--- Register ---");
        try {
            Member m = service.registerMember(
                    line("First name: "),
                    line("Last name: "),
                    line("Email: "),
                    optionalDate("Date of birth (YYYY-MM-DD, Enter to skip): "),
                    optional("Gender (Enter to skip): "),
                    optional("Phone (Enter to skip): "));
            System.out.println("Registered! Your member ID is " + m.getMemberId() + ".");
            loggedIn(m);
        } catch (IllegalArgumentException e) {
            System.out.println("Registration failed: " + e.getMessage());
        }
    }

    private void login() {
        Member m = service.findByEmail(line("Email: "));
        if (m == null) {
            System.out.println("No member found with that email.");
            return;
        }
        System.out.println("Welcome back, " + m.getFirstName() + "!");
        loggedIn(m);
    }

    // ---------------------------------------------------------------- logged-in menu

    private void loggedIn(Member member) {
        int id = member.getMemberId();
        while (true) {
            System.out.println("\n===== MEMBER: " + member.getFullName() + " =====");
            System.out.println("1. Dashboard");
            System.out.println("2. Update profile");
            System.out.println("3. Manage fitness goals");
            System.out.println("4. Log health metrics");
            System.out.println("5. View health history");
            System.out.println("6. Book PT sessions & group classes");
            System.out.println("0. Log out");
            try {
                switch (line("Choose: ")) {
                    case "1": dashboard(id); break;
                    case "2": member = updateProfile(id); break;
                    case "3": goals(id); break;
                    case "4": logMetric(id); break;
                    case "5": history(id); break;
                    case "6": MemberSchedulingMenu.show(scanner, id); break;   // Person 2's scheduling menu
                    case "0": return;
                    default: System.out.println("Invalid choice.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (RuntimeException e) {
                // e.g. dashboard view not created yet
                System.out.println("Something went wrong: " + e.getMessage());
            }
        }
    }

    // ---------------------------------------------------------------- operations

    private void dashboard(int id) {
        MemberDashboard d = service.getDashboard(id);
        System.out.println("\n--- Dashboard: " + d.getFullName() + " ---");
        if (d.getLastMetricAt() == null) {
            System.out.println("Latest health stats : none recorded yet");
        } else {
            System.out.println("Latest health stats (" + d.getLastMetricAt().toString().replace('T', ' ') + "):");
            System.out.println("   Weight     : " + show(d.getLatestWeight(), " kg"));
            System.out.println("   Height     : " + show(d.getLatestHeight(), " cm"));
            System.out.println("   Heart rate : " + show(d.getLatestHeartRate(), " bpm"));
            System.out.println("   Body fat   : " + show(d.getLatestBodyFat(), "%"));
        }
        System.out.println("Active goals        : " + d.getActiveGoals());
        for (FitnessGoal g : service.getGoals(id, true)) System.out.println("   - " + g);
        System.out.println("Past classes        : " + d.getPastClassCount());
        System.out.println("Upcoming classes    : " + d.getUpcomingClasses());
        System.out.println("Upcoming PT sessions: " + d.getUpcomingSessions()
                + (d.getNextSessionAt() == null ? "" : "  (next: " + d.getNextSessionAt().toString().replace('T', ' ') + ")"));
        pause();
    }

    private Member updateProfile(int id) {
        System.out.println("\n--- Update profile (press Enter to keep the current value) ---");
        Member m = service.updateProfile(id,
                optional("First name: "),
                optional("Last name: "),
                optional("Email: "),
                optionalDate("Date of birth (YYYY-MM-DD): "),
                optional("Gender: "),
                optional("Phone: "));
        System.out.println("Profile updated: " + m);
        return m;
    }

    private void goals(int id) {
        System.out.println("\n--- Your goals ---");
        List<FitnessGoal> all = service.getGoals(id, false);
        if (all.isEmpty()) System.out.println("(no goals yet)");
        all.forEach(g -> System.out.println("  " + g));

        System.out.println("\n1. Add a goal   2. Change a goal's status   0. Back");
        switch (line("Choose: ")) {
            case "1": {
                FitnessGoal g = service.addGoal(id,
                        line("Goal type (e.g. Target Weight (kg), Body Fat (%)): "),
                        doubleValue("Target value: "),
                        optionalDate("Target date (YYYY-MM-DD, Enter to skip): "));
                System.out.println("Added: " + g);
                break;
            }
            case "2": {
                int goalId = intValue("Goal ID: ");
                String status = line("New status (Active / Achieved / Cancelled): ");
                FitnessGoal g = service.updateGoalStatus(id, goalId, status);
                System.out.println("Updated: " + g);
                break;
            }
            default: break;
        }
    }

    private void logMetric(int id) {
        System.out.println("\n--- Log health metrics (press Enter to skip any) ---");
        HealthMetric hm = service.logHealthMetric(id,
                optionalDouble("Weight (kg): "),
                optionalDouble("Height (cm): "),
                optionalInt("Resting heart rate (bpm): "),
                optionalDouble("Body fat (%): "));
        System.out.println("Saved: " + hm);
    }

    private void history(int id) {
        List<HealthMetric> list = service.getHealthHistory(id);
        System.out.println("\n--- Health history (newest first) ---");
        if (list.isEmpty()) System.out.println("(no entries yet)");
        list.forEach(h -> System.out.println("  " + h));
        pause();
    }

    private static String show(Object v, String unit) { return v == null ? "-" : v + unit; }
}