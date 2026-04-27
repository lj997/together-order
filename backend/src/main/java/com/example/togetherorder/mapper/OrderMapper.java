package com.example.togetherorder.mapper;

import com.example.togetherorder.entity.Order;
import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Optional;

@Mapper
public interface OrderMapper {
    @Insert("INSERT INTO orders (restaurant_name, restaurant_address, menu_type, menu_content, menu_image_url, deadline, status, owner_nickname) " +
            "VALUES (#{restaurantName}, #{restaurantAddress}, #{menuType}, #{menuContent}, #{menuImageUrl}, #{deadline}, #{status}, #{ownerNickname})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Order order);
    
    @Update("UPDATE orders SET status = #{status}, updated_at = CURRENT_TIMESTAMP WHERE id = #{id}")
    void updateStatus(@Param("id") Long id, @Param("status") String status);
    
    @Select("SELECT * FROM orders WHERE id = #{id}")
    Optional<Order> findById(@Param("id") Long id);
    
    @Select("SELECT * FROM orders WHERE status = 'ACTIVE' ORDER BY created_at DESC")
    List<Order> findActiveOrders();
    
    @Select("SELECT * FROM orders WHERE status IN ('CLOSED', 'EXPIRED') ORDER BY created_at DESC")
    List<Order> findHistoryOrders();
    
    @Select("SELECT * FROM orders ORDER BY created_at DESC")
    List<Order> findAll();
}
