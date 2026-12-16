package com.example.legacy_code_dungeon.model;



import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import static java.lang.Boolean.TRUE;

@Data
@Entity
@Setter
@Getter
@Table(name = "USERS")
    public class User {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        private String username;
        private String email;
        private boolean enabled;
        private String bio;
        private int xp;





        public User() {
            this.enabled = TRUE;
        }

    public void setName(String name) {
    }

        public User(String username) {
            this.username = username;
                    }




    }

