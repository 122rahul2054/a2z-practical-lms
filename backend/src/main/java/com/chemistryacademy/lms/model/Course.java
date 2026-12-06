package com.chemistryacademy.lms.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "courses")
public class Course {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING) @Column(nullable=false, unique=true)
    private Board board;
    @Column(nullable=false) private String title;
    @Column(nullable=false, precision=10, scale=2) private BigDecimal price;
    @Column(nullable=false) private boolean active = true;

    public Course() {}
    public Course(Board board, String title, BigDecimal price) {
        this.board=board; this.title=title; this.price=price; this.active=true;
    }
    public Long getId(){return id;}
    public Board getBoard(){return board;}
    public void setBoard(Board v){board=v;}
    public String getTitle(){return title;}
    public void setTitle(String v){title=v;}
    public BigDecimal getPrice(){return price;}
    public void setPrice(BigDecimal v){price=v;}
    public boolean isActive(){return active;}
    public void setActive(boolean v){active=v;}
}
