package com.example.productservice.dto.request.CategoryDto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UpdateNameCategoryDto {
    @NotNull
    private String name;

    @NotNull
    private String id;
}
