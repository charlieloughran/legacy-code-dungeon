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

        public User(String username, String email) {
            this.username = username;
            this.email = email;
            this.enabled = true;
            this.xp = 0;
        }




    }

