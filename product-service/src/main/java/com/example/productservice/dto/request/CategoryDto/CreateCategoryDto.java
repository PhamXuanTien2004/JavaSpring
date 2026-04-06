package com.example.productservice.dto.request.CategoryDto;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CreateCategoryDto {
    @NotEmpty
    private  String name;
    @NotEmpty
    private String parentId;
}
