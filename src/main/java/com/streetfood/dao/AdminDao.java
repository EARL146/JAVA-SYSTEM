package com.streetfood.dao;
import com.streetfood.util.Database; import org.mindrot.jbcrypt.BCrypt; import java.sql.*;
public class AdminDao {
 public boolean authenticate(String username,String password){String q="SELECT password_hash FROM admins WHERE username=?";try(Connection c=Database.connection();PreparedStatement s=c.prepareStatement(q)){s.setString(1,username);try(ResultSet r=s.executeQuery()){return r.next()&&BCrypt.checkpw(password,r.getString(1));}}catch(SQLException e){throw new RuntimeException(e);}}
 public void changePassword(String username,String current,String next){if(!authenticate(username,current))throw new IllegalArgumentException("Current password is incorrect.");try(Connection c=Database.connection();PreparedStatement s=c.prepareStatement("UPDATE admins SET password_hash=? WHERE username=?")){s.setString(1,BCrypt.hashpw(next,BCrypt.gensalt(12)));s.setString(2,username);s.executeUpdate();}catch(SQLException e){throw new RuntimeException(e);}}
}
