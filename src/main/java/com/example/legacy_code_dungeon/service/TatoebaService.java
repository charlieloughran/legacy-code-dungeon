package com.example.legacy_code_dungeon.service;

import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestClient;

public class TatoebaService {
    private String fromLang = "eng";
    private String Word = "apple";
    private Integer wordCount = 6;
    private String toLang = "fra";
    private String sortMethod = "random";


    @Bean
    RestClient restClient (RestClient.Builder builder){
        return builder.baseUrl("https://api.tatoeba.org/v1/sentences?").build();
    }


    @Bean
    public void getExamples(RestClient restClient){
       restClient.get()
               .uri("lang={fromLang}",fromLang,"&q={Word}", Word,
                       "&word_count=-{wordCount}",wordCount,"&trans%3Alang={toLang}",toLang,
                       "&sort={sortMethod}",sortMethod)
               .retrieve()

//            .defaultUriVariables()

}
}

//https://api.tatoeba.org/v1/sentences?lang={}&q={}&word_count=-{}&trans%3Alang={}&sort={}
//https://api.tatoeba.org/v1/sentences?lang=eng&q=horse&word_count=-6&trans%3Alang=fra&sort=random
