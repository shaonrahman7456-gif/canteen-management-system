package com.example.canteen.config;

import com.example.canteen.model.Category;
import com.example.canteen.model.Food;
import com.example.canteen.model.DemoSeedState;
import jakarta.persistence.EntityManager;
import com.example.canteen.repository.CategoryRepository;
import com.example.canteen.repository.FoodRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.rowset.serial.SerialBlob;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Component
@org.springframework.core.annotation.Order(0)
@ConditionalOnProperty(name = "canteen.demo.seed", havingValue = "true", matchIfMissing = true)
public class DemoMenuSeeder implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(DemoMenuSeeder.class);
    private final CategoryRepository categories;
    private final FoodRepository foods;
    private final EntityManager entityManager;
    private static final String VERSION = "sample-menu-v1";

    public DemoMenuSeeder(CategoryRepository categories, FoodRepository foods, EntityManager entityManager) {
        this.categories = categories;
        this.foods = foods;
        this.entityManager = entityManager;
    }

    private static String key(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        // Only apply this sample menu once per database, and preserve existing food rows.
        if (entityManager.find(DemoSeedState.class, VERSION) != null) return;
        Map<String, Category> categoryByName = new HashMap<>();
        categories.findAll().forEach(c -> categoryByName.put(key(c.getName()), c));
        Set<String> existingNames = new HashSet<>();
        foods.findAll().forEach(f -> existingNames.add(key(f.getName())));
        int added = 0;
        try (var in = new ClassPathResource("demo-menu/items.tsv").getInputStream();
             var reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            for (String line; (line = reader.readLine()) != null; ) {
                if (line.isBlank()) continue;
                String[] value = line.split("\\t", -1);
                if (value.length != 6) throw new IllegalStateException("Invalid sample menu entry");
                String name = value[1];
                String categoryName = value[2];
                if (existingNames.contains(key(name))) continue;
                Category category = categoryByName.computeIfAbsent(key(categoryName), ignored -> {
                    Category c = new Category();
                    c.setName(categoryName);
                    return categories.save(c);
                });
                byte[] image;
                try (var photo = new ClassPathResource("static/images/menu/" + value[0] + ".jpg").getInputStream()) {
                    image = photo.readAllBytes();
                }
                Food food = new Food();
                food.setName(name);
                food.setCategory(category);
                food.setPrice(Double.parseDouble(value[3]));
                food.setStock(Integer.parseInt(value[4]));
                food.setRating(Integer.parseInt(value[5]));
                food.setImage(new SerialBlob(image));
                foods.save(food);
                existingNames.add(key(name));
                added++;
            }
        }
        entityManager.persist(new DemoSeedState(VERSION));
        log.info("Demo menu ready: {} sample items added, existing items preserved.", added);
    }
}
