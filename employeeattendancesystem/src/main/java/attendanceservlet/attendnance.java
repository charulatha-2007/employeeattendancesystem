package attendanceservlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.*;
import java.sql.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;


@WebServlet("/attendnance")
public class attendnance extends HttpServlet {
	Connection con;

    // init()
    public void init() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/attendancedb?useSSL=false&serverTimezone=UTC",
                "root",
                "root"
            );

            System.out.println("DB CONNECTED");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // service()
    public void service(ServletRequest request, ServletResponse response)
            throws IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        if (con == null) {
            out.println("<h3>Database not connected</h3>");
            return;
        }

        String action = request.getParameter("action");

        try {
            if ("register".equals(action)) {

                String name = request.getParameter("name");
                String username = request.getParameter("username");
                String password = request.getParameter("password");

                PreparedStatement ps =
                        con.prepareStatement(
                                "INSERT INTO employee(name,username,password) VALUES (?,?,?)");

                ps.setString(1, name);
                ps.setString(2, username);
                ps.setString(3, password);

                ps.executeUpdate();

                out.println("<h2>Registration Successful</h2>");
                out.println("<a href='login.html'>Login Now</a>");

            } else if ("login".equals(action)) {

                String username = request.getParameter("username");
                String password = request.getParameter("password");

                PreparedStatement ps =
                        con.prepareStatement(
                                "SELECT * FROM employee WHERE username=? AND password=?");

                ps.setString(1, username);
                ps.setString(2, password);

                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    out.println("<h2>Attendance Marked</h2>");
                    out.println("<h3>Welcome " + rs.getString("name") + "</h3>");
                } else {
                    out.println("<h2>Invalid Login</h2>");
                    out.println("<a href='login.html'>Try Again</a>");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            out.println("<h3>Error Occurred</h3>");
        }
    }

    // destroy()
    public void destroy() {
        try {
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}