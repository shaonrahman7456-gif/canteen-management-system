package com.example.canteen.config;

import com.example.canteen.model.DemoSeedState;
import com.example.canteen.model.Food;
import com.example.canteen.repository.FoodRepository;
import jakarta.persistence.EntityManager;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javax.sql.rowset.serial.SerialBlob;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Component
@Order(100)
@ConditionalOnProperty(name="canteen.menu.refresh", havingValue="true", matchIfMissing=true)
public class MenuRefreshV4 implements ApplicationRunner {
    private static final String VERSION = "white-menu-v4";
    private static final Logger log = LoggerFactory.getLogger(MenuRefreshV4.class);
    private final FoodRepository foods;
    private final EntityManager em;
    public MenuRefreshV4(FoodRepository foods, EntityManager em) { this.foods=foods; this.em=em; }
    private static String key(String name) { return name.trim().toLowerCase(Locale.ROOT); }
    private record Update(String slug, double price, boolean offer) {}
    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        if (em.find(DemoSeedState.class, VERSION)!=null) return;
        Map<String, Update> changes = new HashMap<>();
        try (var in = new ClassPathResource("demo-menu/refresh-v4.tsv").getInputStream();
             var reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            for (String line; (line=reader.readLine())!=null;) {
                if(line.isBlank()) continue;
                String[] v = line.split("\\t", -1);
                if(v.length != 4) throw new IllegalStateException("Invalid price refresh record");
                changes.put(key(v[1]), new Update(v[0], Double.parseDouble(v[2]), Boolean.parseBoolean(v[3])));
            }
        }
        int refreshed=0;
        for (Food food : foods.findAll()) {
            Update update=changes.get(key(food.getName()));
            if (update==null) continue; // do not touch user-added menu items or change stock
            double previous=food.getPrice();
            double current=Math.min(previous, update.price()); // never raise an already lower price
            food.setPrice(current);
            food.setOriginalPrice(update.offer() && previous>current ? previous : null);
            try (var in = new ClassPathResource("static/images/menu/"+update.slug()+".jpg").getInputStream()) {
                food.setImage(new SerialBlob(in.readAllBytes()));
            }
            foods.save(food);
            refreshed++;
        }
        em.persist(new DemoSeedState(VERSION));
        log.info("V4 menu refresh: {} matching foods updated; stock and order rows unchanged", refreshed);
    }
}
