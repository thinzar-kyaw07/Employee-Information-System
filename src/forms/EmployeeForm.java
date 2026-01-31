package forms;
import java.awt.BorderLayout;
import java.awt.EventQueue;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.JLabel;
import java.awt.Font;
import java.sql.ResultSet;
import javax.swing.JTextField;
import javax.swing.JComboBox;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.JScrollPane;
import java.sql.PreparedStatement;
import config.DBConfig;
import models.Employee;
import services.EmployeeService;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class EmployeeForm extends JFrame {

  private JPanel contentPane;
  private JTextField txtSalary;
  private JTextField txtAddress;
  private JTextField txtName;
  private JTextField txtSearch;
  private JTable table;
  private JTable tblEmployee;
  private JComboBox<String> cboDepartment;
  private EmployeeService employeeService;
  private DefaultTableModel dtm = new DefaultTableModel();
  private final DBConfig dbConfig = new DBConfig();
  private Employee employee;
  public int r;
  private JButton btnSave;
  private JButton btnDelete;
  private JButton btnUpdate;
  private JButton btnShowAll;

  /* Launch the application.*/
  public static void main(String[] args) {
    EventQueue.invokeLater(new Runnable() {
      public void run() {
        try {
          EmployeeForm frame = new EmployeeForm();
          frame.setVisible(true);
        } catch (Exception e) {
          e.printStackTrace();
        }
      }
    });
  }

  /* Create the frame.
   */
  public EmployeeForm() {
    setTitle("Employee Entry");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setBounds(100, 100, 915, 615);
    contentPane = new JPanel();
    contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
    setContentPane(contentPane);
    contentPane.setLayout(null);
    
    JLabel lblNewLabel = new JLabel("Name");
    lblNewLabel.setFont(new Font("Tahoma", Font.PLAIN, 19));
    lblNewLabel.setBounds(36, 35, 86, 29);
    contentPane.add(lblNewLabel);
    
    JLabel lblSalary = new JLabel("Salary");
    lblSalary.setFont(new Font("Tahoma", Font.PLAIN, 19));
    lblSalary.setBounds(36, 171, 86, 29);
    contentPane.add(lblSalary);
    
    JLabel lblAddress = new JLabel("Address");
    lblAddress.setFont(new Font("Tahoma", Font.PLAIN, 19));
    lblAddress.setBounds(36, 100, 86, 29);
    contentPane.add(lblAddress);
    
    JLabel lblDepartment = new JLabel("Department");
    lblDepartment.setFont(new Font("Tahoma", Font.PLAIN, 19));
    lblDepartment.setBounds(36, 237, 101, 29);
    contentPane.add(lblDepartment);
    
    JLabel lblNewLabel_1 = new JLabel("Name");
    lblNewLabel_1.setFont(new Font("Tahoma", Font.PLAIN, 19));
    lblNewLabel_1.setBounds(389, 62, 64, 29);
    contentPane.add(lblNewLabel_1);
    
    txtSalary = new JTextField();
    txtSalary.setFont(new Font("Tahoma", Font.PLAIN, 19));
    txtSalary.setBounds(147, 175, 170, 28);
    contentPane.add(txtSalary);
    txtSalary.setColumns(10);
    
    txtAddress = new JTextField();
    txtAddress.setFont(new Font("Tahoma", Font.PLAIN, 19));
    txtAddress.setColumns(10);
    txtAddress.setBounds(147, 108, 170, 28);
    contentPane.add(txtAddress);
    
    txtName = new JTextField();
    txtName.setFont(new Font("Tahoma", Font.PLAIN, 19));
    txtName.setColumns(10);
    txtName.setBounds(147, 43, 170, 28);
    contentPane.add(txtName);
    
    cboDepartment = new JComboBox();
    cboDepartment.setFont(new Font("Tahoma", Font.PLAIN, 19));
    cboDepartment.setModel(new DefaultComboBoxModel(new String[] {"Select", "Training", "SE", "NE", "NCC", "UDE", "Admin", "HR", "Sale", "Service", "Finance", ""}));
    cboDepartment.setBounds(147, 241, 170, 29);
    contentPane.add(cboDepartment);
    
    txtSearch = new JTextField();
    txtSearch.addKeyListener(new KeyAdapter() {
    	@Override
    	public void keyReleased(KeyEvent e) {
    		SearchEmployee();
    	}
    });
    txtSearch.setFont(new Font("Tahoma", Font.PLAIN, 19));
    txtSearch.setColumns(10);
    txtSearch.setBounds(451, 62, 170, 28);
    contentPane.add(txtSearch);
    
    btnSave = new JButton("Save");
    btnSave.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        String name = txtName.getText().trim();
        String address = txtAddress.getText().trim();
        String salaryText = txtSalary.getText().trim();
        String department = cboDepartment.getSelectedItem() != null?cboDepartment.getSelectedItem().toString():"";
        long salary = 0;
        boolean isValid = true;
        StringBuilder errorMessage = new StringBuilder("Please fix the following errors:" + "\n");
        if(name.isBlank())
        {
          isValid = false;
          errorMessage.append("- Name is required." + "\n");
        }
        
        if(address.isBlank())
        {
          isValid = false;
          errorMessage.append("- Address is required." + "\n");
        }
        
        if(salaryText.isBlank())
        {
          isValid = false;
          errorMessage.append("- Salary is required." + "\n");
        }
        
        else
        {
          try
          {
            salary = Long.parseLong(salaryText);
            if(salary<=0)
            {
              isValid = false;
              errorMessage.append("- Salary must be greater than zero." + "\n");
            }
          }
          
          catch(NumberFormatException ex)
          {
            isValid = false;
            errorMessage.append("- Salary must be a valid number." + "\n");
          }
        }
        
        if(department.isBlank() || department.equalsIgnoreCase("select"))
        {
          isValid = false;
          errorMessage.append("- Please select a valid department." + "\n");
        }
        
        if(!isValid)
        {
          JOptionPane.showMessageDialog(null, errorMessage.toString(), "Validation Error", JOptionPane.ERROR_MESSAGE);
          return;
        }
        
        try {
                String checkQuery = "SELECT COUNT(*) FROM Employee WHERE name = ? AND address = ?";
                PreparedStatement checkPs = dbConfig.getConnection().prepareStatement(checkQuery);
                checkPs.setString(1, name);
                checkPs.setString(2, address);
                ResultSet rs = checkPs.executeQuery();

                if (rs.next() && rs.getInt(1) > 0) {
                    JOptionPane.showMessageDialog(null, "Employee already exists.", "Duplicate Entry", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                Employee employee = new Employee();
                employee.setName(name);
                employee.setAddress(address);
                employee.setSalary(salary);
                employee.setdepartment(department);

                employeeService.createEmployee(employee);
                Clear();
                loadAllEmployees();

                if (dtm.getRowCount() > 0) {
                    tblEmployee.setRowSelectionInterval(dtm.getRowCount() - 1, dtm.getRowCount() - 1);
                }

                JOptionPane.showMessageDialog(null, "Employee data saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null, "Error saving employee: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
      }
    });
    btnSave.setFont(new Font("Tahoma", Font.PLAIN, 19));
    btnSave.setBounds(22, 303, 100, 36);
    contentPane.add(btnSave);
    
     btnUpdate = new JButton("Update");
     btnUpdate.addActionListener(new ActionListener() {
     	public void actionPerformed(ActionEvent e) {
     		 if(txtName.getText().isBlank() ||  txtAddress.getText().isBlank() || txtSalary.getText().isBlank())
             {
               JOptionPane.showMessageDialog(null, "All fields are required!", "Validation Error", JOptionPane.ERROR_MESSAGE);
               return;
             }
             
             try
             {
               String Name = txtName.getText();
               String Address = txtAddress.getText();
               long Salary = Long.parseLong(txtSalary.getText());
               String Department = cboDepartment.getSelectedItem().toString();
               
               if(Department.equals("Select"))
               {
                 JOptionPane.showMessageDialog(null, "Please select a valid department.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                 return;
               }
               
               if(r<0)
               {
                 JOptionPane.showMessageDialog(null, "Please select a row to update.", "Selection Error", JOptionPane.ERROR_MESSAGE);
                 return;
               }
               
               r = tblEmployee.getSelectedRow();
               int id = (int) tblEmployee.getValueAt(r, 0);
               
               employeeService.updateEmployee(id, Name, Address, Salary, Department);
               loadAllEmployees();
               Clear();
               btnSave.setEnabled(true);
               btnUpdate.setEnabled(false);
               btnDelete.setEnabled(false);
             }
             
             catch(NumberFormatException ex)
             {
               JOptionPane.showMessageDialog(null, "Salary must be a numeric value.", "Validation Error", JOptionPane.ERROR_MESSAGE);
             }
     	}
     });
    btnUpdate.setFont(new Font("Tahoma", Font.PLAIN, 19));
    btnUpdate.setBounds(145, 303, 100, 36);
    contentPane.add(btnUpdate);
    
     btnDelete = new JButton("Delete");
     btnDelete.addActionListener(new ActionListener() {
     	public void actionPerformed(ActionEvent e) {
     		if(JOptionPane.showConfirmDialog(null, "Are you sure you want to delete?", "Confirm", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION)
            {
              r = tblEmployee.getSelectedRow();
              int id = (int) tblEmployee.getValueAt(r, 0);
              employeeService.DeleteEmployee(id);
              loadAllEmployees();
              Clear();
              btnSave.setEnabled(true);
              btnUpdate.setEnabled(false);
              btnDelete.setEnabled(false);
            }
     	}
     });
    btnDelete.setFont(new Font("Tahoma", Font.PLAIN, 19));
    btnDelete.setBounds(268, 303, 100, 36);
    contentPane.add(btnDelete);
    
    JButton btnShowall = new JButton("ShowAll");
    btnShowall.addActionListener(new ActionListener() {
    	public void actionPerformed(ActionEvent e) {
    		loadAllEmployees();
    		txtSearch.setText("");
    		txtSearch.requestFocus(true);
    	}
    });
    btnShowall.setFont(new Font("Tahoma", Font.PLAIN, 19));
    btnShowall.setBounds(645, 58, 126, 36);
    contentPane.add(btnShowall);
    
    table = new JTable();
    table.setBounds(474, 217, 1, 1);
    contentPane.add(table);
    
    JScrollPane scrollPane = new JScrollPane(); 
    scrollPane.setBounds(335, 100, 509, 199); 
    contentPane.add(scrollPane); 
    tblEmployee = new JTable(); 
    scrollPane.setViewportView(tblEmployee); 
    tblEmployee.addMouseListener(new MouseAdapter() { 
      
  @Override 
    public void mouseClicked(MouseEvent e) {  
                 int selectedRow = tblEmployee.getSelectedRow(); 
       if (selectedRow >= 0)  
       { 
      
		   txtName.setText(tblEmployee.getValueAt(selectedRow, 1).toString()); 
		      
		   txtAddress.setText(tblEmployee.getValueAt(selectedRow,2).toString()); 
		      
		   txtSalary.setText(tblEmployee.getValueAt(selectedRow, 3).toString()); 
		      
		   cboDepartment.setSelectedItem(tblEmployee.getValueAt(selectedRow,4). 
		        toString()); 
   
	    btnSave.setEnabled(false); 
	    btnUpdate.setEnabled(true); 
	    btnDelete.setEnabled(true); 
      } 
    } 
}); 


    tblEmployee.setFont(new Font("Tahoma", Font.PLAIN, 19));
    
    btnSave.setEnabled(true);
    initializeDependency();      //method call
    setTableDesign();        //method call
    this.initializeDependency(); 
    this.setTableDesign(); 
     this.loadAllEmployees();
    btnUpdate.setEnabled(false); 
    btnDelete.setEnabled(false);
  }
  
  private void initializeDependency()      //user define method
  {
    this.employeeService = new EmployeeService();
  }
  
  private void setTableDesign()      //user define method
  {
    dtm.setColumnCount(0);
    dtm.addColumn("ID");
    dtm.addColumn("Name");
    dtm.addColumn("Address");
    dtm.addColumn("Salary");
    dtm.addColumn("Department");
    tblEmployee.setModel(dtm);
  }
  
  private void loadAllEmployees()
  {
    dtm.setRowCount(0);
    String query = "SELECT * FROM Employee";
    try(Statement st = this.dbConfig.getConnection().createStatement();
    ResultSet rs = st.executeQuery(query))
    {
      while(rs.next())
      {
        Object[] dataRow = {rs.getInt("emp_id"), rs.getString("name"), rs.getString("address"), rs.getString("salary"), rs.getString("department")};
        dtm.addRow(dataRow);
      }
    }
    
    catch(SQLException e)
    {
      e.printStackTrace();
    }
  }
  
  private void Clear()
  {
    txtName.setText("");
    txtAddress.setText("");
    txtSalary.setText("");
    txtSearch.setText("");
    cboDepartment.setSelectedIndex(0);
    tblEmployee.clearSelection();
    btnUpdate.setEnabled(false);
    btnDelete.setEnabled(false);
    txtName.requestFocus(true);
  }
  
  private void SearchEmployee()
  {
    dtm.setRowCount(0);
    String searchValue = txtSearch.getText().trim();
    String query = "SELECT * FROM Employee WHERE name LIKE ?";
    try (PreparedStatement ps = dbConfig.getConnection().prepareStatement(query))
    {
      ps.setString(1, searchValue + "%");
      ResultSet rs = ps.executeQuery();
      while(rs.next())
      {
        Object[] dataRow = {rs.getInt("emp_id"), rs.getString("name"), rs.getString("address"), rs.getString("salary"), rs.getString("department")};
        dtm.addRow(dataRow);
      }
    }
    
    catch(SQLException e)
    {
      e.printStackTrace();
    }
  }
}