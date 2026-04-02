package com.smart.allocation;

public class Student extends Person {
    private String department;
    private int year;

    public Student(String id, String name, int age, int priority, String department, int year) {
        super(id, name, age, priority);
        if (department == null || department.isEmpty() || year <= 0) {
            throw new IllegalArgumentException("Invalid student data");
        }
        this.department = department;
        this.year = year;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        if (department == null || department.isEmpty()) {
            throw new IllegalArgumentException("Invalid department");
        }
        this.department = department;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        if (year <= 0) {
            throw new IllegalArgumentException("Invalid year");
        }
        this.year = year;
    }

    @Override
    public String toString() {
        return "Student{" +
                "id='" + getId() + '\'' +
                ", name='" + getName() + '\'' +
                ", age=" + getAge() +
                ", priority=" + getPriority() +
                ", department='" + department + '\'' +
                ", year=" + year +
                '}';
    }
}
