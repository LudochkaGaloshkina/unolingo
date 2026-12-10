
package com.valek.model;

import com.valek.domain.EnglishLevel;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Optional;

@Entity
@Table(name = "users")
@Getter
@Setter
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    private String email;
    private String passwordHash;
    private String role;
    private String level;
    private LocalDateTime createdAt;

    public boolean upgradeLevelIfPassed(EnglishLevel examLevel) {
        EnglishLevel currentLevel = EnglishLevel.from(level);

        if (currentLevel != examLevel) {
            return false;
        }

        Optional<EnglishLevel> nextLevel = currentLevel.next();

        if (nextLevel.isEmpty()) {
            return false;
        }

        level = nextLevel.get().name();

        return true;
    }
}
