package com.example.togetherorder.mapper;

import com.example.togetherorder.entity.Participant;
import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Optional;

@Mapper
public interface ParticipantMapper {
    @Insert("INSERT INTO participants (order_id, nickname) VALUES (#{orderId}, #{nickname})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Participant participant);
    
    @Select("SELECT * FROM participants WHERE order_id = #{orderId}")
    List<Participant> findByOrderId(@Param("orderId") Long orderId);
    
    @Select("SELECT * FROM participants WHERE order_id = #{orderId} AND nickname = #{nickname}")
    Optional<Participant> findByOrderIdAndNickname(@Param("orderId") Long orderId, @Param("nickname") String nickname);
    
    @Delete("DELETE FROM participants WHERE id = #{id}")
    void deleteById(@Param("id") Long id);
}
