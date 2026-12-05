package app;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;
import java.math.BigDecimal;

public class AdminMenu {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static void show(Scanner scanner) {
        AdminService adminService = new AdminService();
        boolean back = false;

        while (!back) {
            System.out.println("\n================ ADMIN MENU ================");
            System.out.println("1. View All Rooms, Classes, Equipment & Invoices");
            System.out.println("2. Room Booking: Assign Room to Group Class");
            System.out.println("3. Class Management: Create Group Class");
            System.out.println("4. Class Management: Update Group Class");
            System.out.println("5. Equipment Maintenance: Log New Issue");
            System.out.println("6. Equipment Maintenance: Update Status / Resolve");
            System.out.println("7. Billing: Generate New Invoice");
            System.out.println("8. Billing: Add Line Item to Invoice");
            System.out.println("9. Billing: Record Payment");
            System.out.println("0. Exit");
            System.out.print("Select an option: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        adminService.listAllAdminRecords();
                        break;
                    case "2":
                        System.out.print("Enter Class ID: ");
                        int CID = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Enter Room ID: ");
                        int RID = Integer.parseInt(scanner.nextLine().trim());
                        adminService.assignRoomToClass(CID, RID);
                        break;
                    case "3":
                        System.out.print("Class Name: ");
                        String name = scanner.nextLine().trim();
                        System.out.print("Trainer ID: ");
                        int TID = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Room ID: ");
                        int roomId = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Start Time (yyyy-MM-dd HH:mm): ");
                        LocalDateTime start = LocalDateTime.parse(scanner.nextLine().trim(), FMT);
                        System.out.print("End Time (yyyy-MM-dd HH:mm): ");
                        LocalDateTime end = LocalDateTime.parse(scanner.nextLine().trim(), FMT);
                        System.out.print("Class Capacity: ");
                        int cap = Integer.parseInt(scanner.nextLine().trim());
                        adminService.createGroupClass(name, TID, roomId, start, end, cap);
                        break;

                    case "4":
                        System.out.print("Class ID to update: ");
                        int upClassId = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("New Trainer ID: ");
                        int upTrainerID = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("New Room ID: ");
                        int upRoomID = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("New Start Time (yyyy-MM-dd HH:mm): ");
                        LocalDateTime upStart = LocalDateTime.parse(scanner.nextLine().trim(), FMT);
                        System.out.print("New End Time (yyyy-MM-dd HH:mm): ");
                        LocalDateTime upEnd = LocalDateTime.parse(scanner.nextLine().trim(), FMT);
                        System.out.print("New Capacity: ");
                        int upCap = Integer.parseInt(scanner.nextLine().trim());
                        adminService.updateGroupClass(upClassId, upTrainerID, upRoomID, upStart, upEnd, upCap);
                        break;

                    case "5":
                        System.out.print("Equipment ID: ");
                        int equipmentID = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Issue description: ");
                        String issue = scanner.nextLine().trim();
                        adminService.logEquipmentIssue(equipmentID, issue);
                        break;

                    case "6":
                        System.out.print("Maintenance Log ID: ");
                        int logId = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("New Status (Open / In Progress / Resolved): ");
                        String status = scanner.nextLine().trim();
                        adminService.updateMaintenanceStatus(logId, status);
                        break;

                    case "7":
                        System.out.print("Member ID: ");
                        int MID = Integer.parseInt(scanner.nextLine().trim());
                        adminService.generateInvoice(MID);
                        break;
                    case "8":
                        System.out.print("Invoice ID: ");
                        int invoiceID = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Item Description: ");
                        String desc = scanner.nextLine().trim();
                        System.out.print("Amount: ");
                        BigDecimal amt = new BigDecimal(scanner.nextLine().trim());
                        adminService.addInvoiceLineItem(invoiceID, desc, amt);
                        break;

                    case "9":
                        System.out.print("Invoice ID: ");
                        int payInvoiceID = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Payment Amount: ");
                        BigDecimal payAmount = new BigDecimal(scanner.nextLine().trim());
                        System.out.print("Method (Credit Card / Debit / Cash / E-Transfer): ");
                        String method = scanner.nextLine().trim();
                        adminService.recordPayment(payInvoiceID, payAmount, method);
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
