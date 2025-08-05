package com.edsom.vastralok.mapper;

import com.edsom.vastralok.dto.ReviewDTO;
import com.edsom.vastralok.entity.Review;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ReviewMapper {
        ReviewDTO toDTO(Review review);
        List<ReviewDTO> toDTOList(List<Review> reviews);
}
