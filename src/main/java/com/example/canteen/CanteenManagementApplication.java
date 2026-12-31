package com.example.canteen;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.example.canteen.model.Admin;
import com.example.canteen.model.User;
import com.example.canteen.service.AdminService;
import com.example.canteen.service.UserService;

@SpringBootApplication
public class CanteenManagementApplication implements CommandLineRunner {

    @Autowired
    private AdminService adminService;

    @Autowired
    private UserService userService;

    public static void main(String[] args) {
        SpringApplication.run(CanteenManagementApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        createDefaultAdmin();
        createDefaultUser();
    }

    private void createDefaultAdmin() {
        if (adminService.findByUsername("admin") == null) {
            Admin admin = new Admin();
            admin.setUsername("admin");
            admin.setPassword("adminpass");
            admin.setName("Default Admin");
            adminService.createAdmin(admin);
            System.out.println("Default admin account created.");
        } else {
            System.out.println("Admin account already exists.");
        }
    }

    private void createDefaultUser() {
        if (userService.findByUsername("user") == null) {
            User user = new User();
            user.setUsername("user");
            user.setPassword("userpass");
            user.setName("Default User");
            user.setEmail("user@example.com");
            user.setMobileNumber("1234567890");
            user.setRole("Customer");
            user.setRoomNumber("100");
            userService.createUser(user);
            System.out.println("Default user account created.");
        } else {
            System.out.println("User account already exists.");
        }
    }
}
