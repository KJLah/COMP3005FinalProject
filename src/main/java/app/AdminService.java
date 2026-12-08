package app;

import models.*;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class AdminService {

    //Check if a room has any overlapping GroupClass or PTSession
    private boolean isRoomAvailable(Session session, int roomId, LocalDateTime start, LocalDateTime end, Integer excludeClassId) {
        String classHql = "SELECT COUNT(gc) FROM GroupClass gc WHERE gc.room.roomId = :roomId " +
                "AND gc.startTime < :end AND gc.endTime > :start" +
                (excludeClassId != null ? " AND gc.classId <> :excludeId" : "");

        var classQuery = session.createQuery(classHql, Long.class)
                .setParameter("roomId", roomId)
                .setParameter("start", start)
                .setParameter("end", end);

        if (excludeClassId != null) {
            classQuery.setParameter("excludeId", excludeClassId);
        }
        if (classQuery.getSingleResult() > 0) {
            return false;
        }

        String ptHql = "SELECT COUNT(pt) FROM PTSession pt WHERE pt.room.roomId = :roomId " +
                "AND pt.status <> 'Cancelled' AND pt.startTime < :end AND pt.endTime > :start";

        Long ptConflicts = session.createQuery(ptHql, Long.class)
                .setParameter("roomId", roomId)
                .setParameter("start", start)
                .setParameter("end", end)
                .getSingleResult();

        return ptConflicts == 0;
    }

    // can assign trainer
    private boolean canAssignTrainer(Session session, Trainer trainer, LocalDateTime start, LocalDateTime end, int excludedClassId){
        if (trainer.getAvailability().stream().noneMatch(window -> window.covers(start, end))){
            return false;
        }

        long classes = session.createQuery(
                "SELECT COUNT(gc) FROM GroupClass gc "
                                + "WHERE gc.trainer = :trainer AND gc.classId <> :excluded "
                                + "AND gc.startTime < :end AND gc.endTime > :start", Long.class)
                .setParameter("trainer", trainer)
                .setParameter("excluded", excludedClassId)
                .setParameter("start", start)
                .setParameter("end", end)
                .getSingleResult();

        long sessions = session.createQuery(
                        "SELECT COUNT(pt) FROM PTSession pt "
                                + "WHERE pt.trainer = :trainer AND pt.status <> 'Cancelled' "
                                + "AND pt.startTime < :end AND pt.endTime > :start", Long.class)
                .setParameter("trainer", trainer)
                .setParameter("start", start)
                .setParameter("end", end)
                .getSingleResult();

        return classes == 0 && sessions == 0;

    }

    //assigns or reassign a room to a class, preventing double-booking
    public void assignRoomToClass(int classId, int roomId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();

            GroupClass groupClass = session.get(GroupClass.class, classId);
            Room room = session.get(Room.class, roomId);

            if (groupClass == null || room == null) {
                System.out.println("ERROR: Class or Room not found.");
                return;
            }
            if (groupClass.getCapacity() > room.getCapacity()) {
                System.out.println("ERROR: Room capacity (" + room.getCapacity() +
                        ") is smaller than class capacity (" + groupClass.getCapacity() + ").");
                return;
            }
            if (!isRoomAvailable(session, roomId, groupClass.getStartTime(), groupClass.getEndTime(), classId)) {
                System.out.println("FAILURE: Room '" + room.getName() + "' is already booked at that time.");
                return;
            }

            groupClass.setRoom(room);
            session.merge(groupClass);
            transaction.commit();
            System.out.println("SUCCESS: Assigned '" + room.getName() + "' to class '" + groupClass.getName() + "'.");
        }
    }

    //Create a new group class
    public void createGroupClass(String name, int trainerId, int roomId, LocalDateTime start, LocalDateTime end, int capacity) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();

            Trainer trainer = session.get(Trainer.class, trainerId);
            Room room = session.get(Room.class, roomId);

            if (trainer == null || room == null) {
                System.out.println("ERROR: Trainer or Room not found.");
                return;
            }
            if (!end.isAfter(start)) {
                System.out.println("ERROR: End time must be after start time.");
                return;
            }
            if (capacity <= 0 || capacity > room.getCapacity()) {
                System.out.println("FAILURE: Class capacity (" + capacity + ") exceeds room capacity (" + room.getCapacity() + ").");
                return;
            }
            if (!isRoomAvailable(session, roomId, start, end, null)) {
                System.out.println("FAILURE: Room '" + room.getName() + "' is already booked during that time.");
                return;
            }

            if (!canAssignTrainer(session, trainer, start, end, -1)){
                transaction.rollback();
                System.out.println("FAILURE: Trainer is unavailable or already book");
                return;
            }

            GroupClass newClass = new GroupClass(name, trainer, room, start, end, capacity);
            session.persist(newClass);
            transaction.commit();
            System.out.println("SUCCESS: Created class '" + name + "' with ID " + newClass.getClassId() + ".");
        }
    }

    // 2B. CLASS MANAGEMENT: Update an existing group class
    public void updateGroupClass(int classId, int trainerId, int roomId, LocalDateTime start, LocalDateTime end, int capacity) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();

            GroupClass groupClass = session.get(GroupClass.class, classId);
            Trainer trainer = session.get(Trainer.class, trainerId);
            Room room = session.get(Room.class, roomId);

            if (groupClass == null || trainer == null || room == null) {
                System.out.println("ERROR: Class, Trainer, or Room not found.");
                return;
            }
            if (!end.isAfter(start)) {
                System.out.println("ERROR: End time must be after start time.");
                return;
            }
            if (capacity <= 0 || capacity > room.getCapacity()) {
                System.out.println("FAILURE: Class capacity (" + capacity + ") exceeds room capacity (" + room.getCapacity() + ").");
                return;
            }
            if (!isRoomAvailable(session, roomId, start, end, classId)) {
                System.out.println("FAILURE: Room '" + room.getName() + "' has a scheduling conflict.");
                return;
            }

            if (!canAssignTrainer(session, trainer, start, end, classId)){
                transaction.rollback();
                System.out.println("FAILURE: Trainer is unavailable or already book");
                return;
            }

            long registered = session.createQuery(
                    "SELECT COUNT (cr) FROM ClassRegistration cr WHERE cr.groupClass = :groupClass",
                    Long.class)
                    .setParameter("groupClass", groupClass)
                    .getSingleResult();

            if (capacity < registered){
                transaction.rollback();
                System.out.println("FAILURE: This class already has " + registered + " registrations");
                return;
            }

            groupClass.setTrainer(trainer);
            groupClass.setRoom(room);
            groupClass.setStartTime(start);
            groupClass.setEndTime(end);
            groupClass.setCapacity(capacity);
            session.merge(groupClass);
            transaction.commit();
            System.out.println("SUCCESS: Updated class '" + groupClass.getName() + "'.");
        }
    }

    //Log a new issue
    public void logEquipmentIssue(int equipmentId, String issue) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();

            Equipment equipment = session.get(Equipment.class, equipmentId);
            if (equipment == null) {
                System.out.println("FAILURE: Equipment ID " + equipmentId + " does not exist.");
                return;
            }

            MaintenanceLog log = new MaintenanceLog(equipment, issue, LocalDateTime.now(), "Open", null);
            equipment.setStatus("Under Maintenance");

            session.persist(log);
            session.merge(equipment);
            transaction.commit();
            System.out.println("SUCCESS: Logged issue (Log ID " + log.getLogId() + ") for '" + equipment.getName() + "'.");
        }
    }

    // Update status or mark resolved
    public void updateMaintenanceStatus(int logId, String newStatus) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();

            MaintenanceLog log = session.get(MaintenanceLog.class, logId);
            if (log == null) {
                System.out.println("FAILURE: Maintenance Log ID " + logId + " not found.");
                return;
            }

            log.setStatus(newStatus);
            if ("Resolved".equalsIgnoreCase(newStatus)) {
                log.setResolvedAt(LocalDateTime.now());
                log.getEquipment().setStatus("Operational");
            } else {
                log.getEquipment().setStatus("Under Maintenance");
            }

            session.merge(log);
            transaction.commit();
            System.out.println("SUCCESS: Updated Log ID " + logId + " to '" + newStatus + "'.");
        }
    }

    //Generate a new invoice for a member
    public void generateInvoice(int memberId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();

            Member member = session.get(Member.class, memberId);
            if (member == null) {
                System.out.println("FAILURE: Member ID " + memberId + " does not exist.");
                return;
            }

            Invoice invoice = new Invoice(member, LocalDate.now(), BigDecimal.ZERO, "Unpaid");
            session.persist(invoice);
            transaction.commit();
            System.out.println("SUCCESS: Generated Invoice ID " + invoice.getInvoiceId() +
                    " for " + member.getFirstName() + " " + member.getLastName() + ".");
        }
    }

    //Add a line item and recalculate invoice total
    public void addInvoiceLineItem(int invoiceId, String description, BigDecimal amount) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();

            Invoice invoice = session.get(Invoice.class, invoiceId);
            if (invoice == null) {
                System.out.println("FAILURE: Invoice ID " + invoiceId + " not found.");
                return;
            }
            if ("Paid".equalsIgnoreCase(invoice.getStatus())) {
                System.out.println("FAILURE: Cannot add items to an already Paid invoice.");
                return;
            }
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println("FAILURE: Line item amount must be positive.");
                return;
            }

            InvoiceLineItem item = new InvoiceLineItem(invoice, description, amount);
            invoice.setTotal(invoice.getTotal().add(amount));

            session.persist(item);
            session.merge(invoice);
            transaction.commit();
            System.out.println("SUCCESS: Added '" + description + "' ($" + amount + "). New total: $" + invoice.getTotal());
        }
    }

    //Record a payment, prevent overpayment, and update invoice status
    public void recordPayment(int invoiceId, BigDecimal paymentAmount, String method) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();

            Invoice invoice = session.get(Invoice.class, invoiceId);
            if (invoice == null) {
                System.out.println("FAILURE: Invoice ID " + invoiceId + " not found.");
                return;
            }
            if ("Paid".equalsIgnoreCase(invoice.getStatus())) {
                System.out.println("FAILURE: Invoice ID " + invoiceId + " is already Paid.");
                return;
            }
            if (paymentAmount.compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println("FAILURE: Payment amount must be greater than $0.");
                return;
            }

            BigDecimal totalPaid = invoice.getPayments().stream()
                    .map(Payment::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal remainingBalance = invoice.getTotal().subtract(totalPaid);

            if (paymentAmount.compareTo(remainingBalance) > 0) {
                System.out.println("FAILURE: Overpayment rejected. Remaining balance is $" + remainingBalance + ".");
                return;
            }

            Payment payment = new Payment(invoice, paymentAmount, method, LocalDateTime.now());
            session.persist(payment);

            BigDecimal newTotalPaid = totalPaid.add(paymentAmount);
            if (newTotalPaid.compareTo(invoice.getTotal()) == 0) {
                invoice.setStatus("Paid");
            } else {
                invoice.setStatus("Partially Paid");
            }

            session.merge(invoice);
            transaction.commit();
            System.out.println("SUCCESS: Recorded $" + paymentAmount + " via " + method +
                    ". Invoice status is now '" + invoice.getStatus() + "'.");
        }
    }

    // Display all Admin tables
    public void listAllAdminRecords() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            System.out.println("\n  ROOMS   ");
            List<Room> rooms = session.createQuery("FROM Room ORDER BY roomId", Room.class).list();
            rooms.forEach(r -> System.out.printf("ID %d: %s (Cap: %d)%n", r.getRoomId(), r.getName(), r.getCapacity()));

            System.out.println("\n  GROUP CLASSES ");
            List<GroupClass> classes = session.createQuery("FROM GroupClass ORDER BY classId", GroupClass.class).list();
            classes.forEach(c -> System.out.printf("ID %d: %s | Room: %s | Trainer: %s | %s to %s | Cap: %d%n",
                    c.getClassId(), c.getName(), c.getRoom().getName(), c.getTrainer().getFirstName(),
                    c.getStartTime(), c.getEndTime(), c.getCapacity()));

            System.out.println("\n   EQUIPMENT & MAINTENANCE  ");
            List<Equipment> eqs = session.createQuery("FROM Equipment ORDER BY equipmentId", Equipment.class).list();
            eqs.forEach(e -> System.out.printf("Eq ID %d: %s (%s) - Status: %s%n",
                    e.getEquipmentId(), e.getName(), e.getRoom().getName(), e.getStatus()));

            List<MaintenanceLog> logs = session.createQuery("FROM MaintenanceLog ORDER BY logId", MaintenanceLog.class).list();
            logs.forEach(l -> System.out.printf("Log ID %d: Eq #%d (%s) | Issue: %s | Status: %s%n",
                    l.getLogId(), l.getEquipment().getEquipmentId(), l.getEquipment().getName(), l.getIssue(), l.getStatus()));

            System.out.println("\n   INVOICES   ");
            List<Invoice> invoices = session.createQuery("FROM Invoice ORDER BY invoiceId", Invoice.class).list();
            invoices.forEach(i -> System.out.printf("Inv ID %d: Member %s %s | Total: $%s | Status: %s%n",
                    i.getInvoiceId(), i.getMember().getFirstName(), i.getMember().getLastName(), i.getTotal(), i.getStatus()));
        }
    }
}