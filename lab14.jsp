#!/usr/bin/env bash
set -euo pipefail

PROJECT_DIR="lab14-dynamic-jsp"
BASE_PACKAGE_DIR="$PROJECT_DIR/src/main/java/com/lab14"
WEBAPP_DIR="$PROJECT_DIR/src/main/webapp"

echo "Creating project directories..."
mkdir -p "$BASE_PACKAGE_DIR/model"
mkdir -p "$BASE_PACKAGE_DIR/dao"
mkdir -p "$BASE_PACKAGE_DIR/servlet"
mkdir -p "$WEBAPP_DIR/WEB-INF"

cd "$PROJECT_DIR"

echo "Creating pom.xml..."
cat <<'EOF' > pom.xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.lab14</groupId>
    <artifactId>lab14-dynamic-jsp</artifactId>
    <version>1.0-SNAPSHOT</version>
    <packaging>war</packaging>

    <properties>
        <maven.compiler.source>11</maven.compiler.source>
        <maven.compiler.target>11</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>
        <dependency>
            <groupId>javax.servlet</groupId>
            <artifactId>javax.servlet-api</artifactId>
            <version>4.0.1</version>
            <scope>provided</scope>
        </dependency>
        <dependency>
            <groupId>javax.servlet.jsp</groupId>
            <artifactId>javax.servlet.jsp-api</artifactId>
            <version>2.3.3</version>
            <scope>provided</scope>
        </dependency>
        <dependency>
            <groupId>javax.servlet</groupId>
            <artifactId>jstl</artifactId>
            <version>1.2</version>
        </dependency>
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <version>2.2.224</version>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.eclipse.jetty</groupId>
                <artifactId>jetty-maven-plugin</artifactId>
                <version>9.4.53.v20231009</version>
                <configuration>
                    <httpConnector>
                        <port>8081</port>
                    </httpConnector>
                    <webApp>
                        <contextPath>/lab14-dynamic-jsp</contextPath>
                    </webApp>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
EOF

echo "Creating Java source files..."

cat <<'EOF' > src/main/java/com/lab14/model/Student.java
package com.lab14.model;

public class Student {
    private int id;
    private String name;
    private String email;
    private String course;

    public Student() {
    }

    public Student(String name, String email, String course) {
        this.name = name;
        this.email = email;
        this.course = course;
    }

    public Student(int id, String name, String email, String course) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.course = course;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }
}
EOF

cat <<'EOF' > src/main/java/com/lab14/dao/StudentDao.java
package com.lab14.dao;

import com.lab14.model.Student;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class StudentDao {
    private static final String JDBC_URL = "jdbc:h2:mem:studentdb;DB_CLOSE_DELAY=-1";
    private static final String JDBC_USERNAME = "sa";
    private static final String JDBC_PASSWORD = "";

    public StudentDao() {
        try {
            Class.forName("org.h2.Driver");
            createTable();
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public List<Student> getAllStudents() {
        String sql = "SELECT id, name, email, course FROM students ORDER BY id DESC";
        List<Student> students = new ArrayList<>();

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                students.add(mapStudent(resultSet));
            }
        } catch (SQLException exception) {
            exception.printStackTrace();
        }

        return students;
    }

    public Student getStudent(int id) {
        String sql = "SELECT id, name, email, course FROM students WHERE id = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapStudent(resultSet);
                }
            }
        } catch (SQLException exception) {
            exception.printStackTrace();
        }

        return null;
    }

    public void addStudent(Student student) {
        String sql = "INSERT INTO students (name, email, course) VALUES (?, ?, ?)";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, student.getName());
            statement.setString(2, student.getEmail());
            statement.setString(3, student.getCourse());
            statement.executeUpdate();
        } catch (SQLException exception) {
            exception.printStackTrace();
        }
    }

    public void updateStudent(Student student) {
        String sql = "UPDATE students SET name = ?, email = ?, course = ? WHERE id = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, student.getName());
            statement.setString(2, student.getEmail());
            statement.setString(3, student.getCourse());
            statement.setInt(4, student.getId());
            statement.executeUpdate();
        } catch (SQLException exception) {
            exception.printStackTrace();
        }
    }

    public void deleteStudent(int id) {
        String sql = "DELETE FROM students WHERE id = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException exception) {
            exception.printStackTrace();
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, JDBC_USERNAME, JDBC_PASSWORD);
    }

    private void createTable() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS students (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    name VARCHAR(100),
                    email VARCHAR(100),
                    course VARCHAR(100)
                )
                """;

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    private Student mapStudent(ResultSet resultSet) throws SQLException {
        return new Student(
                resultSet.getInt("id"),
                resultSet.getString("name"),
                resultSet.getString("email"),
                resultSet.getString("course")
        );
    }
}
EOF

cat <<'EOF' > src/main/java/com/lab14/servlet/StudentListServlet.java
package com.lab14.servlet;

import com.lab14.dao.StudentDao;
import com.lab14.model.Student;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet({"/", "/list"})
public class StudentListServlet extends HttpServlet {
    private final StudentDao studentDao = new StudentDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Student> students = studentDao.getAllStudents();
        request.setAttribute("listStudent", students);
        request.getRequestDispatcher("students.jsp").forward(request, response);
    }
}
EOF

cat <<'EOF' > src/main/java/com/lab14/servlet/AddStudentServlet.java
package com.lab14.servlet;

import com.lab14.dao.StudentDao;
import com.lab14.model.Student;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/add")
public class AddStudentServlet extends HttpServlet {
    private final StudentDao studentDao = new StudentDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("student-form.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Student student = new Student(
                request.getParameter("name"),
                request.getParameter("email"),
                request.getParameter("course")
        );

        studentDao.addStudent(student);
        response.sendRedirect(request.getContextPath() + "/list");
    }
}
EOF

cat <<'EOF' > src/main/java/com/lab14/servlet/EditStudentServlet.java
package com.lab14.servlet;

import com.lab14.dao.StudentDao;
import com.lab14.model.Student;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/edit")
public class EditStudentServlet extends HttpServlet {
    private final StudentDao studentDao = new StudentDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        request.setAttribute("student", studentDao.getStudent(id));
        request.getRequestDispatcher("student-form.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Student student = new Student(
                Integer.parseInt(request.getParameter("id")),
                request.getParameter("name"),
                request.getParameter("email"),
                request.getParameter("course")
        );

        studentDao.updateStudent(student);
        response.sendRedirect(request.getContextPath() + "/list");
    }
}
EOF

cat <<'EOF' > src/main/java/com/lab14/servlet/DeleteStudentServlet.java
package com.lab14.servlet;

import com.lab14.dao.StudentDao;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/delete")
public class DeleteStudentServlet extends HttpServlet {
    private final StudentDao studentDao = new StudentDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        studentDao.deleteStudent(id);
        response.sendRedirect(request.getContextPath() + "/list");
    }
}
EOF

echo "Creating JSP views..."

cat <<'EOF' > src/main/webapp/WEB-INF/web.xml
<?xml version="1.0" encoding="UTF-8"?>
<web-app xmlns="http://xmlns.jcp.org/xml/ns/javaee"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://xmlns.jcp.org/xml/ns/javaee http://xmlns.jcp.org/xml/ns/javaee/web-app_4_0.xsd"
         version="4.0">
</web-app>
EOF

cat <<'EOF' > src/main/webapp/students.jsp
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Student List</title>
    <style>
        * {
            box-sizing: border-box;
        }

        body {
            margin: 0;
            padding: 32px;
            color: #172033;
            background: #f4f7fb;
            font-family: Arial, Helvetica, sans-serif;
        }

        .panel {
            width: min(100%, 980px);
            margin: 0 auto;
            padding: 26px;
            border: 1px solid #d7e0ea;
            border-radius: 8px;
            background: #ffffff;
            box-shadow: 0 14px 40px rgba(24, 34, 48, 0.1);
        }

        .header {
            display: flex;
            align-items: center;
            justify-content: space-between;
            gap: 16px;
            margin-bottom: 20px;
        }

        h1 {
            margin: 0;
        }

        table {
            width: 100%;
            border-collapse: collapse;
        }

        th,
        td {
            padding: 12px;
            border-bottom: 1px solid #d7e0ea;
            text-align: left;
        }

        th {
            color: #334155;
            background: #eef4fb;
        }

        .btn {
            display: inline-block;
            border-radius: 6px;
            padding: 9px 14px;
            color: #ffffff;
            background: #101828;
            font-weight: 700;
            text-decoration: none;
        }

        .actions a {
            margin-right: 8px;
        }
    </style>
</head>
<body>
    <main class="panel">
        <section class="header">
            <h1>Student Directory</h1>
            <a href="add" class="btn">Add New Student</a>
        </section>

        <table>
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Name</th>
                    <th>Email</th>
                    <th>Course</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="student" items="${listStudent}">
                    <tr>
                        <td><c:out value="${student.id}" /></td>
                        <td><c:out value="${student.name}" /></td>
                        <td><c:out value="${student.email}" /></td>
                        <td><c:out value="${student.course}" /></td>
                        <td class="actions">
                            <a href="edit?id=<c:out value='${student.id}' />">Edit</a>
                            <a href="delete?id=<c:out value='${student.id}' />">Delete</a>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </main>
</body>
</html>
EOF

cat <<'EOF' > src/main/webapp/student-form.jsp
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Student Form</title>
    <style>
        * {
            box-sizing: border-box;
        }

        body {
            margin: 0;
            padding: 32px;
            color: #172033;
            background: #f4f7fb;
            font-family: Arial, Helvetica, sans-serif;
        }

        .panel {
            width: min(100%, 620px);
            margin: 0 auto;
            padding: 26px;
            border: 1px solid #d7e0ea;
            border-radius: 8px;
            background: #ffffff;
            box-shadow: 0 14px 40px rgba(24, 34, 48, 0.1);
        }

        h2 {
            margin-top: 0;
        }

        .form-group {
            margin-bottom: 16px;
        }

        label {
            display: block;
            margin-bottom: 6px;
            font-weight: 700;
        }

        input {
            width: 100%;
            border: 1px solid #cbd5e1;
            border-radius: 8px;
            padding: 11px 12px;
            font: inherit;
        }

        .actions {
            display: flex;
            align-items: center;
            justify-content: flex-end;
            gap: 12px;
            margin-top: 18px;
        }

        button,
        .btn {
            border: 0;
            border-radius: 8px;
            padding: 10px 16px;
            color: #ffffff;
            background: #101828;
            font: inherit;
            font-weight: 700;
            text-decoration: none;
            cursor: pointer;
        }

        .btn.secondary {
            color: #172033;
            background: #e5eaf0;
        }
    </style>
</head>
<body>
    <main class="panel">
        <h2>
            <c:choose>
                <c:when test="${student != null}">Edit Student</c:when>
                <c:otherwise>Add New Student</c:otherwise>
            </c:choose>
        </h2>

        <form action="${student != null ? 'edit' : 'add'}" method="post">
            <c:if test="${student != null}">
                <input type="hidden" name="id" value="<c:out value='${student.id}' />">
            </c:if>

            <div class="form-group">
                <label for="name">Name</label>
                <input id="name" type="text" name="name" value="<c:out value='${student.name}' />" required>
            </div>

            <div class="form-group">
                <label for="email">Email</label>
                <input id="email" type="email" name="email" value="<c:out value='${student.email}' />" required>
            </div>

            <div class="form-group">
                <label for="course">Course</label>
                <input id="course" type="text" name="course" value="<c:out value='${student.course}' />" required>
            </div>

            <div class="actions">
                <a href="list" class="btn secondary">Cancel</a>
                <button type="submit">Save</button>
            </div>
        </form>
    </main>
</body>
</html>
EOF

echo "======================================"
echo "Files created. Starting compilation..."
echo "======================================"

mvn clean compile
