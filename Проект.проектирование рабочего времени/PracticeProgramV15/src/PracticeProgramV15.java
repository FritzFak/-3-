import java.util.Arrays;

public class PracticeProgramV15 {

    public static void main(String[] args) {
        System.out.println("ЗАДАНИЕ №15");
        Student[] students = {
                new Student("Иванов", new int[]{4, 5, 3}),
                new Student("Петров", new int[]{5, 5, 5}),
                new Student("Сидоров", new int[]{3, 4, 4}),
                new Student("Козлова", new int[]{4, 4, 5}),
                new Student("Никитин", new int[]{3, 3, 4})
        };
        calculateAverageGrades(students);
        System.out.println("\nДо сортировки");
        printStudents(students);
        sortStudentsByAverage(students);
        System.out.println("\nПосле сортировки");
        printStudents(students);
    }
    public static void calculateAverageGrades(Student[] students) {
        for (Student student : students) {
            int sum = 0;
            for (int grade : student.grades) {
                sum += grade;
            }
            student.averageGrade = (double) sum / student.grades.length;
        }
    }
    public static void sortStudentsByAverage(Student[] students) {
        for (int i = 0; i < students.length - 1; i++) {
            for (int j = 0; j < students.length - i - 1; j++) {
                if (students[j].averageGrade > students[j + 1].averageGrade) {
                    Student temp = students[j];
                    students[j] = students[j + 1];
                    students[j + 1] = temp;
                }
            }
        }
    }
    public static void printStudents(Student[] students) {
        System.out.println("Фамилия\t\tОценки\t\tСредний балл");
        for (Student student : students) {
            System.out.printf("%s\t\t%s\t\t%.2f%n",
                    student.name,
                    Arrays.toString(student.grades),
                    student.averageGrade);
        }
    }
}
class Student {
    String name;
    int[] grades;
    double averageGrade;
    public Student(String name, int[] grades) {
        this.name = name;
        this.grades = grades;
    }
}