import java.io.*;
import java.util.*;

// ------------------------------
// Student class
// ------------------------------
class Student implements Serializable {
    private static final long serialVersionUID = 1L;
    private String name;
    private String rollNumber;
    private String grade;
    private int age;

    public Student(String name, String rollNumber, String grade, int age) {
        this.name = name;
        this.rollNumber = rollNumber;
        this.grade = grade;
        this.age = age;
    }

    // Getters and Setters
    public String getName() { return name; }
    public String getRollNumber() { return rollNumber; }
    public String getGrade() { return grade; }
    public int getAge() { return age; }

    public void setName(String name) { this.name = name; }
    public void setGrade(String grade) { this.grade = grade; }
    public void setAge(int age) { this.age = age; }

    @Override
    public String toString() {
        return String.format("Roll No: %s | Name: %s | Grade: %s | Age: %d",
                rollNumber, name, grade, age);
    }
}

// ------------------------------
// Student Management System
// ------------------------------
class StudentManagementSystem {
    private List<Student> students;
    private final String FILE_NAME = "students.dat";

    public StudentManagementSystem() {
        students = new ArrayList<>();
        loadFromFile();
    }

    // Add student
    public void addStudent(Student student) {
        for (Student s : students) {
            if (s.getRollNumber().equalsIgnoreCase(student.getRollNumber())) {
                System.out.println("⚠️ A student with this roll number already exists.");
                return;
            }
        }
        students.add(student);
        saveToFile();
        System.out.println("✅ Student added successfully!");
    }

    // Remove student
    public void removeStudent(String rollNumber) {
        boolean removed = students.removeIf(s -> s.getRollNumber().equalsIgnoreCase(rollNumber));
        if (removed) {
            saveToFile();
            System.out.println("🗑️ Student removed successfully!");
        } else {
            System.out.println("❌ Student not found.");
        }
    }

    // Edit student details
    public void editStudent(String rollNumber, Scanner sc) {
        for (Student s : students) {
            if (s.getRollNumber().equalsIgnoreCase(rollNumber)) {
                System.out.print("Enter new name (leave blank to keep current): ");
                sc.nextLine();
                String newName = sc.nextLine();
                if (!newName.isEmpty()) s.setName(newName);

                System.out.print("Enter new grade (leave blank to keep current): ");
                String newGrade = sc.nextLine();
                if (!newGrade.isEmpty()) s.setGrade(newGrade);

                System.out.print("Enter new age (0 to keep current): ");
                int newAge = sc.nextInt();
                if (newAge > 0) s.setAge(newAge);

                saveToFile();
                System.out.println("✏️ Student details updated successfully!");
                return;
            }
        }
        System.out.println("❌ Student not found.");
    }

    // Search student
    public void searchStudent(String rollNumber) {
        for (Student s : students) {
            if (s.getRollNumber().equalsIgnoreCase(rollNumber)) {
                System.out.println("🔍 Student Found: " + s);
                return;
            }
        }
        System.out.println("❌ Student not found.");
    }

    // Display all students
    public void displayAllStudents() {
        if (students.isEmpty()) {
            System.out.println("📭 No students available.");
        } else {
            System.out.println("\n📋 STUDENT LIST:");
            for (Student s : students) {
                System.out.println(s);
            }
        }
    }

    // Save to file
    private void saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(students);
        } catch (IOException e) {
            System.out.println("⚠️ Error saving to file: " + e.getMessage());
        }
    }

    // Load from file
    @SuppressWarnings("unchecked")
    private void loadFromFile() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            students = (ArrayList<Student>) ois.readObject();
        } catch (FileNotFoundException e) {
            // ignore — no file yet
        } catch (Exception e) {
            System.out.println("⚠️ Error loading data: " + e.getMessage());
        }
    }
}

// ------------------------------
// Main Program (Console UI)
// ------------------------------
public class StudentManagementApp {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        StudentManagementSystem sms = new StudentManagementSystem();
        boolean exit = false;

        System.out.println("🎓 WELCOME TO STUDENT MANAGEMENT SYSTEM 🎓");

        while (!exit) {
            System.out.println("\n=== MENU ===");
            System.out.println("1. Add Student");
            System.out.println("2. Remove Student");
            System.out.println("3. Edit Student");
            System.out.println("4. Search Student");
            System.out.println("5. Display All Students");
            System.out.println("6. Exit");
            System.out.print("Choose an option: ");

            if (!sc.hasNextInt()) {
                System.out.println("⚠️ Invalid input. Please enter a number 1–6.");
                sc.next();
                continue;
            }

            int choice = sc.nextInt();

            switch (choice) {
                case 1:
                    sc.nextLine(); // consume newline
                    System.out.print("Enter name: ");
                    String name = sc.nextLine();
                    System.out.print("Enter roll number: ");
                    String roll = sc.nextLine();
                    System.out.print("Enter grade: ");
                    String grade = sc.nextLine();
                    System.out.print("Enter age: ");
                    int age = sc.nextInt();

                    if (name.isEmpty() || roll.isEmpty() || grade.isEmpty() || age <= 0) {
                        System.out.println("⚠️ Invalid data! All fields are required and age must be positive.");
                    } else {
                        sms.addStudent(new Student(name, roll, grade, age));
                    }
                    break;

                case 2:
                    System.out.print("Enter roll number to remove: ");
                    String removeRoll = sc.next();
                    sms.removeStudent(removeRoll);
                    break;

                case 3:
                    System.out.print("Enter roll number to edit: ");
                    String editRoll = sc.next();
                    sms.editStudent(editRoll, sc);
                    break;

                case 4:
                    System.out.print("Enter roll number to search: ");
                    String searchRoll = sc.next();
                    sms.searchStudent(searchRoll);
                    break;

                case 5:
                    sms.displayAllStudents();
                    break;

                case 6:
                    exit = true;
                    System.out.println("👋 Exiting... Data saved successfully!");
                    break;

                default:
                    System.out.println("⚠️ Invalid choice. Try again!");
            }
        }

        sc.close();
    }
}
