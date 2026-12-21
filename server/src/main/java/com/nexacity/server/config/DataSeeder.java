package com.nexacity.server.config;
import com.nexacity.server.entity.*;
import com.nexacity.server.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Заполняет пустую БД демо-каталогом (товары, рестораны, меню, курсы, события, аренда).
 * Фото лежат в resources/static/img и отдаются как /img/*.
 * Фото товаров и блюд — Wikimedia Commons (свободные лицензии, см. docs/IMAGE_CREDITS.md).
 */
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
        dropLegacyCatalog();
        seedProducts(); seedRestaurants(); seedCourses(); seedPosts(); seedEvents(); seedRentals();
        log.info("Data seeded: {} products, {} restaurants, {} courses, {} events, {} rentals",
            products.count(), restaurants.count(), courses.count(), events.count(), rentals.count());
    }

    /** Старый англоязычный каталог (iPhone 15 Pro и т.д.) заменяем новым, чтобы не нужно было сбрасывать том БД. */
    private void dropLegacyCatalog() {
        boolean legacy = products.findAll().stream().anyMatch(p -> "iPhone 15 Pro".equals(p.getTitle()));
        if (!legacy) return;
        menuItems.deleteAll(); restaurants.deleteAll(); products.deleteAll();
        courses.deleteAll(); events.deleteAll(); rentals.deleteAll(); posts.deleteAll();
        log.info("Legacy demo catalog removed, reseeding");
    }

    private void seedProducts() {
        if (products.count() > 0) return;
        // название, описание, картинка, категория, бренд, цена, старая цена, рейтинг, отзывы, остаток
        Object[][] data = {
            {"Смартфон Apple iPhone 15 Pro 256 ГБ, титановый","Дисплей Super Retina XDR 6,1\", чип A17 Pro, камера 48 Мп, USB-C, корпус из титана.","iphone15pro.jpg","Смартфоны","Apple",109990.0,124990.0,5,2148,35},
            {"Смартфон Samsung Galaxy S24 Ultra 12/256 ГБ","Экран Dynamic AMOLED 6,8\", камера 200 Мп, стилус S Pen, Galaxy AI.","galaxy_s24.jpg","Смартфоны","Samsung",94990.0,119990.0,5,1675,28},
            {"Ноутбук Apple MacBook Air 13\" M2 8/256 ГБ","Чип Apple M2, дисплей Liquid Retina, до 18 часов работы, вес 1,24 кг.","macbook_air.jpg","Ноутбуки","Apple",99990.0,114990.0,5,934,17},
            {"Планшет Apple iPad Pro 10,5\" 256 ГБ","Дисплей ProMotion 120 Гц, поддержка Apple Pencil, 12 Мп камера.","ipad_pro.jpg","Планшеты","Apple",54990.0,69990.0,4,412,9},
            {"Наушники Sony WH-1000XM3 беспроводные","Активное шумоподавление, до 30 часов работы, быстрая зарядка USB-C.","sony_xm3.jpg","Наушники","Sony",17990.0,24990.0,5,3021,54},
            {"Наушники Apple AirPods Pro с MagSafe","Активное шумоподавление, пространственное аудио, защита от воды IPX4.","airpods.jpg","Наушники","Apple",15990.0,21990.0,5,5230,120},
            {"Игровая консоль Sony PlayStation 5 (с дисководом)","SSD 825 ГБ, 4K до 120 к/с, геймпад DualSense в комплекте.","ps5.jpg","Игровые консоли","Sony",49990.0,59990.0,5,1860,12},
            {"Кроссовки Nike Air Max 270 мужские","Амортизация Air в пятке, дышащий верх из сетки, лёгкая подошва.","airmax270.jpg","Обувь","Nike",11990.0,15990.0,4,877,64},
            {"Кроссовки Adidas Ultraboost беговые","Подошва Boost для возврата энергии, верх Primeknit, носок-чулок.","ultraboost.jpg","Обувь","Adidas",13990.0,18990.0,5,1243,41},
            {"Джинсы Levi's 501 Original прямые","Классический прямой крой, 100% хлопок, пять карманов, пуговичная застёжка.","jeans.jpg","Одежда","Levi's",5990.0,8990.0,4,2590,150}
        };
        for (Object[] d : data) {
            Product p = new Product(); p.setTitle((String)d[0]); p.setDescription((String)d[1]);
            p.setImageUrl(BASE+d[2]); p.setCategory((String)d[3]); p.setBrand((String)d[4]);
            p.setPrice((double)d[5]); p.setOldPrice((double)d[6]);
            p.setRating((int)d[7]); p.setReviewsCount((int)d[8]); p.setStock((int)d[9]);
            p.setActive(true); products.save(p);
        }
    }

    private void seedRestaurants() {
        if (restaurants.count() > 0) return;
        // название, описание, фото, кухня, адрес, мин. заказ, доставка, время от, до, рейтинг
        Object[][] data = {
            {"Burger Lab","Сочные бургеры из мраморной говядины и хрустящий картофель","burger.jpg","Бургеры","ул. Тверская, 12",500.0,149.0,20,35,4.7},
            {"Pizza Napoli","Пицца на тонком тесте из дровяной печи","pizza_margherita.jpg","Пицца","Кутузовский пр-т, 24",700.0,199.0,30,50,4.8},
            {"Sushi Master","Роллы, суши и сеты из свежей рыбы","sushi_platter.jpg","Суши и роллы","ул. Арбат, 7",900.0,149.0,35,55,4.6},
            {"Crispy Chicken","Хрустящая курица, наггетсы и картофель","fried_chicken.jpg","Курица","Ленинградский пр-т, 31",400.0,99.0,15,30,4.4},
            {"Гриль-Хаус","Шашлык и блюда на мангале по кавказским рецептам","shashlik.jpg","Гриль","ул. Покровка, 18",1000.0,0.0,40,65,4.9},
            {"Wok & Roll","Лапша, рис и воки в азиатском стиле","ramen.jpg","Азиатская","Сретенка, 9",600.0,129.0,25,45,4.5}
        };
        // меню: название, описание, фото, цена, вес
        Object[][][] menus = {
            { {"Чизбургер","Говяжья котлета, сыр чеддер, салат, фирменный соус","burger.jpg",390.0,260,540},
              {"Картофель фри","Золотистый, с морской солью","fries.jpg",190.0,150,420},
              {"Куриные крылышки (6 шт.)","Хрустящие, в панировке","fried_chicken.jpg",350.0,240,610},
              {"Салат Цезарь с курицей","Романо, пармезан, соус цезарь, гренки","caesar.jpg",420.0,230,330} },
            { {"Пицца Маргарита","Томатный соус, моцарелла, свежий базилик","pizza_margherita.jpg",590.0,430,880},
              {"Пицца Пепперони","Пикантная пепперони, моцарелла, томатный соус","pizza_pepperoni.jpg",690.0,450,1020},
              {"Салат Цезарь с курицей","Романо, пармезан, соус цезарь, гренки","caesar.jpg",420.0,230,330} },
            { {"Сет «Токио» (24 шт.)","Ассорти из роллов и нигири","sushi_platter.jpg",1890.0,720,1350},
              {"Ролл Калифорния","Краб, огурец, авокадо, икра тобико","california_roll.jpg",490.0,220,380},
              {"Суши с лососем (2 шт.)","Нигири со свежим лососем","salmon_nigiri.jpg",290.0,70,120} },
            { {"Хрустящая курица (4 шт.)","Куриные ножки в хрустящей панировке","fried_chicken.jpg",420.0,300,780},
              {"Наггетсы (9 шт.)","Куриное филе в золотистой панировке","nuggets.jpg",330.0,180,520},
              {"Картофель фри","Золотистый, с морской солью","fries.jpg",160.0,150,420},
              {"Чизбургер","Говяжья котлета, сыр, салат, соус","burger.jpg",250.0,220,480} },
            { {"Шашлык из баранины","Маринованная баранина на углях, лук, лаваш","shashlik.jpg",890.0,250,610},
              {"Салат Цезарь с курицей","Романо, пармезан, соус цезарь, гренки","caesar.jpg",420.0,230,330},
              {"Картофель фри","Золотистый, с морской солью","fries.jpg",190.0,150,420} },
            { {"Рамен с яйцом","Пшеничная лапша, насыщенный бульон, зелёный лук","ramen.jpg",450.0,400,480},
              {"Жареный рис с овощами","Рис, яйцо, овощи, соевый соус","fried_rice.jpg",380.0,300,520},
              {"Ролл Калифорния","Краб, огурец, авокадо, икра тобико","california_roll.jpg",490.0,220,380} }
        };
        for (int i = 0; i < data.length; i++) {
            Object[] d = data[i];
            Restaurant r = new Restaurant(); r.setName((String)d[0]); r.setDescription((String)d[1]);
            r.setImageUrl(BASE+d[2]); r.setLogoUrl(BASE+d[2]); r.setCuisineType((String)d[3]); r.setAddress((String)d[4]);
            r.setMinOrder((double)d[5]); r.setDeliveryFee((double)d[6]);
            r.setDeliveryTimeMin((int)d[7]); r.setDeliveryTimeMax((int)d[8]);
            r.setRating((double)d[9]); r.setOpen(true); r.setActive(true);
            Restaurant saved = restaurants.save(r);
            for (Object[] m : menus[i]) {
                MenuItem mi = new MenuItem(); mi.setRestaurantId(saved.getId()); mi.setName((String)m[0]);
                mi.setDescription((String)m[1]); mi.setImageUrl(BASE+m[2]); mi.setPrice((double)m[3]);
                mi.setWeightGrams((int)m[4]); mi.setCalories((int)m[5]); mi.setAvailable(true);
                menuItems.save(mi);
            }
        }
    }

    private void seedCourses() {
        if (courses.count() > 0) return;
        // название, описание, фото, категория, уровень, цена, уроков, студентов, рейтинг, преподаватель
        Object[][] data = {
            {"Разработка Android-приложений на Java","Создайте своё первое приложение: интерфейс, Room, Retrofit и публикация.","android.jpg","Программирование","Начальный",2990.0,32,4820,4.8f,"Алексей Морозов"},
            {"Python с нуля","Основы языка, работа с данными и первые автоматизации.","python.jpg","Программирование","Начальный",1990.0,24,12750,4.9f,"Мария Левина"},
            {"UI/UX-дизайн мобильных приложений","Исследования, прототипы в Figma и дизайн-системы.","design.jpg","Дизайн","Средний",3490.0,28,2310,4.7f,"Екатерина Орлова"},
            {"Английский язык: уровень A1","Начните говорить уже сегодня: базовая лексика и грамматика.","english.jpg","Языки","Начальный",0.0,20,9640,4.6f,"Anna Brown"},
            {"Машинное обучение на Python","Регрессия, классификация, нейросети и работа с датасетами.","ml.jpg","Программирование","Продвинутый",4990.0,40,3180,4.8f,"Дмитрий Соколов"},
            {"Веб-разработка: HTML, CSS, JavaScript","Вёрстка, адаптивность и интерактивные страницы с нуля.","web.jpg","Программирование","Начальный",2490.0,30,6520,4.7f,"Ольга Ветрова"}
        };
        for (Object[] d : data) {
            Course c = new Course(); c.setTitle((String)d[0]); c.setDescription((String)d[1]); c.setImageUrl(BASE+d[2]);
            c.setCategory((String)d[3]); c.setLevel((String)d[4]); c.setLanguage("ru"); c.setPrice((double)d[5]);
            c.setFree((double)d[5]==0); c.setPublished(true); c.setTotalLessons((int)d[6]);
            c.setStudentsCount((int)d[7]); c.setRating((float)d[8]); c.setInstructorName((String)d[9]);
            c.setDuration((int)d[6]*2);
            courses.save(c);
        }
    }

    private void seedPosts() {
        if (posts.count() > 0) return;
        List<String> content = List.of(
            "Прошёл курс по разработке Android-приложений — очень доволен!",
            "Кто пробовал «Гриль-Хаус»? Шашлык просто отличный, рекомендую!",
            "Первый заказ через NexaCity доставили за 25 минут.",
            "Учу программирование уже три месяца, прогресс заметен.",
            "NexaCity — лучшее приложение для жизни в городе!");
        for (String c : content) {
            Post p = new Post(); p.setUserId(1L); p.setContent(c); p.setType("TEXT");
            p.setLikesCount(10 + (int)(Math.random()*90)); posts.save(p);
        }
    }

    private void seedEvents() {
        if (events.count() > 0) return;
        Object[][] data = {
            {"Рок-фестиваль «Лето 2027»","Ежегодный open-air: десять групп, фуд-корт и лазерное шоу.","rock.jpg","Music","Москва","Парк Горького",2500.0,30},
            {"Выставка современного искусства","Работы молодых российских художников.","art.jpg","Art","Москва","Музей современного искусства",500.0,14},
            {"Tech Conference: мобильная разработка","Доклады об Android, архитектуре приложений и ИИ.","android.jpg","Tech","Москва","Технопарк «Сколково»",3000.0,45},
            {"Фестиваль уличной еды","Шашлык, пицца, суши и десерты от лучших ресторанов города.","shashlik.jpg","Food","Москва","ВДНХ",0.0,21},
            {"Стендап-вечер","Лучшие комики города на одной сцене.","design.jpg","Comedy","Москва","Клуб «Центральный»",1500.0,10}
        };
        for (Object[] d : data) {
            Event e = new Event(); e.setTitle((String)d[0]); e.setDescription((String)d[1]); e.setImageUrl(BASE+d[2]);
            e.setType((String)d[3]); e.setCity((String)d[4]); e.setVenue((String)d[5]); e.setPrice((double)d[6]);
            e.setCapacity(500); e.setPublished(true); e.setEventDate(LocalDateTime.now().plusDays((int)d[7]));
            events.save(e);
        }
    }

    private void seedRentals() {
        if (rentals.count() > 0) return;
        // тип остаётся кодом (Apartment/Villa/House/Studio) — по нему работают фильтры в приложении
        Object[][] data = {
            {"Уютная студия в центре","Современная студия 28 м² рядом с метро, wi-fi, кухня.","studio.jpg","Studio","ул. Петровка, 14",3500.0,1,2},
            {"Вилла с бассейном","Частная вилла с бассейном и садом, до 8 гостей.","villa.jpg","Villa","Рублёво-Успенское ш., 22",15000.0,4,8},
            {"Квартира с видом на город","Двухкомнатная квартира, 18 этаж, панорамные окна.","studio.jpg","Apartment","Кутузовский пр-т, 35",5000.0,2,4},
            {"Загородный дом","Дом с камином и баней в сосновом лесу.","villa.jpg","House","Истра, ул. Лесная, 5",8000.0,3,6},
            {"Дом у озера","Двухэтажный дом с террасой и выходом к воде.","villa.jpg","House","Валдай, ул. Озёрная, 3",12000.0,4,8}
        };
        for (Object[] d : data) {
            Rental r = new Rental(); r.setTitle((String)d[0]); r.setDescription((String)d[1]); r.setImageUrl(BASE+d[2]);
            r.setType((String)d[3]); r.setAddress((String)d[4]); r.setPricePerDay((double)d[5]);
            r.setRooms((int)d[6]); r.setMaxGuests((int)d[7]); r.setAvailable(true);
            rentals.save(r);
        }
    }
}
