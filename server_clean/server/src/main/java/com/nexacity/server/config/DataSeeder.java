package com.nexacity.server.config;
import com.nexacity.server.entity.*;
import com.nexacity.server.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
@Slf4j @Component @RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
    private static final String BASE = "http://10.0.2.2:8080/img/";
    private final ProductRepository products;
    private final RestaurantRepository restaurants;
    private final MenuItemRepository menuItems;
    private final CourseRepository courses;
    private final PostRepository posts;
    private final EventRepository events;
    private final RentalRepository rentals;
    @Override public void run(String... args) {
        seedProducts(); seedRestaurants(); seedCourses(); seedPosts(); seedEvents(); seedRentals();
        log.info("Data seeded: {} products, {} restaurants, {} courses, {} events, {} rentals",
            products.count(), restaurants.count(), courses.count(), events.count(), rentals.count());
    }
    private void seedProducts() {
        if (products.count() > 0) return;
        Object[][] data = {
            {"iPhone 15 Pro","Apple smartphone 256GB",BASE+"iphone.jpg","Electronics","Apple",89990.0,99990.0},
            {"Samsung Galaxy S24","Samsung flagship",BASE+"samsung.jpg","Electronics","Samsung",79990.0,89990.0},
            {"Nike Air Max 270","Comfortable sneakers",BASE+"nike.jpg","Shoes","Nike",12990.0,15990.0},
            {"Adidas Ultraboost 23","Running shoes",BASE+"adidas.jpg","Shoes","Adidas",14990.0,17990.0},
            {"MacBook Air M2","Apple laptop 8GB",BASE+"macbook.jpg","Electronics","Apple",129990.0,149990.0},
            {"Sony WH-1000XM5","Noise-cancelling headphones",BASE+"sony.jpg","Electronics","Sony",29990.0,34990.0},
            {"Levis 501 Jeans","Classic straight jeans",BASE+"jeans.jpg","Clothes","Levis",4990.0,6990.0},
            {"PlayStation 5","Sony gaming console",BASE+"ps5.jpg","Electronics","Sony",49990.0,59990.0},
            {"iPad Pro 12.9","Apple tablet M2",BASE+"ipad.jpg","Electronics","Apple",99990.0,119990.0},
            {"AirPods Pro 2","Wireless earbuds ANC",BASE+"airpods.jpg","Electronics","Apple",19990.0,24990.0}
        };
        for (Object[] d : data) {
            Product p = new Product(); p.setTitle((String)d[0]); p.setDescription((String)d[1]); p.setImageUrl((String)d[2]);
            p.setCategory((String)d[3]); p.setBrand((String)d[4]); p.setPrice((double)d[5]); p.setOldPrice((double)d[6]);
            p.setStock(100); p.setRating(5); p.setActive(true); products.save(p);
        }
    }
    private void seedRestaurants() {
        if (restaurants.count() > 0) return;
        Object[][] data = {
            {"Burger King","Fast food burgers",BASE+"burger.jpg","FastFood",300.0,149.0,20,35},
            {"Pizza Hut","Italian pizza",BASE+"pizza.jpg","Pizza",500.0,199.0,30,50},
            {"Sushi Master","Fresh Japanese sushi",BASE+"sushi.jpg","Sushi",400.0,149.0,25,45},
            {"KFC","Crispy fried chicken",BASE+"kfc.jpg","FastFood",250.0,99.0,15,30},
            {"Grill House","Caucasian grill cuisine",BASE+"grill.jpg","Grill",600.0,0.0,35,60},
            {"Wok and Roll","Asian noodles and wok",BASE+"wok.jpg","Asian",350.0,99.0,20,40}
        };
        for (Object[] d : data) {
            Restaurant r = new Restaurant(); r.setName((String)d[0]); r.setDescription((String)d[1]);
            r.setImageUrl((String)d[2]); r.setLogoUrl((String)d[2]); r.setCuisineType((String)d[3]);
            r.setMinOrder((double)d[4]); r.setDeliveryFee((double)d[5]);
            r.setDeliveryTimeMin((int)d[6]); r.setDeliveryTimeMax((int)d[7]);
            r.setRating(4.5); r.setOpen(true); r.setActive(true);
            Restaurant saved = restaurants.save(r); seedMenu(saved.getId(), (String)d[2]);
        }
    }
    private void seedMenu(Long restaurantId, String restImg) {
        Object[][] items = {
            {"Classic Burger","Beef patty lettuce tomato",BASE+"burger.jpg",350.0,300},
            {"French Fries","Crispy golden fries",BASE+"kfc.jpg",150.0,200},
            {"Cola 0.5L","Coca-Cola classic",BASE+"wok.jpg",100.0,500},
            {"Combo Set","Burger plus fries plus drink",BASE+"burger.jpg",550.0,800},
            {"Caesar Salad","Fresh romaine caesar",BASE+"art.jpg",280.0,250}
        };
        for (Object[] d : items) {
            MenuItem m = new MenuItem(); m.setRestaurantId(restaurantId); m.setName((String)d[0]);
            m.setDescription((String)d[1]); m.setImageUrl((String)d[2]);
            m.setPrice((double)d[3]); m.setWeightGrams((int)d[4]); m.setAvailable(true);
            menuItems.save(m);
        }
    }
    private void seedCourses() {
        if (courses.count() > 0) return;
        Object[][] data = {
            {"Android Development","Build your first Android app",BASE+"android.jpg","Programming","Beginner",2990.0},
            {"Python for Beginners","Learn programming basics",BASE+"python.jpg","Programming","Beginner",1990.0},
            {"UI/UX Design","Design modern interfaces",BASE+"design.jpg","Design","Intermediate",3490.0},
            {"English A1","Start speaking English today",BASE+"english.jpg","Languages","Beginner",0.0},
            {"Machine Learning","ML with Python",BASE+"ml.jpg","Programming","Advanced",4990.0},
            {"Web Development","HTML CSS JavaScript",BASE+"web.jpg","Programming","Beginner",2490.0}
        };
        for (Object[] d : data) {
            Course c = new Course(); c.setTitle((String)d[0]); c.setDescription((String)d[1]); c.setImageUrl((String)d[2]);
            c.setCategory((String)d[3]); c.setLevel((String)d[4]); c.setPrice((double)d[5]);
            c.setFree((double)d[5]==0); c.setPublished(true); c.setTotalLessons(20);
            c.setStudentsCount(1500); c.setRating(4.8f); c.setInstructorName("NexaCity Academy"); c.setDuration(40);
            courses.save(c);
        }
    }
    private void seedPosts() {
        if (posts.count() > 0) return;
        String[] content = {
            "Just finished the Android development course!",
            "Anyone tried the new Grill House restaurant? Highly recommend!",
            "Made my first order via NexaCity - delivered in 25 minutes!",
            "Learning programming for 3 months now. Making real progress!",
            "NexaCity is the best app for city life!"
        };
        for (String c : content) {
            Post p = new Post(); p.setUserId(1L); p.setContent(c); p.setType("TEXT");
            p.setLikesCount((int)(Math.random()*100)); posts.save(p);
        }
    }
    private void seedEvents() {
        if (events.count() > 0) return;
        Object[][] data = {
            {"Rock Festival 2026","Annual rock music festival",BASE+"rock.jpg","Music","Moscow",2500.0},
            {"Art Exhibition","Modern art from local artists",BASE+"art.jpg","Art","Moscow",500.0},
            {"Tech Conference","Latest trends in technology",BASE+"android.jpg","Tech","Moscow",3000.0},
            {"Food Festival","Best food from around the world",BASE+"burger.jpg","Food","Moscow",0.0},
            {"Comedy Night","Stand-up comedy show",BASE+"grill.jpg","Comedy","Moscow",1500.0}
        };
        for (Object[] d : data) {
            Event e = new Event(); e.setTitle((String)d[0]); e.setDescription((String)d[1]); e.setImageUrl((String)d[2]);
            e.setType((String)d[3]); e.setCity((String)d[4]); e.setPrice((double)d[5]);
            e.setCapacity(500); e.setPublished(true); e.setEventDate(LocalDateTime.now().plusDays(30));
            events.save(e);
        }
    }
    private void seedRentals() {
        if (rentals.count() > 0) return;
        Object[][] data = {
            {"Cozy Studio Downtown","Modern studio in city center",BASE+"studio.jpg","Apartment",3500.0},
            {"Luxury Villa","Private villa with pool",BASE+"villa.jpg","Villa",15000.0},
            {"City Center Apartment","2BR apartment with great view",BASE+"studio.jpg","Apartment",5000.0},
            {"Mountain Chalet","Cozy chalet in mountains",BASE+"villa.jpg","House",8000.0},
            {"Beach House","Beautiful house near beach",BASE+"villa.jpg","House",12000.0}
        };
        for (Object[] d : data) {
            Rental r = new Rental(); r.setTitle((String)d[0]); r.setDescription((String)d[1]); r.setImageUrl((String)d[2]);
            r.setType((String)d[3]); r.setPricePerDay((double)d[4]); r.setRooms(2); r.setMaxGuests(4); r.setAvailable(true);
            rentals.save(r);
        }
    }
}