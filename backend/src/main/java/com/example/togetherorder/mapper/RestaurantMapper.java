package com.example.togetherorder.mapper;

import com.example.togetherorder.entity.Restaurant;
import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Optional;

@Mapper
public interface RestaurantMapper {
    @Select("SELECT * FROM restaurants ORDER BY name")
    List<Restaurant> findAll();
    
    @Select("SELECT * FROM restaurants WHERE id = #{id}")
    Optional<Restaurant> findById(@Param("id") Long id);
    
    @Select("SELECT * FROM restaurants WHERE name = #{name}")
    Optional<Restaurant> findByName(@Param("name") String name);
    
    @Insert("INSERT INTO restaurants (name, address) VALUES (#{name}, #{address})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Restaurant restaurant);
}
