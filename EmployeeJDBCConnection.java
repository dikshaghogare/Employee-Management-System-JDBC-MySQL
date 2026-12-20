package com.practice.jdbc.task_1;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import java.util.Scanner;

public class EmployeeJDBCConnection {

	private static String databaseDriver = null;
	private static String databaseURL = null;
	private static String databaseName = null;
	private static String databaseUsername = null;
	private static String databasePassword = null;

	private static Connection connection = null;
	private static Statement statement = null;
	private static ResultSet resultSet = null;
	private static PreparedStatement preparedStatement = null;

	private Scanner sc = new Scanner(System.in);

	public EmployeeJDBCConnection() {

	}

	public void readDatabaseFile() {
		Properties properties = new Properties();
		FileInputStream fileInputStream = null;
		File file = new File("db_info.properties");

		if (!file.exists()) {
			System.out.println("Database configuration file not found!");
			return;
		}

		try {
			fileInputStream = new FileInputStream("db_info.properties");
			properties.load(fileInputStream);
			databaseDriver = properties.getProperty("databaseDriver");

			databaseURL = properties.getProperty("databaseURL");

			databaseName = properties.getProperty("databaseName");

			databaseUsername = properties.getProperty("databaseUsername");

			databasePassword = properties.getProperty("databasePassword");

		} catch (FileNotFoundException e) {
			System.out.println(e);
		} catch (IOException e) {
			System.out.println(e);
		} finally {
			try {
				if (fileInputStream != null) {
					fileInputStream.close();
				}
			} catch (IOException e) {
				System.out.println(e);
			}
		}

	}

	private void openConnection() {
		readDatabaseFile();
		try {
			if (databaseDriver == null) {
				System.out.println("Database driver is not configured.");
				return;
			}
			Class.forName(databaseDriver);
			connection = DriverManager.getConnection(databaseURL + databaseName, databaseUsername, databasePassword);
		} catch (ClassNotFoundException e) {
			System.out.println(e);
		} catch (SQLException e) {
			System.out.println(e);
		}
	}

	private void closeConnection() {
		try {
			if (statement != null)
				statement.close();
			if (resultSet != null)
				resultSet.close();
			if (preparedStatement != null)
				preparedStatement.close();
			if (connection != null)
				connection.close();
		} catch (SQLException e) {
			System.out.println(e);
		} catch (NullPointerException e) {
			System.out.println(e);
		}
	}

	public void selectOperation(Employee employee) {

		int option;

		do {
			System.out.println("************************");
			System.out.println("Employee Operations:");
			System.out.println("1. Insert Employee Records.");
			System.out.println("2. Update Employee Records By ID.");
			System.out.println("3. Delete Employee Records By ID.");
			System.out.println("4. Show Selected Employee Records by ID.");
			System.out.println("5. Show All Employee Records");
			System.out.println("6. Exit");
			System.out.println("------------------------");
			System.out.println("Enter your Option:");

			option = sc.nextInt();
			switch (option) {

			case 1:
				insertEmployeeData(employee);
				break;

			case 2:
				updateEmployeeDataById(employee);
				break;

			case 3:
				deleteEmployeeDataById();
				break;

			case 4:
				showEmployeeDataById();
				break;

			case 5:
				showAllEmployeeData();
				break;

			case 6:
				System.out.println("Thank You...");
				break;

			default:
				System.out.println("Invalid Choice...");
			}
		} while (option != 6);
		System.out.println("************************");
	}

	public void insertEmployeeData(Employee employee) {

		sc.nextLine();

		System.out.println("Enter Name:");
		employee.setName(sc.nextLine());

		System.out.println("Enter Age:");
		employee.setAge(sc.nextInt());

		System.out.println("Enter Gender:");
		employee.setGender(sc.next());

		System.out.println("Enter Employee ID:");
		employee.setEmployeeId(sc.nextInt());

		sc.nextLine();

		System.out.println("Enter Designation:");
		employee.setDesignation(sc.nextLine());

		System.out.println("Enter Salary:");
		employee.setSalary(sc.nextDouble());

		System.out.println("Enter Experience:");
		employee.setExperience(sc.nextInt());

		sc.nextLine();

		System.out.println("Enter Company Name:");
		employee.setCompanyName(sc.nextLine());

		String query = "insert into employee values(?,?,?,?,?,?,?,?)";
		try {
			openConnection();
			if (connection == null) {
				System.out.println("Unable to perform database operation.");
				return;
			}
			preparedStatement = connection.prepareStatement(query);

			preparedStatement.setString(1, employee.getName());
			preparedStatement.setInt(2, employee.getAge());
			preparedStatement.setString(3, employee.getGender());
			preparedStatement.setInt(4, employee.getEmployeeId());
			preparedStatement.setString(5, employee.getDesignation());
			preparedStatement.setDouble(6, employee.getSalary());
			preparedStatement.setInt(7, employee.getExperience());
			preparedStatement.setString(8, employee.getCompanyName());

			int row = preparedStatement.executeUpdate();
			if (row > 0) {
				System.out.println("Employee record inserted successfully...");
			} else {
				System.out.println("Employee record not inserted...");
			}

		} catch (SQLException e) {
			System.out.println(e);
		} finally {
			closeConnection();
		}
	}

	public void updateEmployeeDataById(Employee employee) {

		System.out.println("Enter Employee ID To Update Record:");
		int id = sc.nextInt();

		System.out.println("Select Field to Update:");
		System.out.println("1. Name");
		System.out.println("2. Age");
		System.out.println("3. Gender");
		System.out.println("4. Designation");
		System.out.println("5. Salary");
		System.out.println("6. Experience");
		System.out.println("7. Company Name");

		System.out.println("Enter your choice:");
		int choice = sc.nextInt();

		sc.nextLine();

		String query = "";
		try {
			openConnection();
			if (connection == null) {
				System.out.println("Unable to perform database operation.");
				return;
			}
			switch (choice) {
			case 1:
				query = "update employee set name=? where employee_id=?";
				preparedStatement = connection.prepareStatement(query);

				System.out.println("Enter New Name:");
				employee.setName(sc.nextLine());

				preparedStatement.setString(1, employee.getName());
				break;

			case 2:
				query = "update employee set age=? where employee_id=?";
				preparedStatement = connection.prepareStatement(query);

				System.out.println("Enter New Age:");
				employee.setAge(sc.nextInt());

				preparedStatement.setInt(1, employee.getAge());
				break;

			case 3:
				query = "update employee set gender=? where employee_id=?";
				preparedStatement = connection.prepareStatement(query);

				System.out.println("Enter New Gender:");
				employee.setGender(sc.next());

				preparedStatement.setString(1, employee.getGender());
				break;

			case 4:
				query = "update employee set designation=? where employee_id=?";
				preparedStatement = connection.prepareStatement(query);

				System.out.println("Enter New Designation:");
				employee.setDesignation(sc.nextLine());

				preparedStatement.setString(1, employee.getDesignation());
				break;

			case 5:
				query = "update employee set salary=? where employee_id=?";
				preparedStatement = connection.prepareStatement(query);

				System.out.println("Enter New Salary:");
				employee.setSalary(sc.nextDouble());

				preparedStatement.setDouble(1, employee.getSalary());
				break;

			case 6:
				query = "update employee set experience=? where employee_id=?";
				preparedStatement = connection.prepareStatement(query);

				System.out.println("Enter New Experience:");
				employee.setExperience(sc.nextInt());

				preparedStatement.setInt(1, employee.getExperience());
				break;

			case 7:
				query = "update employee set company_name=? where employee_id=?";
				preparedStatement = connection.prepareStatement(query);

				System.out.println("Enter New Company Name:");
				employee.setCompanyName(sc.nextLine());

				preparedStatement.setString(1, employee.getCompanyName());
				break;

			default:
				System.out.println("Invalid Choice...");
				return;
			}

			preparedStatement.setInt(2, id);
			int row = preparedStatement.executeUpdate();

			if (row > 0) {
				System.out.println("Employee record updated successfully...");
			} else {
				System.out.println("Employee record not updated...");
			}

		} catch (SQLException e) {
			System.out.println(e);
		} finally {
			closeConnection();
		}
	}

	public void deleteEmployeeDataById() {

		System.out.println("Enter Employee ID:");
		int employeeId = sc.nextInt();

		String query = "delete from employee where employee_id=?";
		try {
			openConnection();
			if (connection == null) {
				System.out.println("Unable to perform database operation.");
				return;
			}
			preparedStatement = connection.prepareStatement(query);
			preparedStatement.setInt(1, employeeId);

			int row = preparedStatement.executeUpdate();
			if (row > 0) {
				System.out.println("Employee record deleted successfully...");
			} else {
				System.out.println("Employee record not found...");
			}

		} catch (SQLException e) {
			System.out.println(e);
		} finally {
			closeConnection();
		}
	}

	public void showEmployeeDataById() {

		System.out.println("Enter Employee ID:");
		int id = sc.nextInt();

		String query = "select * from employee where employee_id=?";
		try {
			openConnection();
			if (connection == null) {
				System.out.println("Unable to perform database operation.");
				return;
			}
			preparedStatement = connection.prepareStatement(query);
			preparedStatement.setInt(1, id);

			resultSet = preparedStatement.executeQuery();
			if (resultSet.next()) {

				System.out.println("----------------------------");
				System.out.println("Name: " + resultSet.getString(1));
				System.out.println("Age: " + resultSet.getInt(2));
				System.out.println("Gender: " + resultSet.getString(3));
				System.out.println("Employee ID: " + resultSet.getInt(4));
				System.out.println("Designation: " + resultSet.getString(5));
				System.out.println("Salary: " + resultSet.getDouble(6));
				System.out.println("Experience: " + resultSet.getInt(7));
				System.out.println("Company Name: " + resultSet.getString(8));
				System.out.println("----------------------------");

			} else {
				System.out.println("Employee record not found...");
			}

		} catch (SQLException e) {
			System.out.println(e);
		} finally {
			closeConnection();
		}
	}

	public void showAllEmployeeData() {

		String query = "select * from employee";
		try {
			openConnection();
			if (connection == null) {
				System.out.println("Unable to perform database operation.");
				return;
			}
			statement = connection.createStatement();
			resultSet = statement.executeQuery(query);

			while (resultSet.next()) {

				System.out.println("----------------------------");
				System.out.println("Name: " + resultSet.getString(1));
				System.out.println("Age: " + resultSet.getInt(2));
				System.out.println("Gender: " + resultSet.getString(3));
				System.out.println("Employee ID: " + resultSet.getInt(4));
				System.out.println("Designation: " + resultSet.getString(5));
				System.out.println("Salary: " + resultSet.getDouble(6));
				System.out.println("Experience: " + resultSet.getInt(7));
				System.out.println("Company Name: " + resultSet.getString(8));
				System.out.println("----------------------------");
			}

		} catch (SQLException e) {
			System.out.println(e);
		} finally {
			closeConnection();
		}
	}

}
