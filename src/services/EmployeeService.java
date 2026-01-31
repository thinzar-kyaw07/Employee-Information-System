package services;
import java.sql.PreparedStatement; 
import java.sql.SQLException; 
import java.sql.ResultSet; 
import java.sql.Statement; 
import java.util.ArrayList; 
import java.util.List; 
 
import javax.swing.JOptionPane; 
 
import config.DBConfig; 
import models.Employee; 
public class EmployeeService {
	private final DBConfig dbConfig; 
	  
	  public EmployeeService()  
		{ 
		         this.dbConfig = new DBConfig(); 
		 } 	 
	  
	   public void createEmployee(Employee employee) { 
	         try { 
	        	 			PreparedStatement ps = this.dbConfig.getConnection().prepareStatement("INSERT INTO Employee (name, address, salary,department) VALUES (?, ?, ?,?)"); 
	        	 			ps.setString(1, employee.getName()); 
	        	 			ps.setString(2, employee.getAddress()); 
	        	 			ps.setInt(3, (int)employee.getSalary());  
	        	 			ps.setString(4, employee.getdepartment());            
	        	 			ps.executeUpdate(); 
	        	 			ps.close(); 
	             
	         }
	         catch (Exception e)
	         { 
	        	 			e.printStackTrace(); 
	         } 
	     } 
	   
	   public void updateEmployee(int id, String Name, String Address,long Salary, String Department)
	   {
		   String query = "UPDATE Employee SET name = ?, address = ?, salary = ?, department = ? WHERE emp_id = ?";
	        try { 
	        	 
	             PreparedStatement ps = 
	this.dbConfig.getConnection().prepareStatement(query);
	             
	             ps.setString(1, Name); 
	             ps.setString(2, Address); 
	             ps.setLong(3, Salary);  
	             ps.setString(4, Department);           
	             ps.setInt(5, id); 
	             ps.executeUpdate(); 
	              
	        int rowsAffected=ps.executeUpdate(); 
	        if(rowsAffected > 0) 
	             JOptionPane.showMessageDialog(null, "Successfully Update!");     
	        else{ 
	              JOptionPane.showMessageDialog(null, "No record found for the given ID."); 
	        } 
	 
	       } catch (SQLException e) { 
	             JOptionPane.showMessageDialog(null, "Update failed: " + 
					e.getMessage()); 
					e.printStackTrace(); 
	         } 
	   }
	   
	   public void DeleteEmployee(int id) {
		   try {
			   PreparedStatement ps = this.dbConfig.getConnection().prepareStatement("DELETE FROM Employee WHERE emp_id = ?");
			   ps.setInt(1, id);
			   ps.executeUpdate();
			   ps.close();
			   JOptionPane.showMessageDialog(null, "Successfully Delete!");
		   }catch(Exception e)
		   {
			   e.printStackTrace();
		   }
	   }
	   
}
