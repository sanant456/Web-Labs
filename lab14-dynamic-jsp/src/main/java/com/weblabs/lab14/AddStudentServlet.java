package com.weblabs.lab14;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "AddStudentServlet", urlPatterns = "/students/add")
public class AddStudentServlet extends HttpServlet {
    private final StudentDao studentDao = new StudentDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("mode", "add");
        request.setAttribute("student", new Student());
        request.getRequestDispatcher("/WEB-INF/jsp/student-form.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Student student = readStudent(request, 0);
        if (isInvalid(student)) {
            request.setAttribute("mode", "add");
            request.setAttribute("error", "Please enter name, email, and course.");
            request.setAttribute("student", student);
            request.getRequestDispatcher("/WEB-INF/jsp/student-form.jsp").forward(request, response);
            return;
        }

        studentDao.create(student);
        response.sendRedirect(request.getContextPath() + "/students?message=Student+added");
    }

    static Student readStudent(HttpServletRequest request, int id) {
        return new Student(
                id,
                clean(request.getParameter("name")),
                clean(request.getParameter("email")),
                clean(request.getParameter("course"))
        );
    }

    static boolean isInvalid(Student student) {
        return student.getName().isBlank()
                || student.getEmail().isBlank()
                || student.getCourse().isBlank();
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }
}
