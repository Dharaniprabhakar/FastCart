package com.example.product.entity;

import jakarta.persistence.*;
import lombok.*;
import java.io.Serializable;


@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product implements Serializable {
	
    private static final long serialVersionUID = 1L; // optional but good practice

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String description;
    private double price;
    private int stock;
}
