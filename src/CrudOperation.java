import java.sql.*;
import java.util.Iterator;
import java.util.Scanner;

public class CrudOperation {

    private static final String URL = "jdbc:postgresql://localhost:5432/test_db";
    private static final String USERNAME = "postgres";
    private static final String PASSWORD = "240904";

    private static final Scanner scanner = new Scanner(System.in);

    public void createUser() throws SQLException {
        Connection conn = DriverManager.getConnection(URL,USERNAME, PASSWORD);

        System.out.println("======== Add User ==========");
        System.out.print("Enter user id: ");
        int id = Integer.parseInt(scanner.nextLine());
        System.out.print("Enter user name: ");
        String name = scanner.nextLine();
        System.out.print("Enter user age: ");
        int age = Integer.parseInt(scanner.nextLine());

        Users user = new Users(id,name,age);

        String sql = """
                insert into users values (?, ?, ?)
                """;
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1,user.getId());
        ps.setString(2,user.getName());
        ps.setInt(3,user.getAge());

        int rowsAffected = ps.executeUpdate();
        if(rowsAffected > 0){
            System.out.println("Insert Successfully");
        }else {
            System.out.println("Failed to insert");
        }
        conn.close();
        ps.close();
    }

    public void readUserById() throws SQLException{
        Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);

        System.out.println("======== Read User by ID ==========");
        System.out.print("Enter userId to find: ");
        int id = Integer.parseInt(scanner.nextLine());

        if(!existById(id)){
            System.out.println("User doesn't exist.");
        }

        String sql = """
                select * from users where id = ?
                """;
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1,id);
        ResultSet rs = ps.executeQuery();
        while (rs.next()){
            Users user = new Users(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getInt("age")
            );
            System.out.println(user);
        }

    }

    public static boolean existById(int id) throws SQLException{
        Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);

        String sql = """
                select * from users where id = ?
                """;
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1,id);
        ResultSet rs = ps.executeQuery();
        return rs.next();
    }

    public void updateUserById() throws SQLException{
        Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);

        System.out.println("======== Update By ID ==========");
        System.out.print("Enter userId to Update: ");
        int id = Integer.parseInt(scanner.nextLine());
        if(!existById(id)){
            System.out.println("User not found!");
            return;
        }
        System.out.print("Enter name to update: ");
        String newName = scanner.nextLine();
        System.out.print("Enter age to update: ");
        int newAge = Integer.parseInt(scanner.nextLine());

        String sql = """
                update users
                set name = ?, age = ?
                where id = ?
                """;
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1,newName);
        ps.setInt(2,newAge);
        ps.setInt(3,id);

        int rowsAffected = ps.executeUpdate();
        if(rowsAffected > 0){
            System.out.println("Insert Successfully");
        }else {
            System.out.println("Failed to insert");
        }
        conn.close();
        ps.close();
    }

    public void deleteUserByID() throws SQLException{
        Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);

        System.out.println("======== Delete By ID ==========");
        System.out.print("Enter userID to Delete: ");
        int id = Integer.parseInt(scanner.nextLine());

        String sql = """
                delete from users where id = ?
                """;
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1,id);
        int rowsAffected = ps.executeUpdate();
        if(rowsAffected > 0){
            System.out.println("Delete Successfully");
        }else {
            System.out.println("User not found!");
        }
        conn.close();
        ps.close();
    }

    public void readAllUser() throws SQLException{
        Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);

        System.out.println("======== Get all User ==========");
        String sql = """
                select id, name, age from users
                """;
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();
        try{
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                int age = rs.getInt("age");

                System.out.printf("ID: %d, Name: %s, Age: %s%n", id, name, age);
            }
        }finally {
            rs.close();
            ps.close();
            conn.close();
        }
    }

    public static void main(String[] args) {
        CrudOperation operation = new CrudOperation();
//        try{
////            operation.createUser();
//            operation.readUserById();
//        } catch (SQLException e) {
//            System.out.println("Error: " + e.getMessage() );
//        }

        while (true){
            System.out.println("======== Crud Operation ==========");
            System.out.print(
                    """
                    1. Add User
                    2. Read by ID
                    3. Update by ID
                    4. Delete by ID
                    5. Read all
                    0. Exit Program...
                    """
            );
            System.out.print("Enter Option: ");
            int op = Integer.parseInt(scanner.nextLine());

            if(op == 0) break;

            try{
                switch (op){
                    case 1 -> operation.createUser();
                    case 2 -> operation.readUserById();
                    case 3 -> operation.updateUserById();
                    case 4 -> operation.deleteUserByID();
                    case 5 -> operation.readAllUser();
                }
            } catch (SQLException e) {
                {
                    System.out.println(e.getMessage());
                }
            }
        }
    }

}
