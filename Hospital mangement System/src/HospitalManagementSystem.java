import java.sql.*;
import java.util.Scanner;

public class HospitalManagementSystem {
        private static final String url = "jdbc:mysql://localhost:3306/hospital";
        private static final String username = "root";
        private static final String password = "abc@Kln123";

        public static void main(String[] args) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException e) {
                e.printStackTrace();
            }

            Scanner scanner = new Scanner(System.in);
            try (Connection connection = DriverManager.getConnection(url, username, password)) {
                Patient patient = new Patient(connection, scanner);
                Doctor doctor = new Doctor(connection, scanner); // Corrected: Doctor also needs a scanner

                while (true) {
                    System.out.println("HOSPITAL MANAGEMENT SYSTEM");
                    System.out.println("1. Add Patient");
                    System.out.println("2. View Patients");
                    System.out.println("3. View Doctors");
                    System.out.println("4. Book Appointment");
                    System.out.println("5. Exit");
                    System.out.print("Enter your choice: ");
                    int choice = 0;
                    if (scanner.hasNextInt()) {
                        choice = scanner.nextInt();
                    } else {
                        System.out.println("Invalid input. Please enter a number.");
                        scanner.next(); // Consume the invalid input
                        continue;
                    }

                    switch (choice) {
                        case 1:
                            patient.addPatient();
                            System.out.println();
                            break;
                        case 2:
                            patient.viewPatients();
                            System.out.println();
                            break;
                        case 3:
                            doctor.viewDoctors();
                            System.out.println();
                            break;
                        case 4:
                            bookAppointment(patient, doctor, connection, scanner);
                            System.out.println();
                            break;
                        case 5:
                            System.out.println("Thank you for using the Hospital Management System.");
                            return; // Use return to exit the main method
                        default:
                            System.out.println("Invalid choice! Please enter a number between 1 and 5.");
                            System.out.println();
                            break;
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        // Corrected and completed the bookAppointment method
        public static void bookAppointment(Patient patient, Doctor doctor, Connection connection, Scanner scanner) {
            System.out.print("Enter Patient ID: ");
            int patientId = scanner.nextInt();
            System.out.print("Enter Doctor ID: ");
            int doctorId = scanner.nextInt();
            System.out.print("Enter appointment date (YYYY-MM-DD): ");
            String appointmentDate = scanner.next();

            if (patient.getPatientById(patientId) && doctor.getDoctorById(doctorId)) {
                if (checkDoctorAvailability(doctorId, appointmentDate, connection)) {
                    String appointmentQuery = "INSERT INTO appointments(patient_id, doctor_id, appointment_date) VALUES(?, ?, ?)";
                    try {
                        PreparedStatement preparedStatement = connection.prepareStatement(appointmentQuery);
                        preparedStatement.setInt(1, patientId);
                        preparedStatement.setInt(2, doctorId);
                        preparedStatement.setString(3, appointmentDate);
                        int rowsAffected = preparedStatement.executeUpdate();

                        if (rowsAffected > 0) {
                            System.out.println("Appointment booked successfully!");
                        } else {
                            System.out.println("Failed to book appointment.");
                        }
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                } else {
                    System.out.println("Doctor is not available on this date.");
                }
            } else {
                System.out.println("Either the patient or doctor ID is invalid.");
            }
        }

        public static boolean checkDoctorAvailability(int doctorId, String appointmentDate, Connection connection) {
            String query = "SELECT COUNT(*) FROM appointments WHERE doctor_id = ? AND appointment_date = ?";
            try {
                PreparedStatement preparedStatement = connection.prepareStatement(query);
                preparedStatement.setInt(1, doctorId);
                preparedStatement.setString(2, appointmentDate);
                ResultSet resultSet = preparedStatement.executeQuery();

                if (resultSet.next()) {
                    int count = resultSet.getInt(1);
                    return count == 0; // Return true if no appointments exist
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return false;
        }
    }

