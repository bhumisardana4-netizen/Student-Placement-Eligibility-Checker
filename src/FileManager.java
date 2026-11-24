import java.io.*;
import java.util.ArrayList;

public class FileManager {

    static String studentFile = "students.txt";
    static String companyFile = "companies.txt";

    // Save students
    public static void saveStudents(ArrayList<Student> students) {

        try (FileWriter writer = new FileWriter(studentFile)) {

            for (Student s : students) {

                writer.write(
                        s.getName() + "|" +
                        s.getCgpa() + "|" +
                        s.getBacklogs() + "|" +
                        s.getMarks10th() + "|" +
                        s.getMarks12th() + "|" +
                        s.getAttendance() + "|" +
                        s.getSkill() + "\n"
                );
            }

        } catch (IOException e) {

            System.out.println("Error saving students.");
        }
    }

    // Load students
    public static void loadStudents(ArrayList<Student> students) {

        File file = new File(studentFile);

        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(
                new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split("\\|");

                Student student = new Student(
                        data[0],
                        Double.parseDouble(data[1]),
                        Integer.parseInt(data[2]),
                        Double.parseDouble(data[3]),
                        Double.parseDouble(data[4]),
                        Double.parseDouble(data[5]),
                        data[6]
                );

                students.add(student);
            }

        } catch (Exception e) {

            System.out.println("Error loading students.");
        }
    }


    // Save companies
    public static void saveCompanies(ArrayList<Company> companies) {

        try (FileWriter writer = new FileWriter(companyFile)) {

            for (Company c : companies) {

                writer.write(
                        c.getCompanyName() + "|" +
                        c.getMinCgpa() + "|" +
                        c.getMin10th() + "|" +
                        c.getMin12th() + "|" +
                        c.getMinAttendance() + "|" +
                        c.getMaxBacklogs() + "|" +
                        c.getRequiredSkill() + "\n"
                );
            }

        } catch (IOException e) {

            System.out.println("Error saving companies.");
        }
    }


    // Load companies
    public static void loadCompanies(ArrayList<Company> companies) {

        File file = new File(companyFile);

        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(
                new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split("\\|");

                Company company = new Company(
                        data[0],
                        Double.parseDouble(data[1]),
                        Double.parseDouble(data[2]),
                        Double.parseDouble(data[3]),
                        Double.parseDouble(data[4]),
                        Integer.parseInt(data[5]),
                        data[6]
                );

                companies.add(company);
            }

        } catch (Exception e) {

            System.out.println("Error loading companies.");
        }
    }
}