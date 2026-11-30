
package com.example.StudentAttendenceSystem.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.StudentAttendenceSystem.Model.Attendance;
import com.example.StudentAttendenceSystem.Model.AttendanceStatus;
import com.example.StudentAttendenceSystem.Model.Student;
import com.example.StudentAttendenceSystem.Service.AttendanceService;
import com.example.StudentAttendenceSystem.Service.StudentService;

@Controller
@RequestMapping("/student")
public class StudentController {

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private StudentService studentService;

    // Student Dashboard
    @GetMapping("/dashboard")
    public String dashboard(
            @AuthenticationPrincipal UserDetails userDetails,
            Model model) {

        Student student = studentService.findByEmail(userDetails.getUsername());

        if (student == null) {
            return "redirect:/login?error";
        }

        model.addAttribute("student", student);

        // Student's own attendance counts
        model.addAttribute("presentCount",
                attendanceService.getPresentCountByStudent(student.getId()));

        model.addAttribute("absentCount",
                attendanceService.getAbsentCountByStudent(student.getId()));

        // Today's attendance details
        Attendance todayAttendance =
                attendanceService.getTodayAttendance(student.getId());

        model.addAttribute("todayAttendance", todayAttendance);

        return "student-dashboard";
    }

    // Student Login Page
    @GetMapping("/login")
    public String loginPage() {
        return "student-login";
    }

    // Submit Attendance Request
    @PostMapping("/save-attendance")
    public String saveAttendance(
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        try {
            Student student = studentService.findByEmail(userDetails.getUsername());

            if (student == null) {
                throw new RuntimeException("Student not found!");
            }

            attendanceService.markAttendance(
                    student.getId(), AttendanceStatus.PENDING);

            redirectAttributes.addFlashAttribute(
                    "success", "Attendance request submitted successfully!");

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/student/dashboard";
    }

    // Student Check-Out
    @PostMapping("/check-out")
    public String checkOut(
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        try {
            Student student = studentService.findByEmail(userDetails.getUsername());

            if (student == null) {
                throw new RuntimeException("Student not found!");
            }

            attendanceService.markStudentCheckOut(student.getId());

            redirectAttributes.addFlashAttribute(
                    "success", "Check-out marked successfully!");

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/student/dashboard";
    }
}
