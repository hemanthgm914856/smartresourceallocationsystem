package com.smart.allocation;

import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        AllocationManager manager = new AllocationManager();
        Scanner scanner = new Scanner(System.in);

        while (true) {
            printMenu();
            System.out.print("Enter choice: ");
            String selection = scanner.nextLine().trim();

            try {
                switch (selection) {
                    case "1" -> addStudent(scanner, manager);
                    case "2" -> updateStudent(scanner, manager);
                    case "3" -> removeStudent(scanner, manager);
                    case "4" -> addRoom(scanner, manager);
                    case "5" -> updateRoom(scanner, manager);
                    case "6" -> removeRoom(scanner, manager);
                    case "7" -> allocateRoom(scanner, manager);
                    case "8" -> manager.allocateByPriority();
                    case "9" -> deallocateRoom(scanner, manager);
                    case "10" -> printAll(manager);
                    case "11" -> sortAndPrint(manager);
                    case "0" -> {
                        System.out.println("Exiting. Goodbye.");
                        return;
                    }
                    default -> System.out.println("Invalid choice. Please enter a valid number.");
                }
            } catch (IllegalArgumentException | NoSuchElementException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
            }

            System.out.println();
        }
    }

    private static void printMenu() {
        System.out.println("--- Smart Resource Allocation System ---");
        System.out.println("1. Add Student");
        System.out.println("2. Update Student");
        System.out.println("3. Delete Student");
        System.out.println("4. Add Room");
        System.out.println("5. Update Room");
        System.out.println("6. Delete Room");
        System.out.println("7. Allocate Room to Student");
        System.out.println("8. Priority-based Allocation (auto)");
        System.out.println("9. Deallocate Room from Student");
        System.out.println("10. View all data");
        System.out.println("11. Sort and display by ID/priority/availability");
        System.out.println("0. Exit");
    }

    private static void addStudent(Scanner scanner, AllocationManager manager) {
        System.out.print("Student ID: ");
        String id = scanner.nextLine().trim();
        System.out.print("Name: ");
        String name = scanner.nextLine().trim();
        int age = readInt(scanner, "Age: ");
        int priority = readInt(scanner, "Priority (higher is better): ");
        System.out.print("Department: ");
        String department = scanner.nextLine().trim();
        int year = readInt(scanner, "Year: ");

        Student student = new Student(id, name, age, priority, department, year);
        manager.addStudent(student);
        System.out.println("Student added.");
    }

    private static void updateStudent(Scanner scanner, AllocationManager manager) {
        System.out.print("Student ID to update: ");
        String id = scanner.nextLine().trim();
        Student existing = manager.getStudent(id);

        System.out.print("New name (" + existing.getName() + "): ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty())
            name = existing.getName();

        int age = readInt(scanner, "New age (" + existing.getAge() + "): ", existing.getAge());
        int priority = readInt(scanner, "New priority (" + existing.getPriority() + "): ", existing.getPriority());

        System.out.print("New department (" + existing.getDepartment() + "): ");
        String department = scanner.nextLine().trim();
        if (department.isEmpty())
            department = existing.getDepartment();

        int year = readInt(scanner, "New year (" + existing.getYear() + "): ", existing.getYear());

        Student updated = new Student(id, name, age, priority, department, year);
        manager.updateStudent(updated);
        System.out.println("Student updated.");
    }

    private static void removeStudent(Scanner scanner, AllocationManager manager) {
        System.out.print("Student ID to delete: ");
        String id = scanner.nextLine().trim();
        manager.removeStudent(id);
        System.out.println("Student removed.");
    }

    private static void addRoom(Scanner scanner, AllocationManager manager) {
        System.out.print("Room ID: ");
        String roomId = scanner.nextLine().trim();
        int capacity = readInt(scanner, "Capacity: ");
        System.out.print("Type: ");
        String type = scanner.nextLine().trim();

        manager.addRoom(new Room(roomId, capacity, type));
        System.out.println("Room added.");
    }

    private static void updateRoom(Scanner scanner, AllocationManager manager) {
        System.out.print("Room ID to update: ");
        String roomId = scanner.nextLine().trim();
        Room existing = manager.getRoom(roomId);

        int capacity = readInt(scanner, "New capacity (" + existing.getCapacity() + "): ", existing.getCapacity());
        System.out.print("New type (" + existing.getType() + "): ");
        String type = scanner.nextLine().trim();
        if (type.isEmpty())
            type = existing.getType();

        Room updated = new Room(roomId, capacity, type);
        for (String occupant : existing.getOccupants()) {
            if (!updated.allocateStudent(occupant)) {
                throw new IllegalStateException("Failed to preserve occupants when updating room");
            }
        }
        manager.updateRoom(updated);
        System.out.println("Room updated.");
    }

    private static void removeRoom(Scanner scanner, AllocationManager manager) {
        System.out.print("Room ID to delete: ");
        String roomId = scanner.nextLine().trim();
        manager.removeRoom(roomId);
        System.out.println("Room removed.");
    }

    private static void allocateRoom(Scanner scanner, AllocationManager manager) {
        System.out.print("Student ID: ");
        String studentId = scanner.nextLine().trim();
        System.out.print("Room ID: ");
        String roomId = scanner.nextLine().trim();
        manager.allocateRoom(studentId, roomId);
        System.out.println("Room allocated.");
    }

    private static void deallocateRoom(Scanner scanner, AllocationManager manager) {
        System.out.print("Student ID to deallocate: ");
        String studentId = scanner.nextLine().trim();
        manager.deallocateRoom(studentId);
        System.out.println("Room deallocated.");
    }

    private static void printAll(AllocationManager manager) {
        System.out.println("Students:");
        manager.listStudents().forEach(System.out::println);

        System.out.println("Rooms:");
        manager.listRooms().forEach(System.out::println);

        System.out.println("Allocations:");
        manager.getAllocations().entrySet()
                .forEach(entry -> System.out.println("Student " + entry.getKey() + " -> Room " + entry.getValue()));
    }

    private static void sortAndPrint(AllocationManager manager) {
        System.out.println("Students sorted by ID:");
        manager.sortStudentsById().forEach(System.out::println);

        System.out.println("Students sorted by priority:");
        manager.sortStudentsByPriority().forEach(System.out::println);

        System.out.println("Rooms sorted by ID:");
        manager.sortRoomsById().forEach(System.out::println);

        System.out.println("Rooms sorted by availability:");
        manager.sortRoomsByAvailability().forEach(System.out::println);
    }

    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number, try again.");
            }
        }
    }

    private static int readInt(Scanner scanner, String prompt, int defaultValue) {
        System.out.print(prompt);
        String line = scanner.nextLine().trim();
        if (line.isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            System.out.println("Invalid number, using default " + defaultValue);
            return defaultValue;
        }
    }
}
