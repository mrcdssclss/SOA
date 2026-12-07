package org.example.model;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import javax.validation.constraints.Max;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
@Embeddable
public class Coordinates {
    @NotNull
    @Max(557)
    @Column(name = "coordinates_x", nullable = false)
    private Long x; //Максимальное значение поля: 557, Поле не может быть null

    @Column(name = "coordinates_y", nullable = false)
    private double y;
}