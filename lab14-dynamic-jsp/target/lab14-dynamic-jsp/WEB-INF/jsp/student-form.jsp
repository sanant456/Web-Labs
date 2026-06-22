<%@ page import="com.weblabs.lab14.Student" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    Student student = (Student) request.getAttribute("student");
    String mode = (String) request.getAttribute("mode");
    boolean editing = "edit".equals(mode);
    String action = editing
            ? request.getContextPath() + "/students/edit?id=" + student.getId()
            : request.getContextPath() + "/students/add";
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><%= editing ? "Edit" : "Add" %> Student</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
</head>
<body>
    <nav class="topbar">
        <strong>Student Records</strong>
        <a href="${pageContext.request.contextPath}/students">Home</a>
        <a href="${pageContext.request.contextPath}/students/add">Add Student</a>
    </nav>

    <main class="shell narrow">
        <section class="page-head">
            <p class="eyebrow">Database Form</p>
            <h1><%= editing ? "Edit Student" : "Add Student" %></h1>
            <p>Submit the form to write the record through a servlet and JDBC DAO.</p>
        </section>

        <% if (request.getAttribute("error") != null) { %>
            <p class="error"><%= request.getAttribute("error") %></p>
        <% } %>

        <form class="card-form" action="<%= action %>" method="post">
            <label for="name">Name</label>
            <input id="name" name="name" type="text" value="<%= student.getName() == null ? "" : student.getName() %>" required>

            <label for="email">Email</label>
            <input id="email" name="email" type="email" value="<%= student.getEmail() == null ? "" : student.getEmail() %>" required>

            <label for="course">Course</label>
            <input id="course" name="course" type="text" value="<%= student.getCourse() == null ? "" : student.getCourse() %>" required>

            <div class="form-actions">
                <a class="button secondary" href="${pageContext.request.contextPath}/students">Cancel</a>
                <button type="submit"><%= editing ? "Update" : "Save" %></button>
            </div>
        </form>
    </main>
</body>
</html>
