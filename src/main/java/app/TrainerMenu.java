package app;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

// CLI for the Trainer role: availability and schedule. 
public class TrainerMenu {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static void show(Scanner scanner) {
        SchedulingService service = new SchedulingService();

        // Simple "login": the trainer picks who they are
        service.listTrainers();
        System.out.print("Enter your Trainer ID: ");
        int trainerId;
        try {
            trainerId = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID.");
            return;
        }

        boolean back = false;
        while (!back) {
            System.out.println("\n================ TRAINER MENU (Trainer #" + trainerId + ") ================");
            System.out.println("1. View My Availability");
            System.out.println("2. Set Availability: Add Time Window");
            System.out.println("3. Set Availability: Update Time Window");
            System.out.println("4. Schedule View: My Upcoming PT Sessions & Classes");
            System.out.println("0. Back");
            System.out.print("Select an option: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        service.listAvailability(trainerId);
                        break;
                    case "2":
                        System.out.print("Start (yyyy-MM-dd HH:mm): ");
                        LocalDateTime start = LocalDateTime.parse(scanner.nextLine().trim(), FMT);
                        System.out.print("End   (yyyy-MM-dd HH:mm): ");
                        LocalDateTime end = LocalDateTime.parse(scanner.nextLine().trim(), FMT);
                        service.addAvailability(trainerId, start, end);
                        break;
                    case "3":
                        service.listAvailability(trainerId);
                        System.out.print("Availability ID to update: ");
                        int availabilityId = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("New start (yyyy-MM-dd HH:mm): ");
                        LocalDateTime newStart = LocalDateTime.parse(scanner.nextLine().trim(), FMT);
                        System.out.print("New end   (yyyy-MM-dd HH:mm): ");
                        LocalDateTime newEnd = LocalDateTime.parse(scanner.nextLine().trim(), FMT);
                        service.updateAvailability(trainerId, availabilityId, newStart, newEnd);
                        break;
                    case "4":
                        service.viewTrainerSchedule(trainerId);
                        break;
                    case "0":
                        back = true;
                        break;
                    default:
                        System.out.println("Invalid option.");
                }
            } catch (Exception e) {
                System.out.println("Input Error: " + e.getMessage());
            }
        }
    }
}
