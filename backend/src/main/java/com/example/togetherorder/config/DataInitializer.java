package com.example.togetherorder.config;

import com.example.togetherorder.entity.Restaurant;
import com.example.togetherorder.mapper.RestaurantMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RestaurantMapper restaurantMapper;

    private static final List<Restaurant> DEFAULT_RESTAURANTS = Arrays.asList(
            createRestaurant("沙县小吃", "楼下商业街A10号"),
            createRestaurant("肯德基", "万达广场1楼"),
            createRestaurant("真功夫", "科技园B栋2楼"),
            createRestaurant("永和大王", "地铁口旁边")
    );

    private static Restaurant createRestaurant(String name, String address) {
        Restaurant r = new Restaurant();
        r.setName(name);
        r.setAddress(address);
        return r;
    }

    @Override
    public void run(String... args) {
        for (Restaurant restaurant : DEFAULT_RESTAURANTS) {
            if (restaurantMapper.findByName(restaurant.getName()).isEmpty()) {
                restaurantMapper.insert(restaurant);
            }
        }
    }
}
