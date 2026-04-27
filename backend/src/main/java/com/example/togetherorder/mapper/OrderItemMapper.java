package com.example.togetherorder.mapper;

import com.example.togetherorder.entity.OrderItem;
import org.apache.ibatis.annotations.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Mapper
public interface OrderItemMapper {
    @Insert("INSERT INTO order_items (order_id, participant_id, item_name, item_price, quantity) " +
            "VALUES (#{orderId}, #{participantId}, #{itemName}, #{itemPrice}, #{quantity})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(OrderItem item);
    
    @Update("UPDATE order_items SET quantity = #{quantity} WHERE id = #{id}")
    void updateQuantity(@Param("id") Long id, @Param("quantity") Integer quantity);
    
    @Delete("DELETE FROM order_items WHERE id = #{id}")
    void deleteById(@Param("id") Long id);
    
    @Delete("DELETE FROM order_items WHERE order_id = #{orderId} AND participant_id = #{participantId}")
    void deleteByOrderIdAndParticipantId(@Param("orderId") Long orderId, @Param("participantId") Long participantId);
    
    @Select("SELECT oi.*, p.nickname FROM order_items oi JOIN participants p ON oi.participant_id = p.id WHERE oi.order_id = #{orderId}")
    List<OrderItem> findByOrderId(@Param("orderId") Long orderId);
    
    @Select("SELECT * FROM order_items WHERE order_id = #{orderId} AND participant_id = #{participantId}")
    List<OrderItem> findByOrderIdAndParticipantId(@Param("orderId") Long orderId, @Param("participantId") Long participantId);
    
    @Select("SELECT * FROM order_items WHERE id = #{id}")
    Optional<OrderItem> findById(@Param("id") Long id);
}
