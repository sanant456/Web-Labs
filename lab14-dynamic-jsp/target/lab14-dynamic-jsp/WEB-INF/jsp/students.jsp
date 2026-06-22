<%@ page import="java.util.List" %>
<%@ page import="com.weblabs.lab14.Student" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Lab 14 - Student Database</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
</head>
<body>
    <nav class="topbar">
        <strong>Student Records</strong>
        <a href="${pageContext.request.contextPath}/students">Home</a>
        <a href="${pageContext.request.contextPath}/students/add">Add Student</a>
    </nav>

    <main class="shell">
        <section class="page-head">
            <p class="eyebrow">Servlet / JSP / JDBC</p>
            <h1>Dynamic Student Database</h1>
            <p>Records are loaded from an H2 database using JDBC and rendered through JSP.</p>
        </section>

        <% if (request.getParameter("message") != null) { %>
            <p class="notice"><%= request.getParameter("message") %></p>
        <% } %>

        <section class="table-wrap">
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
                    <%
                        List<Student> students = (List<Student>) request.getAttribute("students");
                        if (students == null || students.isEmpty()) {
                    %>
                        <tr>
                            <td colspan="5" class="empty">No student records found.</td>
                        </tr>
                    <%
                        } else {
                            for (Student student : students) {
                    %>
                        <tr>
                            <td><%= student.getId() %></td>
                            <td><%= student.getName() %></td>
                            <td><%= student.getEmail() %></td>
                            <td><%= student.getCourse() %></td>
                            <td class="actions">
                                <a class="button secondary" href="${pageContext.request.contextPath}/students/edit?id=<%= student.getId() %>">Edit</a>
                                <form action="${pageContext.request.contextPath}/students/delete" method="post">
                                    <input type="hidden" name="id" value="<%= student.getId() %>">
                                    <button class="danger" type="submit">Delete</button>
                                </form>
                            </td>
                        </tr>
                    <%
                            }
                        }
                    %>
                </tbody>
            </table>
        </section>
    </main>
</body>
</html>
