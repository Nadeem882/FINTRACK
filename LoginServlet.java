import db.DbConnection;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.servlet.annotation.WebServlet;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {

    private static final String ADMIN_EMAIL = "admin@gmail.com";
    private static final String ADMIN_PASSWORD = "admin123";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String userType = request.getParameter("userType");

        if ("admin".equals(userType)) {

            if (ADMIN_EMAIL.equals(email) && ADMIN_PASSWORD.equals(password)) {
                HttpSession session = request.getSession();
                session.setAttribute("email", email);
                session.setAttribute("role", "admin");

                response.sendRedirect("adminDashboard.jsp");
            } else {
                response.getWriter().println("Invalid admin credentials!");
            }
            return;
        }

        // ================= USER LOGIN =================
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;

        try {
            conn = DbConnection.getConnection();

            String sql = "SELECT * FROM `user` WHERE email = ? AND `password` = ?";
            pst = conn.prepareStatement(sql);
            pst.setString(1, email);
            pst.setString(2, password);

            rs = pst.executeQuery();

            if (rs.next()) {
                HttpSession session = request.getSession();
                session.setAttribute("username", rs.getString("username"));
                session.setAttribute("email", rs.getString("email"));
                session.setAttribute("role", "user");

                response.sendRedirect("dashboard.jsp");
            } else {
                response.getWriter().println("Invalid email or password!");
            }

        } catch (SQLException e) {
            response.getWriter().println("Database Error: " + e.getMessage());
        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException e) {}
            try { if (pst != null) pst.close(); } catch (SQLException e) {}
            try { if (conn != null) conn.close(); } catch (SQLException e) {}
        }
    }

}
