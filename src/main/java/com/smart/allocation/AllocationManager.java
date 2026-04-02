package com.smart.allocation;

import java.util.*;
import java.util.stream.Collectors;

public class AllocationManager {
    private final List<Student> students = new ArrayList<>();
    private final List<Room> rooms = new ArrayList<>();
    private final Map<String, Student> studentMap = new HashMap<>();
    private final Map<String, Room> roomMap = new HashMap<>();
    private final Map<String, String> allocationMap = new HashMap<>(); // studentId -> roomId

    public void addStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null");
        }
        if (studentMap.containsKey(student.getId())) {
            throw new IllegalArgumentException("Student already exists: " + student.getId());
        }
        students.add(student);
        studentMap.put(student.getId(), student);
    }

    public Student getStudent(String studentId) {
        Student student = studentMap.get(studentId);
        if (student == null) {
            throw new NoSuchElementException("Student not found: " + studentId);
        }
        return student;
    }

    public void updateStudent(Student updated) {
        Student existing = getStudent(updated.getId());
        existing.setName(updated.getName());
        existing.setAge(updated.getAge());
        existing.setPriority(updated.getPriority());
        if (updated instanceof Student) {
            Student existingStudent = (Student) existing;
            existingStudent.setDepartment(((Student) updated).getDepartment());
            existingStudent.setYear(((Student) updated).getYear());
        }
    }

    public void removeStudent(String studentId) {
        Student student = getStudent(studentId);
        students.remove(student);
        studentMap.remove(studentId);
        if (allocationMap.containsKey(studentId)) {
            String roomId = allocationMap.get(studentId);
            Room room = getRoom(roomId);
            room.deallocateStudent(studentId);
            allocationMap.remove(studentId);
        }
    }

    public void addRoom(Room room) {
        if (room == null) {
            throw new IllegalArgumentException("Room cannot be null");
        }
        if (roomMap.containsKey(room.getRoomId())) {
            throw new IllegalArgumentException("Room already exists: " + room.getRoomId());
        }
        rooms.add(room);
        roomMap.put(room.getRoomId(), room);
    }

    public Room getRoom(String roomId) {
        Room room = roomMap.get(roomId);
        if (room == null) {
            throw new NoSuchElementException("Room not found: " + roomId);
        }
        return room;
    }

    public void updateRoom(Room updated) {
        Room existing = getRoom(updated.getRoomId());
        existing.setType(updated.getType());
        existing.setCapacity(updated.getCapacity());
    }

    public void removeRoom(String roomId) {
        Room room = getRoom(roomId);
        for (String studentId : new ArrayList<>(room.getOccupants())) {
            allocationMap.remove(studentId);
        }
        rooms.remove(room);
        roomMap.remove(roomId);
    }

    public void allocateRoom(String studentId, String roomId) {
        Student student = getStudent(studentId);
        Room room = getRoom(roomId);

        if (allocationMap.containsKey(studentId)) {
            throw new IllegalStateException("Student is already allocated: " + studentId);
        }

        if (!room.allocateStudent(studentId)) {
            throw new IllegalStateException("Room is full or conflict for room: " + roomId);
        }
        allocationMap.put(studentId, roomId);
    }

    public void deallocateRoom(String studentId) {
        if (!allocationMap.containsKey(studentId)) {
            throw new NoSuchElementException("No allocation found for student: " + studentId);
        }
        String roomId = allocationMap.get(studentId);
        Room room = getRoom(roomId);
        room.deallocateStudent(studentId);
        allocationMap.remove(studentId);
    }

    public void allocateByPriority() {
        List<Student> unallocated = students.stream()
                .filter(s -> !allocationMap.containsKey(s.getId()))
                .sorted(Comparator.comparingInt(Student::getPriority).reversed())
                .collect(Collectors.toList());

        if (unallocated.isEmpty()) {
            throw new IllegalStateException("No unallocated students available");
        }

        List<Room> availableRooms = rooms.stream()
                .filter(r -> r.getAvailableBeds() > 0)
                .collect(Collectors.toList());

        for (Student student : unallocated) {
            if (availableRooms.isEmpty()) {
                break;
            }
            Room bestRoom = availableRooms.stream()
                    .filter(r -> r.getAvailableBeds() > 0)
                    .findFirst()
                    .orElse(null);
            if (bestRoom == null) {
                continue;
            }
            if (bestRoom.allocateStudent(student.getId())) {
                allocationMap.put(student.getId(), bestRoom.getRoomId());
            }
            availableRooms = rooms.stream().filter(r -> r.getAvailableBeds() > 0).collect(Collectors.toList());
        }
    }

    public List<Student> listStudents() {
        return new ArrayList<>(students);
    }

    public List<Room> listRooms() {
        return new ArrayList<>(rooms);
    }

    public Map<String, String> getAllocations() {
        return new HashMap<>(allocationMap);
    }

    public List<Student> sortStudentsById() {
        return students.stream()
                .sorted(Comparator.comparing(Student::getId))
                .collect(Collectors.toList());
    }

    public List<Student> sortStudentsByPriority() {
        return students.stream()
                .sorted(Comparator.comparingInt(Student::getPriority).reversed())
                .collect(Collectors.toList());
    }

    public List<Room> sortRoomsById() {
        return rooms.stream()
                .sorted(Comparator.comparing(Room::getRoomId))
                .collect(Collectors.toList());
    }

    public List<Room> sortRoomsByAvailability() {
        return rooms.stream()
                .sorted(Comparator.comparingInt(Room::getAvailableBeds).reversed())
                .collect(Collectors.toList());
    }
}
