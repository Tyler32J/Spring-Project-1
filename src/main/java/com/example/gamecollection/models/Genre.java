package com.example.gamecollection.models;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "genres")
public class Genre extends BaseModel {

    public Genre() {}

    public Genre(Long id, String title) {
        super(id, title);
    }

    @Override
    public String toString() {
        return "Genre{" +
                "id=" + getId() +
                ", name='" + getTitle() + '\'' +
                '}';
    }
}
