package com.smart.allocation;

public class Person {
    private String id;
    private String name;
    private int age;
    private int priority; // higher means greater priority

    public Person(String id, String name, int age, int priority) {
        if (id == null || id.isEmpty() || name == null || name.isEmpty() || age <= 0 || priority < 0) {
            throw new IllegalArgumentException("Invalid person data");
        }
        this.id = id;
        this.name = name;
        this.age = age;
        this.priority = priority;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        if (id == null || id.isEmpty()) {
            throw new IllegalArgumentException("Invalid id");
        }
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Invalid name");
        }
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        if (age <= 0) {
            throw new IllegalArgumentException("Invalid age");
        }
        this.age = age;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        if (priority < 0) {
            throw new IllegalArgumentException("Invalid priority");
        }
        this.priority = priority;
    }

    @Override
    public String toString() {
        return "Person{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", age=" + age +
                ", priority=" + priority +
                '}';
    }
}
