package com.example.admin;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:admin-test",
        "spring.datasource.username=sa",
        "spring.datasource.password=sa",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "eureka.client.enabled=false",
        "security.jwt.secret=smkdklskldklsdpksdkospodakaikajnfkonikcvjkomnkoskomafjkosmjkdklsdsidjosipaiodsjauouiofsafuishafifuanfjasfjkafjkabhubfhasmkdklskldklsdpksdkospodakaikajnfkonikcvjkomnkoskomafjkosmjkdklsdsidjosipaiodsjauouiofsafuishafifuanfjasfjkafjkabhubfha"
})
class AdminApplicationTests {

    @Test
    void contextLoads() {
    }

}
