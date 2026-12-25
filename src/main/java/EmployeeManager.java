import java.sql.*;
import java.util.Scanner;

public class EmployeeManager {
    public static void main(String[] args) throws SQLException {
        Scanner sc = new Scanner(System.in);

        try (Connection con = DriverManager.getConnection(
                "jdbc:sqlite:employees.db")) {

            Statement st = con.createStatement();
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS employees (
                    id INTEGER PRIMARY KEY,
                    name TEXT NOT NULL,
                    department TEXT NOT NULL
                )
                """);

            while (true) {
                System.out.println("\n1. Add Employee");
                System.out.println("2. View Employees");
                System.out.println("3. Update Department");
                System.out.println("4. Delete Employee");
                System.out.println("5. Exit");
                System.out.print("Enter choice: ");

                int choice = Integer.parseInt(sc.nextLine());

                if (choice == 5) break;

                switch (choice) {
                    case 1:
                        System.out.print("Name: ");
                        String name = sc.nextLine();
                        System.out.print("Department: ");
                        String dept = sc.nextLine();

                        try (PreparedStatement ps = con.prepareStatement(
                                "INSERT INTO employees(name, department) VALUES (?, ?)")) {
                            ps.setString(1, name);
                            ps.setString(2, dept);
                            ps.executeUpdate();
                        }
                        System.out.println("Employee added.");
                        break;

                    case 2:
                        try (ResultSet rs = st.executeQuery("SELECT * FROM employees")) {
                            while (rs.next()) {
                                System.out.println(
                                    rs.getInt("id") + " | " +
                                    rs.getString("name") + " | " +
                                    rs.getString("department"));
                            }
                        }
                        break;

                    case 3:
                        System.out.print("Employee ID: ");
                        int id = Integer.parseInt(sc.nextLine());
                        System.out.print("New department: ");
                        String department = sc.nextLine();

                        try (PreparedStatement ps = con.prepareStatement(
                                "UPDATE employees SET department=? WHERE id=?")) {
                            ps.setString(1, department);
                            ps.setInt(2, id);
                            System.out.println(ps.executeUpdate() + " record updated.");
                        }
                        break;

                    case 4:
                        System.out.print("Employee ID: ");
                        int deleteId = Integer.parseInt(sc.nextLine());

                        try (PreparedStatement ps = con.prepareStatement(
                                "DELETE FROM employees WHERE id=?")) {
                            ps.setInt(1, deleteId);
                            System.out.println(ps.executeUpdate() + " record deleted.");
                        }
                        break;

                    default:
                        System.out.println("Invalid choice.");
                }
            }
        }
    }
}
