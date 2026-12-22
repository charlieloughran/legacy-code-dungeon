package com.example.legacy_code_dungeon.service;

import org.springframework.web.client.RestClient;

public class TatoebaService {
    private String toLang = "fra";
    private String fromLang = "eng";
    private String Word = "apple";
    private Integer wordCount = 6;
    private String sortMethod = "random";



    RestClient defaultClient = RestClient.create();
    RestClient customClient = RestClient.builder()
            .baseUrl("https://api.tatoeba.org/v1/sentences?")
//            .defaultUriVariables()
            .build();
}


//https://api.tatoeba.org/v1/sentences?lang=eng&q=horse&word_count=-6&trans%3Alang=fra&sort=random
