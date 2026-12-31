package com.example.canteen.controller.admin;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.canteen.model.User;
import com.example.canteen.service.UserService;

@Controller
public class AdminUserController {

    @Autowired
    private UserService userService;


    @GetMapping("/admin/user-dashboard") 
    public String showUserDashboard() { 
        return "admin-user-dashboard"; 
    }

    @GetMapping("/admin/users")
    public String showAllUsers(Model model) {
        List<User> users = userService.getAllUsers();
        model.addAttribute("users", users);
        return "admin-users";
    }

    @GetMapping("/admin/add-user")
    public String showAddUserPage() {
        return "add-user";
    }

    @PostMapping("/admin/add-user")
    public String addUser(@RequestParam("username") String username,
                          @RequestParam("password") String password,
                          @RequestParam("email") String email,
                          @RequestParam("mobileNumber") String mobileNumber,
                          @RequestParam("role") String role,
                          @RequestParam("roomNumber") String roomNumber) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setEmail(email);
        user.setMobileNumber(mobileNumber);
        user.setRole(role);
        user.setRoomNumber(roomNumber);
        userService.saveUser(user);
        return "redirect:/admin/users";
    }

    @PostMapping("/admin/delete-user")
    public String deleteUser(@RequestParam("userId") Long userId) {
        userService.deleteUserById(userId);
        return "redirect:/admin/users";
    }
}
