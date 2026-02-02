import java.io.*;
import java.util.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;

/* ---------------- COLORS ---------------- */
class ConsoleColors {
    public static final String RESET = "\033[0m";
    public static final String GREEN = "\033[0;32m";
    public static final String RED = "\033[0;31m";
    public static final String YELLOW = "\033[0;33m";
    public static final String CYAN = "\033[0;36m";
    public static final String BLUE = "\033[0;34m";
    public static final String PURPLE = "\033[0;35m";
}

/* ---------------- ROOM CLASS ---------------- */
class Room implements Serializable {
    int roomNumber;
    boolean isBooked;
    String studentName;
    String studentId;
    String studentPhone;

    Room(int roomNumber) {
        this.roomNumber = roomNumber;
        this.isBooked = false;
    }
}

/* ---------------- BOOKING REQUEST CLASS ---------------- */
class BookingRequest implements Serializable {
    String studentUsername;
    String studentName;
    String studentId;
    String phone;
    int requestedRoom;

    BookingRequest(String studentUsername, String studentName, String studentId, String phone, int requestedRoom) {
        this.studentUsername = studentUsername;
        this.studentName = studentName;
        this.studentId = studentId;
        this.phone = phone;
        this.requestedRoom = requestedRoom;
    }
}

/* ---------------- USER CLASS ---------------- */
class User implements Serializable {
    String username;
    String passwordHash;
    String role;

    User(String username, String password, String role) {
        this.username = username;
        this.passwordHash = hashPassword(password);
        this.role = role;
    }

    static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            return password;
        }
    }

    boolean checkPassword(String password) {
        return this.passwordHash.equals(hashPassword(password));
    }

    void setPassword(String newPassword) {
        this.passwordHash = hashPassword(newPassword);
    }
}

/* ---------------- MAIN SYSTEM ---------------- */
public class HostelManagementSystem {
    static Scanner sc = new Scanner(System.in);
    static ArrayList<Room> rooms = new ArrayList<>();
    static ArrayList<User> users = new ArrayList<>();
    static ArrayList<BookingRequest> requests = new ArrayList<>();
    static final String ROOM_FILE = "roomsData.txt";
    static final String USER_FILE = "usersData.txt";
    static final String REQUEST_FILE = "bookingRequests.txt";
    static User currentUser = null;
    static Random rnd = new Random();

    public static void main(String[] args) {
        clearScreen();
        digitalBootAnimation();
        printTitle();
        loadData();
        loginMenu();
    }

    /* ---------------- ANIMATED STARTUP ---------------- */
    static void digitalBootAnimation() {
        System.out.println(ConsoleColors.CYAN + "\nInitializing Hostel Management System...");
        String loadingBar = "";
        for (int i = 0; i <= 20; i++) {
            loadingBar += "█";
            System.out.print("\r" + ConsoleColors.GREEN + "[" + loadingBar
                    + " ".repeat(20 - i) + "] " + (i * 5) + "%" + ConsoleColors.RESET);
            try { Thread.sleep(120); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }
        System.out.println("\n" + ConsoleColors.YELLOW + "System Ready! Launching Interface..." + ConsoleColors.RESET);
        try { Thread.sleep(800); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        clearScreen();
    }

    /* ---------------- BANNER ---------------- */
    static void printTitle() {
        System.out.println(ConsoleColors.BLUE + """
   ╔════════════════════════════════════════════════╗
   ║                                                ║
   ║     🏫  HOSTEL MANAGEMENT SYSTEM v4.0          ║
   ║                                                ║
   ║        Developed by: Yuvaraj M 💻              ║
   ║                                                ║
   ╚════════════════════════════════════════════════╝
        """ + ConsoleColors.RESET);
    }

    /* ---------------- LOGIN MENU ---------------- */
    static void loginMenu() {
        int choice;
        do {
            printBox("🏠 HOSTEL LOGIN MENU");
            System.out.println(ConsoleColors.CYAN + "1. Login");
            System.out.println("2. Register (Student)");
            System.out.println("3. Exit" + ConsoleColors.RESET);
            System.out.print(ConsoleColors.YELLOW + "\nEnter choice: " + ConsoleColors.RESET);
            choice = safeIntInput();
            sc.nextLine();

            switch (choice) {
                case 1 -> login();
                case 2 -> registerStudent();
                case 3 -> exitProgram();
                default -> printError("Invalid choice! Please try again.");
            }
        } while (true);
    }

    static void login() {
        clearScreen();
        printBox("🔐 LOGIN");
        System.out.print("Username: ");
        String username = sc.nextLine().trim();
        System.out.print("Password: ");
        String password = sc.nextLine();

        for (User u : users) {
            if (u.username.equals(username) && u.checkPassword(password)) {
                currentUser = u;
                printSuccess("Login successful! Welcome " + u.username + " (" + u.role + ")");
                pause();
                clearScreen();
                if (u.role.equals("admin")) adminMenu();
                else studentMenu();
                return;
            }
        }
        printError("Invalid username or password!");
    }

    static void registerStudent() {
        clearScreen();
        printBox("🧍 REGISTER NEW STUDENT");
        System.out.print("Enter username: ");
        String username = sc.nextLine().trim();
        System.out.print("Enter password: ");
        String password = sc.nextLine();

        for (User u : users) {
            if (u.username.equals(username)) {
                printError("Username already exists!");
                return;
            }
        }

        users.add(new User(username, password, "student"));
        saveData();
        printSuccess("Student registered successfully!");
    }

    /* ---------------- ADMIN MENU ---------------- */
    static void adminMenu() {
        int choice;
        do {
            showClockHeader("⚙️ ADMIN DASHBOARD");
            System.out.println(ConsoleColors.CYAN + "1. Show All Rooms");
            System.out.println("2. Book Room (Direct)");
            System.out.println("3. Vacate Room");
            System.out.println("4. Search Student");
            System.out.println("5. Display Room Details");
            System.out.println("6. Reset Student Password");
            System.out.println("7. View Booking Requests");
            System.out.println("8. Logout" + ConsoleColors.RESET);
            System.out.print(ConsoleColors.YELLOW + "\nEnter your choice: " + ConsoleColors.RESET);
            choice = safeIntInput();

            switch (choice) {
                case 1 -> showAllRooms();
                case 2 -> bookRoom();
                case 3 -> vacateRoom();
                case 4 -> searchStudent();
                case 5 -> displayRoomDetails();
                case 6 -> resetStudentPasswordByAdmin();
                case 7 -> viewBookingRequests();
                case 8 -> { logout(); return; }
                default -> printError("Invalid choice!");
            }
        } while (true);
    }

    /* ---------------- STUDENT MENU ---------------- */
    static void studentMenu() {
        int choice;
        do {
            showClockHeader("🎓 STUDENT DASHBOARD");
            System.out.println(ConsoleColors.CYAN + "1. Show All Rooms");
            System.out.println("2. Search Student");
            System.out.println("3. Display Room Details");
            System.out.println("4. Change My Password");
            System.out.println("5. Request Room Booking");
            System.out.println("6. Logout" + ConsoleColors.RESET);
            System.out.print(ConsoleColors.YELLOW + "\nEnter your choice: " + ConsoleColors.RESET);
            choice = safeIntInput();

            switch (choice) {
                case 1 -> showAllRooms();
                case 2 -> searchStudent();
                case 3 -> displayRoomDetails();
                case 4 -> changeOwnPassword();
                case 5 -> requestRoomBooking();
                case 6 -> { logout(); return; }
                default -> printError("Invalid choice!");
            }
        } while (true);
    }

    /* ---------------- ROOM OPERATIONS ---------------- */
    static void showAllRooms() {
        clearScreen();
        printBox("🏘 ROOM STATUS");
        for (Room r : rooms) {
            String status = r.isBooked ? ConsoleColors.RED + "Booked by " + r.studentName : ConsoleColors.GREEN + "Available";
            System.out.println(ConsoleColors.CYAN + "Room " + r.roomNumber + ": " + status + ConsoleColors.RESET);
        }
        pause();
    }

    static void bookRoom() {
        System.out.print("Enter room number to book: ");
        int num = safeIntInput();
        sc.nextLine();

        for (Room r : rooms) {
            if (r.roomNumber == num) {
                if (!r.isBooked) {
                    System.out.print("Student Name: ");
                    r.studentName = sc.nextLine();
                    System.out.print("Student ID: ");
                    r.studentId = sc.nextLine();
                    System.out.print("Phone: ");
                    r.studentPhone = sc.nextLine();
                    r.isBooked = true;
                    printSuccess("Room booked successfully!");
                    saveData();
                } else printError("Room already booked!");
                return;
            }
        }
        printError("Invalid room number!");
    }

    static void requestRoomBooking() {
        sc.nextLine();
        System.out.print("Enter desired room number: ");
        int num = safeIntInput();
        sc.nextLine();

        for (Room r : rooms) {
            if (r.roomNumber == num) {
                if (r.isBooked) { printError("Room already booked!"); return; }
                for (BookingRequest req : requests)
                    if (req.studentUsername.equals(currentUser.username)) {
                        printError("You already have a pending request!"); return;
                    }

                System.out.print("Enter your full name: ");
                String name = sc.nextLine();
                System.out.print("Enter your student ID: ");
                String id = sc.nextLine();
                System.out.print("Enter your phone number: ");
                String phone = sc.nextLine();

                requests.add(new BookingRequest(currentUser.username, name, id, phone, num));
                saveData();
                printSuccess("Room booking request submitted successfully!");
                pause();
                return;
            }
        }
        printError("Invalid room number!");
    }

    static void viewBookingRequests() {
        clearScreen();
        printBox("📥 PENDING ROOM REQUESTS");

        if (requests.isEmpty()) {
            printError("No pending requests!");
            pause();
            return;
        }

        for (int i = 0; i < requests.size(); i++) {
            BookingRequest req = requests.get(i);
            System.out.println(ConsoleColors.CYAN + (i + 1) + ". " + req.studentName + " (" + req.studentId + ")");
            System.out.println("   Requested Room: " + req.requestedRoom);
            System.out.println("   Phone: " + req.phone + ConsoleColors.RESET);
        }

        System.out.print("\nEnter request number to approve/reject (0 to exit): ");
        int choice = safeIntInput();
        if (choice <= 0 || choice > requests.size()) return;

        BookingRequest req = requests.get(choice - 1);
        System.out.println(ConsoleColors.YELLOW + "1. Approve   2. Reject" + ConsoleColors.RESET);
        System.out.print("Enter choice: ");
        int action = safeIntInput();

        if (action == 1) {
            for (Room r : rooms) {
                if (r.roomNumber == req.requestedRoom && !r.isBooked) {
                    r.isBooked = true;
                    r.studentName = req.studentName;
                    r.studentId = req.studentId;
                    r.studentPhone = req.phone;
                    requests.remove(req);
                    saveData();
                    printSuccess("Request approved and room booked!");
                    pause();
                    return;
                }
            }
            printError("Room no longer available!");
        } else if (action == 2) {
            requests.remove(req);
            saveData();
            printSuccess("Request rejected.");
        } else {
            printError("Invalid choice!");
        }
        pause();
    }

    static void vacateRoom() {
        System.out.print("Enter room number to vacate: ");
        int num = safeIntInput();

        for (Room r : rooms) {
            if (r.roomNumber == num) {
                if (r.isBooked) {
                    r.isBooked = false;
                    r.studentName = r.studentId = r.studentPhone = "";
                    printSuccess("Room vacated successfully!");
                    saveData();
                } else printError("Room already empty!");
                return;
            }
        }
        printError("Invalid room number!");
    }

    static void searchStudent() {
        sc.nextLine();
        System.out.print("Enter student name: ");
        String name = sc.nextLine();

        for (Room r : rooms) {
            if (r.isBooked && r.studentName.equalsIgnoreCase(name)) {
                printSuccess("Student found in Room " + r.roomNumber);
                System.out.println("Student ID: " + r.studentId);
                System.out.println("Phone: " + r.studentPhone);
                pause();
                return;
            }
        }
        printError("Student not found!");
    }

    static void displayRoomDetails() {
        System.out.print("Enter room number: ");
        int num = safeIntInput();

        for (Room r : rooms) {
            if (r.roomNumber == num) {
                clearScreen();
                printBox("🏠 ROOM DETAILS");
                System.out.println("Room Number: " + r.roomNumber);
                System.out.println("Status: " + (r.isBooked ? "Booked" : "Available"));
                if (r.isBooked) {
                    System.out.println("Student Name: " + r.studentName);
                    System.out.println("Student ID: " + r.studentId);
                    System.out.println("Phone: " + r.studentPhone);
                }
                pause();
                return;
            }
        }
        printError("Room not found!");
    }

    static void resetStudentPasswordByAdmin() {
        sc.nextLine();
        System.out.print("Enter the student's username: ");
        String username = sc.nextLine().trim();
        for (User u : users) {
            if (u.username.equals(username)) {
                System.out.print("Enter new password: ");
                String np = sc.nextLine();
                u.setPassword(np);
                saveData();
                printSuccess("Password reset successfully for " + username);
                return;
            }
        }
        printError("User not found!");
    }

    static void changeOwnPassword() {
        sc.nextLine();
        System.out.print("Enter current password: ");
        String current = sc.nextLine();
        if (!currentUser.checkPassword(current)) {
            printError("Incorrect current password!");
            return;
        }
        System.out.print("Enter new password: ");
        String np = sc.nextLine();
        currentUser.setPassword(np);
        saveData();
        printSuccess("Password changed successfully!");
    }

    /* ---------------- HELPERS ---------------- */
    static void showClockHeader(String title) {
        clearScreen();
        String time = new SimpleDateFormat("EEE, dd MMM yyyy | hh:mm:ss a").format(new Date());
        System.out.println(ConsoleColors.PURPLE + "╔════════════════════════════════════════╗");
        System.out.println("║  " + title);
        System.out.println("║  🕒 " + ConsoleColors.YELLOW + time + ConsoleColors.PURPLE);
        System.out.println("╚════════════════════════════════════════╝" + ConsoleColors.RESET);
    }

    static void printBox(String title) {
        System.out.println(ConsoleColors.PURPLE + "\n╔════════════════════════════════════════╗");
        System.out.println("║  " + title);
        System.out.println("╚════════════════════════════════════════╝" + ConsoleColors.RESET);
    }

    static void printSuccess(String msg) {
        System.out.println(ConsoleColors.GREEN + "✅ " + msg + ConsoleColors.RESET);
    }

    static void printError(String msg) {
        System.out.println(ConsoleColors.RED + "❌ " + msg + ConsoleColors.RESET);
    }

    static void pause() {
        System.out.print(ConsoleColors.YELLOW + "\nPress Enter to continue..." + ConsoleColors.RESET);
        sc.nextLine();
    }

    static void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    static void logout() {
        currentUser = null;
        printSuccess("Logged out successfully!");
        pause();
        clearScreen();
        loginMenu();
    }

    static void exitProgram() {
        clearScreen();
        printBox("🚪 Exiting System...");
        for (int i = 0; i <= 5; i++) {
            System.out.print(ConsoleColors.YELLOW + "⏳ Closing in " + (5 - i) + "s...\r" + ConsoleColors.RESET);
            try { Thread.sleep(800); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }
        clearScreen();
        System.out.println(ConsoleColors.GREEN + """
        ╔══════════════════════════════════════════╗
        ║   🎉 THANK YOU FOR USING THE SYSTEM! 🎉   ║
        ║        - Developed by Yuvaraj M -        ║
        ╚══════════════════════════════════════════╝
        """ + ConsoleColors.RESET);
        System.exit(0);
    }

    static int safeIntInput() {
        try { return Integer.parseInt(sc.nextLine().trim()); }
        catch (Exception e) { return -1; }
    }

    /* ---------------- FILE HANDLING ---------------- */
    static void loadData() {
        try {
            File rf = new File(ROOM_FILE);
            if (rf.exists()) {
                ObjectInputStream ois = new ObjectInputStream(new FileInputStream(rf));
                rooms = (ArrayList<Room>) ois.readObject();
                ois.close();
            } else { for (int i = 1; i <= 10; i++) rooms.add(new Room(i)); }

            File uf = new File(USER_FILE);
            if (uf.exists()) {
                ObjectInputStream ois2 = new ObjectInputStream(new FileInputStream(uf));
                users = (ArrayList<User>) ois
