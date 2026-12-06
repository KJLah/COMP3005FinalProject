package app;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

/**
 * CLI for the Member's scheduling features (PT sessions + group classes).
 * Khadija's member menu can call MemberSchedulingMenu.show(scanner, memberId) once a member is logged in.
 */
public class MemberSchedulingMenu {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static void show(Scanner scanner, int memberId) {
        SchedulingService service = new SchedulingService();

        boolean back = false;
        while (!back) {
            System.out.println("\n================ MEMBER SCHEDULING (Member #" + memberId + ") ================");
            System.out.println("1. View My Upcoming Sessions & Classes");
            System.out.println("2. PT Session: Book");
            System.out.println("3. PT Session: Reschedule");
            System.out.println("4. PT Session: Cancel");
            System.out.println("5. Group Classes: View Upcoming");
            System.out.println("6. Group Classes: Register");
            System.out.println("0. Back");
            System.out.print("Select an option: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        service.listMemberBookings(memberId);
                        break;
                    case "2":
                        service.listTrainers();
                        System.out.print("Trainer ID: ");
                        int trainerId = Integer.parseInt(scanner.nextLine().trim());
                        service.listAvailability(trainerId);
                        System.out.print("Room ID: ");
                        int roomId = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Start (yyyy-MM-dd HH:mm): ");
                        LocalDateTime start = LocalDateTime.parse(scanner.nextLine().trim(), FMT);
                        System.out.print("End   (yyyy-MM-dd HH:mm): ");
                        LocalDateTime end = LocalDateTime.parse(scanner.nextLine().trim(), FMT);
                        service.bookPTSession(memberId, trainerId, roomId, start, end);
                        break;
                    case "3":
                        service.listMemberBookings(memberId);
                        System.out.print("Session ID to reschedule: ");
                        int sessionId = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("New start (yyyy-MM-dd HH:mm): ");
                        LocalDateTime newStart = LocalDateTime.parse(scanner.nextLine().trim(), FMT);
                        System.out.print("New end   (yyyy-MM-dd HH:mm): ");
                        LocalDateTime newEnd = LocalDateTime.parse(scanner.nextLine().trim(), FMT);
                        System.out.print("New Room ID (press Enter to keep the same room): ");
                        String roomInput = scanner.nextLine().trim();
                        Integer newRoomId = roomInput.isEmpty() ? null : Integer.parseInt(roomInput);
                        service.reschedulePTSession(memberId, sessionId, newStart, newEnd, newRoomId);
                        break;
                    case "4":
                        service.listMemberBookings(memberId);
                        System.out.print("Session ID to cancel: ");
                        int cancelId = Integer.parseInt(scanner.nextLine().trim());
                        service.cancelPTSession(memberId, cancelId);
                        break;
                    case "5":
                        service.listUpcomingClasses();
                        break;
                    case "6":
                        service.listUpcomingClasses();
                        System.out.print("Class ID: ");
                        int classId = Integer.parseInt(scanner.nextLine().trim());
                        service.registerForClass(memberId, classId);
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
