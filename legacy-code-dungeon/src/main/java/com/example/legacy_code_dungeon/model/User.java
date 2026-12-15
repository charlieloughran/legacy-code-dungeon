package com.example.legacy_code_dungeon.model;

public class User {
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
            this.enabled = TRUE;
            this.xp = 0;
        }




    }
}
