package com.example.canteen.controller.admin;

import com.example.canteen.model.Order;
import com.example.canteen.repository.OrderRepository;
import com.example.canteen.repository.UserRepository;
import com.example.canteen.repository.FoodRepository;
import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Provides actual database metrics only on the authenticated admin dashboard. */
@ControllerAdvice(assignableTypes = AdminController.class)
public class DashboardMetricsAdvice {
    private final OrderRepository orders;
    private final UserRepository users;
    private final FoodRepository foods;
    private final EntityManager entityManager;

    public DashboardMetricsAdvice(OrderRepository orders, UserRepository users, FoodRepository foods, EntityManager entityManager) {
        this.orders = orders;
        this.users = users;
        this.foods = foods;
        this.entityManager = entityManager;
    }

    @ModelAttribute
    public void populateDashboard(HttpServletRequest request, Model model) {
        HttpSession session = request.getSession(false);
        if (!"GET".equals(request.getMethod()) || !((request.getContextPath() + "/admin/dashboard").equals(request.getRequestURI()))
                || session == null || session.getAttribute("admin") == null) return;

        LocalDate now = LocalDate.now(ZoneId.of("Asia/Dhaka"));
        List<Order> all = orders.findAll();
        long pending = all.stream().filter(o -> "Pending".equalsIgnoreCase(o.getStatus())).count();
        long delivered = all.stream().filter(o -> "Delivered".equalsIgnoreCase(o.getStatus())).count();
        long today = all.stream().filter(o -> o.getOrderDateTime() != null && o.getOrderDateTime().toLocalDate().equals(now)).count();
        double todayValue = all.stream().filter(o -> o.getOrderDateTime() != null && o.getOrderDateTime().toLocalDate().equals(now))
                .filter(o -> !isCancelled(o)).mapToDouble(DashboardMetricsAdvice::amount).sum();
        List<DayPoint> days = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = now.minusDays(i);
            double value = all.stream().filter(o -> o.getOrderDateTime() != null && o.getOrderDateTime().toLocalDate().equals(date))
                    .filter(o -> !isCancelled(o)).mapToDouble(DashboardMetricsAdvice::amount).sum();
            days.add(new DayPoint(date.format(DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH)), value));
        }
        double max = Math.max(1,days.stream().mapToDouble(DayPoint::getValue).max().orElse(0));
        days.forEach(point -> point.setHeight(point.getValue() / max * 100));
        List<Order> recent = all.stream().filter(o -> o.getOrderDateTime() != null)
                .sorted(Comparator.comparing(Order::getOrderDateTime).reversed()).limit(5).toList();

        model.addAttribute("todayOrderCount", today);
        model.addAttribute("todayOrderValue", todayValue);
        model.addAttribute("totalOrders", all.size());
        model.addAttribute("pendingOrders", pending);
        model.addAttribute("deliveredOrders", delivered);
        model.addAttribute("customerCount", users.count());
        model.addAttribute("foodCount", foods.count());
        model.addAttribute("lowStockCount", entityManager.createQuery("select count(f) from Food f where f.stock <= 5", Long.class).getSingleResult());
        model.addAttribute("weekPoints", days);
        model.addAttribute("weekValue", days.stream().mapToDouble(DayPoint::getValue).sum());
        model.addAttribute("recentOrders", recent);
        model.addAttribute("dashboardDate", now.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH)));
    }
    private static double amount(Order o) { return o.getTotalPrice() == null ? 0 : o.getTotalPrice(); }
    private static boolean isCancelled(Order o) { return "Cancelled".equalsIgnoreCase(o.getStatus()) || "Canceled".equalsIgnoreCase(o.getStatus()); }
    public static class DayPoint {
        private final String day;
        private final double value;
        private double height;
        public DayPoint(String day, double value) { this.day = day; this.value = value; }
        public String getDay() { return day; }
        public double getValue() { return value; }
        public double getHeight() { return height; }
        public void setHeight(double height) { this.height = height; }
    }
}
